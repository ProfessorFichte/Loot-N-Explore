package lne.worldgen.structure;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import lne.LneMod;
import lne.internal.platform.LNEPlatform;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.structure.PoolStructurePiece;
import net.minecraft.structure.StructureLiquidSettings;
import net.minecraft.structure.StructureSet;
import net.minecraft.structure.StructurePiecesCollector;
import net.minecraft.structure.StructureTemplate;
import net.minecraft.structure.StructureTemplateManager;
import net.minecraft.structure.pool.EmptyPoolElement;
import net.minecraft.structure.pool.StructurePool;
import net.minecraft.structure.pool.StructurePoolElement;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.intprovider.ConstantIntProvider;
import net.minecraft.util.math.intprovider.IntProvider;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.BiomeCoords;
import net.minecraft.world.gen.HeightContext;
import net.minecraft.world.gen.chunk.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.gen.heightprovider.HeightProvider;
import net.minecraft.world.gen.structure.Structure;
import net.minecraft.world.gen.structure.StructureType;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReferenceArray;

public class AnchoredJigsawStructure extends Structure {

    public static final int MAX_SIZE = 20;
    public static final int MAX_ROOMS_BEFORE = 14;

    private static Codec<Integer> ranged(String field, int min, int max) {
        return Codec.INT.validate(value -> value >= min && value <= max ? DataResult.success(value)
                : DataResult.error(() -> field + " must be between " + min + " and " + max + ", got " + value));
    }

    public record Stairway(StructurePoolElement element, int topOffset) {
        public static final Codec<Stairway> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                StructurePoolElement.CODEC.fieldOf("element").forGetter(Stairway::element),
                Codec.INT.fieldOf("top_offset").forGetter(Stairway::topOffset)
        ).apply(instance, Stairway::new));
    }

    /**
     * Datapack field "surface_piece.foundation", how the terrain around the surface piece gets blended.
     * margin_min/margin_max: width of the blended ring, bigger height differences get a wider ring.
     * slope: ring width per block of height difference. max_fill: deepest fill below the ring.
     * terrace_height: 0 gives a smooth slope, higher values give steps of that height.
     */
    public record Foundation(int marginMin, int marginMax, float slope, int maxFill, int terraceHeight) {
        public static final Foundation DEFAULT = new Foundation(6, 20, 1.5F, 24, 0);
        public static final Codec<Foundation> CODEC = RecordCodecBuilder.<Foundation>create(instance -> instance.group(
                ranged("margin_min", 2, 16).optionalFieldOf("margin_min", DEFAULT.marginMin()).forGetter(Foundation::marginMin),
                ranged("margin_max", 2, 32).optionalFieldOf("margin_max", DEFAULT.marginMax()).forGetter(Foundation::marginMax),
                Codec.floatRange(0.5F, 3.0F).optionalFieldOf("slope", DEFAULT.slope()).forGetter(Foundation::slope),
                ranged("max_fill", 4, 48).optionalFieldOf("max_fill", DEFAULT.maxFill()).forGetter(Foundation::maxFill),
                ranged("terrace_height", 0, 6).optionalFieldOf("terrace_height", DEFAULT.terraceHeight()).forGetter(Foundation::terraceHeight)
        ).apply(instance, Foundation::new)).validate(foundation -> foundation.marginMax() >= foundation.marginMin()
                ? DataResult.success(foundation)
                : DataResult.error(() -> "margin_max must not be smaller than margin_min, got " + foundation.marginMax() + " < " + foundation.marginMin()));
    }

    public record SurfacePiece(RegistryEntry<StructurePool> pool, Identifier jigsaw, Foundation foundation) {
        public static final Codec<SurfacePiece> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                StructurePool.REGISTRY_CODEC.fieldOf("pool").forGetter(SurfacePiece::pool),
                Identifier.CODEC.fieldOf("jigsaw").forGetter(SurfacePiece::jigsaw),
                Foundation.CODEC.optionalFieldOf("foundation", Foundation.DEFAULT).forGetter(SurfacePiece::foundation)
        ).apply(instance, SurfacePiece::new));
    }

    /**
     * Datapack field "surface_check", needs surface_piece.
     * Samples the terrain under the surface piece's corners and edges.
     * A spot is skipped when the anchor column sits too far from the median (cave openings, holes)
     * or the terrain under the piece is too uneven. use_median puts the piece on the median height.
     */
    public record SurfaceCheck(int maxAnchorDeviation, int maxSpread, boolean useMedian) {
        public static final Codec<SurfaceCheck> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                ranged("max_anchor_deviation", 1, 32).optionalFieldOf("max_anchor_deviation", 16).forGetter(SurfaceCheck::maxAnchorDeviation),
                ranged("max_spread", 4, 64).optionalFieldOf("max_spread", 64).forGetter(SurfaceCheck::maxSpread),
                Codec.BOOL.optionalFieldOf("use_median", true).forGetter(SurfaceCheck::useMedian)
        ).apply(instance, SurfaceCheck::new));
    }

    /**
     * Datapack field "guaranteed_room".
     * pool: the room that has to show up, max_count caps how often (1 to 4, default 1).
     * rooms_before: rooms between the entrance and that room, a number or an int provider (0 to 14, default 10).
     * counted_pools: pools that count as rooms, by default every pool with a jigsaw leading to the guaranteed pool.
     * strict (default true): the room always sits exactly rooms_before rooms deep, spots that can't manage it stay empty.
     * branch_depth: how far side branches grow off the main path. path_budget: placements the main path search may try.
     */
    public record GuaranteedRoom(RegistryEntry<StructurePool> pool, IntProvider roomsBefore,
                                 Optional<List<RegistryEntry<StructurePool>>> countedPools, int maxCount, boolean strict, int branchDepth,
                                 int pathBudget) {
        public static final Codec<GuaranteedRoom> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                StructurePool.REGISTRY_CODEC.fieldOf("pool").forGetter(GuaranteedRoom::pool),
                IntProvider.VALUE_CODEC.validate(provider -> provider.getMin() >= 0 && provider.getMax() <= MAX_ROOMS_BEFORE
                                ? DataResult.success(provider)
                                : DataResult.error(() -> "rooms_before must stay between 0 and " + MAX_ROOMS_BEFORE + ", got "
                                + provider.getMin() + ".." + provider.getMax()))
                        .optionalFieldOf("rooms_before", ConstantIntProvider.create(10)).forGetter(GuaranteedRoom::roomsBefore),
                StructurePool.REGISTRY_CODEC.listOf().optionalFieldOf("counted_pools").forGetter(GuaranteedRoom::countedPools),
                ranged("max_count", 1, 4).optionalFieldOf("max_count", 1).forGetter(GuaranteedRoom::maxCount),
                Codec.BOOL.optionalFieldOf("strict", true).forGetter(GuaranteedRoom::strict),
                ranged("branch_depth", 0, 12).optionalFieldOf("branch_depth", 4).forGetter(GuaranteedRoom::branchDepth),
                ranged("path_budget", 32, 4096).optionalFieldOf("path_budget", 512).forGetter(GuaranteedRoom::pathBudget)
        ).apply(instance, GuaranteedRoom::new));
    }

    public record AvoidBiomes(TagKey<Biome> biomes, int radius, int minY, int maxY) {
        public static final Codec<AvoidBiomes> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                TagKey.codec(RegistryKeys.BIOME).fieldOf("biomes").forGetter(AvoidBiomes::biomes),
                Codec.intRange(0, 256).fieldOf("radius").forGetter(AvoidBiomes::radius),
                Codec.INT.fieldOf("min_y").forGetter(AvoidBiomes::minY),
                Codec.INT.fieldOf("max_y").forGetter(AvoidBiomes::maxY)
        ).apply(instance, AvoidBiomes::new));
    }

    /**
     * Datapack field "avoid_structure_sets", default empty.
     * Entries of structure_set and chunk_count (1 to 16): no start when a random spread set like minecraft:villages
     * has a start chunk within chunk_count chunks.
     */
    public record AvoidStructureSet(RegistryKey<StructureSet> structureSet, int chunkCount) {
        public static final Codec<AvoidStructureSet> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                RegistryKey.createCodec(RegistryKeys.STRUCTURE_SET).fieldOf("structure_set").forGetter(AvoidStructureSet::structureSet),
                ranged("chunk_count", 1, 16).fieldOf("chunk_count").forGetter(AvoidStructureSet::chunkCount)
        ).apply(instance, AvoidStructureSet::new));
    }

    public static final MapCodec<AnchoredJigsawStructure> CODEC = RecordCodecBuilder.<AnchoredJigsawStructure>mapCodec(instance ->
            instance.group(
                    configCodecBuilder(instance),
                    StructurePool.REGISTRY_CODEC.fieldOf("start_pool").forGetter(s -> s.startPool),
                    Identifier.CODEC.fieldOf("start_jigsaw_name").forGetter(s -> s.startJigsawName),
                    ranged("size", 0, MAX_SIZE).fieldOf("size").forGetter(s -> s.size),
                    HeightProvider.CODEC.fieldOf("start_height").forGetter(s -> s.startHeight),
                    Heightmap.Type.CODEC.optionalFieldOf("project_start_to_heightmap").forGetter(s -> s.projectStartToHeightmap),
                    Codec.intRange(1, 128).optionalFieldOf("max_distance_from_center", 80).forGetter(s -> s.maxDistanceFromCenter),
                    GuaranteedRoom.CODEC.optionalFieldOf("guaranteed_room").forGetter(s -> s.guaranteedRoom),
                    ranged("attempts", 1, 8).optionalFieldOf("attempts", 3).forGetter(s -> s.attempts),
                    Stairway.CODEC.optionalFieldOf("stairway").forGetter(s -> s.stairway),
                    ranged("max_stairway_segments", 1, 64).optionalFieldOf("max_stairway_segments", 30).forGetter(s -> s.maxStairwaySegments),
                    SurfacePiece.CODEC.optionalFieldOf("surface_piece").forGetter(s -> s.surfacePiece),
                    AvoidBiomes.CODEC.optionalFieldOf("avoid_biomes").forGetter(s -> s.avoidBiomes),
                    SurfaceCheck.CODEC.optionalFieldOf("surface_check").forGetter(s -> s.surfaceCheck),
                    ranged("max_pieces", 16, 512).optionalFieldOf("max_pieces", 160).forGetter(s -> s.maxPieces),
                    AvoidStructureSet.CODEC.listOf().optionalFieldOf("avoid_structure_sets", List.of()).forGetter(s -> s.avoidStructureSets)
            ).apply(instance, AnchoredJigsawStructure::new)
    ).validate(AnchoredJigsawStructure::validate);

    private record PoolInfo(Set<StructurePool> counted, int stepsPerRoom) {
    }

    private final RegistryEntry<StructurePool> startPool;
    private final Identifier startJigsawName;
    private final int size;
    private final HeightProvider startHeight;
    private final Optional<Heightmap.Type> projectStartToHeightmap;
    private final int maxDistanceFromCenter;
    private final Optional<GuaranteedRoom> guaranteedRoom;
    private final int attempts;
    private final Optional<Stairway> stairway;
    private final int maxStairwaySegments;
    private final Optional<SurfacePiece> surfacePiece;
    private final Optional<AvoidBiomes> avoidBiomes;
    private final Optional<SurfaceCheck> surfaceCheck;
    private final int maxPieces;
    private final List<AvoidStructureSet> avoidStructureSets;
    private final AtomicReferenceArray<int[]> surfaceAreas = new AtomicReferenceArray<>(BlockRotation.values().length);
    private volatile PoolInfo poolInfo;

    public AnchoredJigsawStructure(
            Config config,
            RegistryEntry<StructurePool> startPool,
            Identifier startJigsawName,
            int size,
            HeightProvider startHeight,
            Optional<Heightmap.Type> projectStartToHeightmap,
            int maxDistanceFromCenter,
            Optional<GuaranteedRoom> guaranteedRoom,
            int attempts,
            Optional<Stairway> stairway,
            int maxStairwaySegments,
            Optional<SurfacePiece> surfacePiece,
            Optional<AvoidBiomes> avoidBiomes,
            Optional<SurfaceCheck> surfaceCheck,
            int maxPieces,
            List<AvoidStructureSet> avoidStructureSets
    ) {
        super(config);
        this.startPool = startPool;
        this.startJigsawName = startJigsawName;
        this.size = size;
        this.startHeight = startHeight;
        this.projectStartToHeightmap = projectStartToHeightmap;
        this.maxDistanceFromCenter = maxDistanceFromCenter;
        this.guaranteedRoom = guaranteedRoom;
        this.attempts = attempts;
        this.stairway = stairway;
        this.maxStairwaySegments = maxStairwaySegments;
        this.surfacePiece = surfacePiece;
        this.avoidBiomes = avoidBiomes;
        this.surfaceCheck = surfaceCheck;
        this.maxPieces = maxPieces;
        this.avoidStructureSets = avoidStructureSets;
    }

    private static DataResult<AnchoredJigsawStructure> validate(AnchoredJigsawStructure structure) {
        int maxPossibleExtent = switch (structure.getTerrainAdaptation()) {
            case NONE -> 0;
            case BURY, BEARD_THIN, BEARD_BOX, ENCAPSULATE -> 12;
        };
        if (structure.maxDistanceFromCenter + maxPossibleExtent > 128) {
            return DataResult.error(() -> "Anchored jigsaw structure size too large for chosen terrain adaptation");
        }
        return DataResult.success(structure);
    }

    @Override
    public Optional<StructurePosition> getStructurePosition(Context context) {
        ChunkPos chunkPos = context.chunkPos();
        if (this.avoidStructureSets.stream().anyMatch(avoid -> isNearStructureSet(context, avoid))) {
            return Optional.empty();
        }
        int x = chunkPos.getStartX();
        int z = chunkPos.getStartZ();
        int y = this.startHeight.get(context.random(), new HeightContext(context.chunkGenerator(), context.world()));
        TerrainSampler terrain = new TerrainSampler(context);
        int surfaceY = terrain.height(x, z);
        BlockPos biomeCheckPos = new BlockPos(x, surfaceY, z);
        RegistryEntry<Biome> biome = context.biomeSource().getBiome(BiomeCoords.fromBlock(x), BiomeCoords.fromBlock(surfaceY),
                BiomeCoords.fromBlock(z), context.noiseConfig().getMultiNoiseSampler());
        if (!this.getValidBiomes().contains(biome) || this.avoidBiomes.filter(avoid -> isNearAvoidedBiome(context, x, z, avoid)).isPresent()) {
            return Optional.empty();
        }
        BlockRotation rotation = BlockRotation.random(context.random());

        if (this.size == 0) {
            return singlePiece(context, new BlockPos(x, y, z), rotation).map(piece -> {
                StructurePiecesCollector pieces = new StructurePiecesCollector();
                pieces.addPiece(piece);
                return new StructurePosition(biomeCheckPos, Either.right(pieces));
            });
        }

        if (this.surfaceCheck.isPresent() && this.surfacePiece.isPresent()) {
            OptionalInt checked = checkSurface(context.structureTemplateManager(), terrain, x, z, surfaceY, rotation);
            if (checked.isEmpty()) {
                return Optional.empty();
            }
            surfaceY = checked.getAsInt();
        }

        StructureTemplateManager manager = context.structureTemplateManager();
        int stairwayTop = surfaceY + this.stairway.map(Stairway::topOffset).orElse(0);
        int segmentHeight = this.stairway.map(s -> s.element().getBoundingBox(manager, BlockPos.ORIGIN, BlockRotation.NONE).getBlockCountY()).orElse(1);
        if (this.stairway.isPresent()) {
            int span = stairwayTop - 1 - y;
            if (span < segmentHeight || span / segmentHeight > this.maxStairwaySegments) {
                return Optional.empty();
            }
            y = stairwayTop - 1 - segmentHeight * Math.floorDiv(span, segmentHeight);
        }
        BlockPos anchor = new BlockPos(x, y, z);

        PoolInfo info = this.guaranteedRoom.map(room -> poolInfo(context, room)).orElse(null);
        Optional<TombJigsawAssembler.Boss> boss = this.guaranteedRoom.map(room -> new TombJigsawAssembler.Boss(room.pool().value(),
                room.roomsBefore().get(context.random()), info.counted(), room.maxCount(), room.strict(), room.branchDepth(), room.pathBudget()));
        // Without the strict path search the boss room only shows up when the layout may grow deep enough to reach it.
        int depth = boss.filter(b -> !b.strict()).map(b -> Math.max(this.size, info.stepsPerRoom() * b.roomsBefore() + 2)).orElse(this.size);
        for (int attempt = 0; attempt < this.attempts; attempt++) {
            Optional<TombJigsawAssembler.Result> result = TombJigsawAssembler.assemble(context, this.startPool, this.startJigsawName, depth,
                    anchor, rotation, this.maxDistanceFromCenter, boss, StructureLiquidSettings.IGNORE_WATERLOGGING, this.maxPieces);
            if (result.isEmpty()) {
                continue;
            }
            if (!result.get().complete()) {
                if (boss.isPresent() && !boss.get().strict()) {
                    // A layout that grew a few rooms deep but had no space left for the room gets an earlier target next time.
                    // Layouts that died right at the entrance say nothing about the reachable depth, so they keep it.
                    int deepest = result.get().deepestRooms();
                    boss = boss.map(b -> deepest >= Math.min(3, b.roomsBefore())
                            ? new TombJigsawAssembler.Boss(b.pool(), Math.max(0, Math.min(b.roomsBefore(), deepest) - 1), b.countedPools(),
                            b.maxCount(), false, b.branchDepth(), b.pathBudget())
                            : b);
                }
                continue;
            }
            return finish(context, terrain, anchor, rotation, stairwayTop, segmentHeight, biomeCheckPos, result.get());
        }
        if (LNEPlatform.isDevelopmentEnvironment()) {
            LneMod.LOGGER.warn("Anchored jigsaw structure at {} found no layout with its guaranteed room after {} attempts", chunkPos, this.attempts);
        }
        return Optional.empty();
    }

    private OptionalInt checkSurface(StructureTemplateManager manager, TerrainSampler terrain, int x, int z, int anchorHeight,
                                     BlockRotation rotation) {
        SurfaceCheck check = this.surfaceCheck.get();
        int[] area = surfaceArea(manager, rotation);
        if (area == null) {
            return OptionalInt.of(anchorHeight);
        }
        int minX = x + area[0];
        int minZ = z + area[1];
        int maxX = x + area[2];
        int maxZ = z + area[3];
        int midX = Math.floorDiv(minX + maxX, 2);
        int midZ = Math.floorDiv(minZ + maxZ, 2);
        int[] heights = {
                anchorHeight,
                terrain.height(minX + 2, minZ + 2), terrain.height(maxX - 2, minZ + 2),
                terrain.height(minX + 2, maxZ - 2), terrain.height(maxX - 2, maxZ - 2),
                terrain.height(midX, minZ), terrain.height(midX, maxZ),
                terrain.height(minX, midZ), terrain.height(maxX, midZ)
        };
        Arrays.sort(heights);
        int median = heights[heights.length / 2];
        int deviation = anchorHeight - median;
        int spread = heights[heights.length - 1] - heights[0];
        boolean rejected = Math.abs(deviation) > check.maxAnchorDeviation() || spread > check.maxSpread();
        if (rejected) {
            return OptionalInt.empty();
        }
        return OptionalInt.of(check.useMedian() ? median : anchorHeight);
    }

    private int[] surfaceArea(StructureTemplateManager manager, BlockRotation rotation) {
        int[] cached = this.surfaceAreas.get(rotation.ordinal());
        if (cached != null) {
            return cached;
        }
        SurfacePiece surface = this.surfacePiece.get();
        String name = surface.jigsaw().toString();
        int minX = Integer.MAX_VALUE;
        int minZ = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE;
        int maxZ = Integer.MIN_VALUE;
        for (StructurePoolElement element : TombJigsawAssembler.distinct(surface.pool().value().getElementIndicesInRandomOrder(Random.create(0L)))) {
            if (element == EmptyPoolElement.INSTANCE) {
                continue;
            }
            Optional<BlockPos> local = namedJigsaw(element, manager, rotation, name);
            if (local.isEmpty()) {
                continue;
            }
            BlockBox box = element.getBoundingBox(manager, BlockPos.ORIGIN.subtract(local.get()), rotation);
            minX = Math.min(minX, box.getMinX());
            minZ = Math.min(minZ, box.getMinZ());
            maxX = Math.max(maxX, box.getMaxX());
            maxZ = Math.max(maxZ, box.getMaxZ());
        }
        if (minX > maxX) {
            return null;
        }
        int[] area = {minX, minZ, maxX, maxZ};
        this.surfaceAreas.set(rotation.ordinal(), area);
        return area;
    }

    private static Optional<BlockPos> namedJigsaw(StructurePoolElement element, StructureTemplateManager manager, BlockRotation rotation, String name) {
        return element.getStructureBlockInfos(manager, BlockPos.ORIGIN, rotation, Random.create(0L)).stream()
                .filter(info -> info.nbt() != null && name.equals(info.nbt().getString("name")))
                .map(StructureTemplate.StructureBlockInfo::pos)
                .findFirst();
    }

    private Optional<StructurePosition> finish(Context context, TerrainSampler terrain, BlockPos anchor, BlockRotation rotation, int stairwayTop,
                                               int segmentHeight, BlockPos biomeCheckPos, TombJigsawAssembler.Result result) {
        StructureTemplateManager manager = context.structureTemplateManager();
        StructurePiecesCollector pieces = new StructurePiecesCollector();
        result.pieces().forEach(pieces::addPiece);
        Integer stairTop = null;
        BlockBox shaft = null;
        if (this.stairway.isPresent()) {
            UnadaptedPoolElement element = new UnadaptedPoolElement(this.stairway.get().element());
            Optional<BlockPos> local = element.getStructureBlockInfos(manager, BlockPos.ORIGIN, rotation, context.random()).stream()
                    .map(StructureTemplate.StructureBlockInfo::pos)
                    .min(Comparator.comparingInt(BlockPos::getY));
            int bottom = result.startJigsaw().getY();
            int shift = Math.floorMod(stairwayTop - 1 - bottom, segmentHeight);
            if (shift != 0) {
                pieces.shift(shift);
                bottom += shift;
            }
            int segments = (stairwayTop - 1 - bottom) / segmentHeight;
            if (local.isEmpty() || segments < 1 || segments > this.maxStairwaySegments) {
                return Optional.empty();
            }
            for (int i = 0; i < segments; i++) {
                BlockPos origin = new BlockPos(anchor.getX(), bottom + 1 + i * segmentHeight, anchor.getZ()).subtract(local.get());
                BlockBox box = element.getBoundingBox(manager, origin, rotation);
                pieces.addPiece(new PoolStructurePiece(manager, element, origin, 0, rotation, box, StructureLiquidSettings.IGNORE_WATERLOGGING));
                shaft = box;
            }
            stairTop = bottom + segments * segmentHeight;
        }
        if (this.surfacePiece.isPresent() && !addSurfacePiece(context, terrain, pieces, anchor, rotation, stairTop, shaft)) {
            return Optional.empty();
        }
        return Optional.of(new StructurePosition(biomeCheckPos, Either.right(pieces)));
    }

    private boolean addSurfacePiece(Context context, TerrainSampler terrain, StructurePiecesCollector pieces, BlockPos anchor, BlockRotation rotation,
                                    Integer stairTop, BlockBox shaft) {
        StructureTemplateManager manager = context.structureTemplateManager();
        SurfacePiece surface = this.surfacePiece.get();
        StructurePoolElement raw = surface.pool().value().getRandomElement(context.random());
        if (raw == EmptyPoolElement.INSTANCE) {
            return false;
        }
        StructurePoolElement inner = raw instanceof UnadaptedPoolElement unadapted ? unadapted.element() : raw;
        UnadaptedPoolElement element = raw instanceof UnadaptedPoolElement unadapted ? unadapted : new UnadaptedPoolElement(raw);
        String name = surface.jigsaw().toString();
        Optional<BlockPos> local = element.getStructureBlockInfos(manager, BlockPos.ORIGIN, rotation, context.random()).stream()
                .filter(info -> info.nbt() != null && name.equals(info.nbt().getString("name")))
                .map(StructureTemplate.StructureBlockInfo::pos)
                .findFirst();
        if (local.isEmpty()) {
            LneMod.LOGGER.error("No jigsaw {} found in surface pool {}", surface.jigsaw(),
                    surface.pool().getKey().map(key -> key.getValue().toString()).orElse("<unregistered>"));
            return false;
        }
        int groundLevelDelta = inner.getGroundLevelDelta();
        BlockPos origin;
        if (stairTop != null) {
            origin = new BlockPos(anchor.getX(), stairTop + 1, anchor.getZ()).subtract(local.get());
        } else {
            int ground = terrain.height(anchor.getX(), anchor.getZ());
            origin = new BlockPos(anchor.getX() - local.get().getX(), ground - groundLevelDelta, anchor.getZ() - local.get().getZ());
        }
        BlockBox box = element.getBoundingBox(manager, origin, rotation);
        StructureTemplate template = inner instanceof GroundedPoolElement grounded ? grounded.template(manager) : null;
        pieces.addPiece(new SkullFoundationPiece(box, origin, rotation, template, groundLevelDelta, shaft, surface.foundation(),
                sampleGrid(terrain, box, surface.foundation().marginMax()), context.world().getBottomY()));
        pieces.addPiece(new PoolStructurePiece(manager, element, origin, groundLevelDelta, rotation, box,
                StructureLiquidSettings.IGNORE_WATERLOGGING));
        return true;
    }

    private static SkullFoundationPiece.Terrain sampleGrid(TerrainSampler terrain, BlockBox box, int margin) {
        int minX = box.getMinX() - margin;
        int minZ = box.getMinZ() - margin;
        int span = Math.max(box.getMaxX() - box.getMinX(), box.getMaxZ() - box.getMinZ()) + 2 * margin;
        int count = Math.ceilDiv(span, SkullFoundationPiece.GRID_MAX_STEP) + 1;
        int step = Math.max(1, Math.ceilDiv(span, count - 1));
        int[] heights = new int[count * count];
        for (int iz = 0; iz < count; iz++) {
            for (int ix = 0; ix < count; ix++) {
                heights[iz * count + ix] = terrain.height(minX + ix * step, minZ + iz * step) - 1;
            }
        }
        return new SkullFoundationPiece.Terrain(heights, minX, minZ, step, count);
    }

    private PoolInfo poolInfo(Context context, GuaranteedRoom room) {
        PoolInfo cached = this.poolInfo;
        if (cached != null) {
            return cached;
        }
        Map<StructurePool, Set<StructurePool>> graph = poolGraph(context.dynamicRegistryManager().get(RegistryKeys.TEMPLATE_POOL),
                context.structureTemplateManager());
        StructurePool target = room.pool().value();
        Set<StructurePool> counted = Collections.newSetFromMap(new IdentityHashMap<>());
        if (room.countedPools().isPresent()) {
            room.countedPools().get().forEach(entry -> counted.add(entry.value()));
        } else {
            graph.forEach((pool, next) -> {
                if (next.contains(target)) {
                    counted.add(pool);
                }
            });
        }
        PoolInfo info = new PoolInfo(counted, stepsPerRoom(graph, counted));
        this.poolInfo = info;
        return info;
    }

    private Map<StructurePool, Set<StructurePool>> poolGraph(Registry<StructurePool> registry, StructureTemplateManager manager) {
        Map<StructurePool, Set<StructurePool>> graph = new IdentityHashMap<>();
        ArrayDeque<StructurePool> queue = new ArrayDeque<>();
        queue.add(this.startPool.value());
        graph.put(this.startPool.value(), Collections.newSetFromMap(new IdentityHashMap<>()));
        while (!queue.isEmpty()) {
            StructurePool pool = queue.poll();
            Set<StructurePool> edges = graph.get(pool);
            for (StructurePoolElement element : TombJigsawAssembler.distinct(pool.getElementIndicesInRandomOrder(Random.create(0L)))) {
                for (StructureTemplate.StructureBlockInfo info : element.getStructureBlockInfos(manager, BlockPos.ORIGIN, BlockRotation.NONE,
                        Random.create(0L))) {
                    Identifier id = info.nbt() != null ? Identifier.tryParse(info.nbt().getString("pool")) : null;
                    StructurePool next = id != null ? registry.get(id) : null;
                    if (next == null) {
                        continue;
                    }
                    edges.add(next);
                    for (StructurePool reached : List.of(next, next.getFallback().value())) {
                        if (!graph.containsKey(reached)) {
                            graph.put(reached, Collections.newSetFromMap(new IdentityHashMap<>()));
                            queue.add(reached);
                        }
                    }
                }
            }
        }
        return graph;
    }

    private static int stepsPerRoom(Map<StructurePool, Set<StructurePool>> graph, Set<StructurePool> counted) {
        int best = Integer.MAX_VALUE;
        for (StructurePool from : counted) {
            Map<StructurePool, Integer> distance = new IdentityHashMap<>();
            ArrayDeque<StructurePool> queue = new ArrayDeque<>();
            distance.put(from, 0);
            queue.add(from);
            while (!queue.isEmpty()) {
                StructurePool pool = queue.poll();
                int next = distance.get(pool) + 1;
                if (next >= best) {
                    break;
                }
                for (StructurePool to : graph.getOrDefault(pool, Set.of())) {
                    if (counted.contains(to)) {
                        best = Math.min(best, next);
                    } else if (!distance.containsKey(to)) {
                        distance.put(to, next);
                        queue.add(to);
                    }
                }
            }
        }
        return best == Integer.MAX_VALUE ? 1 : best;
    }

    private Optional<PoolStructurePiece> singlePiece(Context context, BlockPos anchor, BlockRotation rotation) {
        StructureTemplateManager manager = context.structureTemplateManager();
        StructurePoolElement element = this.startPool.value().getRandomElement(context.random());
        String name = this.startJigsawName.toString();
        Optional<BlockPos> local = element.getStructureBlockInfos(manager, BlockPos.ORIGIN, rotation, context.random()).stream()
                .filter(info -> info.nbt() != null && name.equals(info.nbt().getString("name")))
                .map(StructureTemplate.StructureBlockInfo::pos)
                .findFirst();
        if (local.isEmpty()) {
            return Optional.empty();
        }
        BlockPos origin = anchor.subtract(local.get());
        BlockBox box = element.getBoundingBox(manager, origin, rotation);
        if (this.projectStartToHeightmap.isPresent()) {
            int ground = anchor.getY() + context.chunkGenerator().getHeightOnGround(anchor.getX(), anchor.getZ(),
                    this.projectStartToHeightmap.get(), context.world(), context.noiseConfig());
            origin = origin.up(ground - (box.getMinY() + element.getGroundLevelDelta()));
            box = element.getBoundingBox(manager, origin, rotation);
        }
        return Optional.of(new PoolStructurePiece(manager, element, origin, element.getGroundLevelDelta(), rotation, box,
                StructureLiquidSettings.IGNORE_WATERLOGGING));
    }

    private static boolean isNearAvoidedBiome(Context context, int x, int z, AvoidBiomes avoid) {
        int step = 16;
        int verticalStep = Math.max(1, (avoid.maxY() - avoid.minY()) / 2);
        for (int dx = -avoid.radius(); dx <= avoid.radius(); dx += step) {
            for (int dz = -avoid.radius(); dz <= avoid.radius(); dz += step) {
                for (int y = avoid.minY(); y <= avoid.maxY(); y += verticalStep) {
                    RegistryEntry<Biome> biome = context.biomeSource().getBiome(BiomeCoords.fromBlock(x + dx), BiomeCoords.fromBlock(y),
                            BiomeCoords.fromBlock(z + dz), context.noiseConfig().getMultiNoiseSampler());
                    if (biome.isIn(avoid.biomes())) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static boolean isNearStructureSet(Context context, AvoidStructureSet avoid) {
        Optional<StructureSet> set = context.dynamicRegistryManager().get(RegistryKeys.STRUCTURE_SET).getOrEmpty(avoid.structureSet());
        if (set.isEmpty() || !(set.get().placement() instanceof RandomSpreadStructurePlacement placement)) {
            return false;
        }
        ChunkPos center = context.chunkPos();
        int spacing = placement.getSpacing();
        int radius = avoid.chunkCount();
        for (int regionX = Math.floorDiv(center.x - radius, spacing); regionX <= Math.floorDiv(center.x + radius, spacing); regionX++) {
            for (int regionZ = Math.floorDiv(center.z - radius, spacing); regionZ <= Math.floorDiv(center.z + radius, spacing); regionZ++) {
                ChunkPos start = placement.getStartChunk(context.seed(), regionX * spacing, regionZ * spacing);
                if (Math.abs(start.x - center.x) <= radius && Math.abs(start.z - center.z) <= radius) {
                    return true;
                }
            }
        }
        return false;
    }

    // Noise surface heights (first free block above the ground), each column sampled once per structure start.
    private static final class TerrainSampler {
        private final Context context;
        private final Long2IntOpenHashMap heights = new Long2IntOpenHashMap();

        TerrainSampler(Context context) {
            this.context = context;
            this.heights.defaultReturnValue(Integer.MIN_VALUE);
        }

        int height(int x, int z) {
            long key = ChunkPos.toLong(x, z);
            int cached = this.heights.get(key);
            if (cached != Integer.MIN_VALUE) {
                return cached;
            }
            int height = this.context.chunkGenerator().getHeightOnGround(x, z, Heightmap.Type.WORLD_SURFACE_WG, this.context.world(),
                    this.context.noiseConfig());
            this.heights.put(key, height);
            return height;
        }
    }

    @Override
    public StructureType<?> getType() {
        return ModStructureTypes.ANCHORED_JIGSAW;
    }
}
