package lne.worldgen.structure;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.structure.StructureContext;
import net.minecraft.structure.StructurePiece;
import net.minecraft.structure.StructureTemplate;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.chunk.ChunkGenerator;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Blends the terrain around the skull entrance.
 * Columns under the skull are filled down to the ground, the ring around it slopes from the skull's ground level
 * to the sampled terrain height, so the skull neither sits on a block of stone nor in a pit.
 * Every column only reads its own blocks plus the stored terrain grid, so the result doesn't depend on chunk order.
 */
public class SkullFoundationPiece extends StructurePiece {
    public static final int GRID_MAX_STEP = 32;
    private static final int EDGE_WINDOW = 24;
    private static final int LEGACY_MARGIN = 6;
    private static final int LEGACY_MAX_FILL = 24;
    private static final int SUBSOIL_DEPTH = 3;
    private static final int STONE_SEARCH = 32;
    private static final Set<String> IGNORED_BLOCKS = Set.of("minecraft:air", "minecraft:cave_air", "minecraft:void_air",
            "minecraft:structure_void", "minecraft:jigsaw", "minecraft:structure_block");
    private static final Map<StructureTemplate, int[]> FOOTPRINTS = new WeakHashMap<>();

    // Terrain top block heights on a grid, x-major rows of width entries.
    public record Terrain(int[] heights, int minX, int minZ, int step, int width) {
        double at(int x, int z) {
            int depth = this.heights.length / this.width;
            double fx = (x - this.minX) / (double) this.step;
            double fz = (z - this.minZ) / (double) this.step;
            int ix = MathHelper.clamp(MathHelper.floor(fx), 0, Math.max(0, this.width - 2));
            int iz = MathHelper.clamp(MathHelper.floor(fz), 0, Math.max(0, depth - 2));
            int ix2 = Math.min(ix + 1, this.width - 1);
            int iz2 = Math.min(iz + 1, depth - 1);
            double tx = MathHelper.clamp(fx - ix, 0.0, 1.0);
            double tz = MathHelper.clamp(fz - iz, 0.0, 1.0);
            double top = MathHelper.lerp(tx, this.heights[iz * this.width + ix], this.heights[iz * this.width + ix2]);
            double bottom = MathHelper.lerp(tx, this.heights[iz2 * this.width + ix], this.heights[iz2 * this.width + ix2]);
            return MathHelper.lerp(tz, top, bottom);
        }
    }

    private final int groundY;
    private final int skullMinY;
    private final int topY;
    private final int sizeX;
    private final int sizeZ;
    private final byte[] footprint;
    private final int[] shaft;
    private final Terrain terrain;
    private final int marginMin;
    private final int marginMax;
    private final float slope;
    private final int maxFill;
    private final int terrace;
    private int[] distances;

    // The shaft is the stairway's column, it stays open. Without a stairway it can be null.
    // The bounding box sits flat at the bottom of the world on purpose.
    // Terrain adaptation buries every non-jigsaw piece box, so a box around the skull would bury the skull and the slope.
    public SkullFoundationPiece(BlockBox skullBox, BlockPos origin, BlockRotation rotation, StructureTemplate template, int groundLevelDelta,
                                BlockBox shaft, AnchoredJigsawStructure.Foundation foundation, Terrain terrain, int bottomY) {
        super(ModStructureTypes.SKULL_FOUNDATION, 0, new BlockBox(skullBox.getMinX() - foundation.marginMax(), bottomY + 1,
                skullBox.getMinZ() - foundation.marginMax(), skullBox.getMaxX() + foundation.marginMax(), bottomY + 1,
                skullBox.getMaxZ() + foundation.marginMax()));
        this.skullMinY = skullBox.getMinY();
        this.topY = skullBox.getMaxY();
        this.groundY = this.skullMinY + Math.max(0, groundLevelDelta - 1);
        this.sizeX = this.boundingBox.getBlockCountX();
        this.sizeZ = this.boundingBox.getBlockCountZ();
        this.terrain = terrain;
        this.marginMin = foundation.marginMin();
        this.marginMax = foundation.marginMax();
        this.slope = foundation.slope();
        this.maxFill = foundation.maxFill();
        this.terrace = foundation.terraceHeight();
        this.footprint = new byte[this.sizeX * this.sizeZ];
        Arrays.fill(this.footprint, (byte) -1);
        int[] columns = template != null ? footprintOf(template) : null;
        if (columns == null) {
            for (int x = skullBox.getMinX(); x <= skullBox.getMaxX(); x++) {
                for (int z = skullBox.getMinZ(); z <= skullBox.getMaxZ(); z++) {
                    this.footprint[index(x, z)] = 0;
                }
            }
        } else {
            for (int i = 0; i < columns.length; i += 3) {
                BlockPos pos = origin.add(new BlockPos(columns[i], 0, columns[i + 2]).rotate(rotation));
                int index = index(pos.getX(), pos.getZ());
                if (index >= 0) {
                    this.footprint[index] = (byte) Math.min(127, columns[i + 1]);
                }
            }
        }
        this.shaft = shaft != null ? new int[]{shaft.getMinX(), shaft.getMinZ(), shaft.getMaxX(), shaft.getMaxZ()} : new int[]{0, 0, -1, -1};
    }

    public SkullFoundationPiece(StructureContext context, NbtCompound nbt) {
        super(ModStructureTypes.SKULL_FOUNDATION, nbt);
        this.groundY = nbt.getInt("ground_y");
        this.skullMinY = nbt.getInt("skull_min_y");
        this.topY = nbt.contains("top_y", NbtElement.INT_TYPE) ? nbt.getInt("top_y") : this.boundingBox.getMaxY();
        this.sizeX = this.boundingBox.getBlockCountX();
        this.sizeZ = this.boundingBox.getBlockCountZ();
        byte[] stored = nbt.getByteArray("footprint");
        this.footprint = stored.length == this.sizeX * this.sizeZ ? stored : new byte[this.sizeX * this.sizeZ];
        int[] storedShaft = nbt.getIntArray("shaft");
        this.shaft = storedShaft.length == 4 ? storedShaft : new int[]{0, 0, -1, -1};
        int[] heights = nbt.getIntArray("terrain");
        int width = nbt.getInt("grid_w");
        // Pieces saved before the blended ring existed keep the old fixed margin.
        if (heights.length > 0 && width > 0 && heights.length % width == 0) {
            this.terrain = new Terrain(heights, nbt.getInt("grid_min_x"), nbt.getInt("grid_min_z"), Math.max(1, nbt.getInt("grid_step")), width);
            this.marginMin = nbt.getInt("margin_min");
            this.marginMax = nbt.getInt("margin_max");
            this.slope = nbt.getFloat("slope");
            this.maxFill = nbt.getInt("max_fill");
            this.terrace = nbt.getInt("terrace");
        } else {
            this.terrain = null;
            this.marginMin = LEGACY_MARGIN;
            this.marginMax = LEGACY_MARGIN;
            this.slope = 0.0F;
            this.maxFill = LEGACY_MAX_FILL;
            this.terrace = 0;
        }
    }

    public int skullMinY() {
        return this.skullMinY;
    }

    @Override
    protected void writeNbt(StructureContext context, NbtCompound nbt) {
        nbt.putInt("ground_y", this.groundY);
        nbt.putInt("skull_min_y", this.skullMinY);
        nbt.putInt("top_y", this.topY);
        nbt.putByteArray("footprint", this.footprint);
        nbt.putIntArray("shaft", this.shaft);
        if (this.terrain != null) {
            nbt.putIntArray("terrain", this.terrain.heights());
            nbt.putInt("grid_min_x", this.terrain.minX());
            nbt.putInt("grid_min_z", this.terrain.minZ());
            nbt.putInt("grid_step", this.terrain.step());
            nbt.putInt("grid_w", this.terrain.width());
            nbt.putInt("margin_min", this.marginMin);
            nbt.putInt("margin_max", this.marginMax);
            nbt.putFloat("slope", this.slope);
            nbt.putInt("max_fill", this.maxFill);
            nbt.putInt("terrace", this.terrace);
        }
    }

    private int index(int x, int z) {
        int dx = x - this.boundingBox.getMinX();
        int dz = z - this.boundingBox.getMinZ();
        if (dx < 0 || dz < 0 || dx >= this.sizeX || dz >= this.sizeZ) {
            return -1;
        }
        return dx * this.sizeZ + dz;
    }

    // Lowest skull block per template column, as x/y/z triples.
    private static int[] footprintOf(StructureTemplate template) {
        synchronized (FOOTPRINTS) {
            int[] cached = FOOTPRINTS.get(template);
            if (cached != null) {
                return cached;
            }
        }
        NbtCompound nbt = template.writeNbt(new NbtCompound());
        NbtList palette = nbt.contains("palette", NbtElement.LIST_TYPE) ? nbt.getList("palette", NbtElement.COMPOUND_TYPE)
                : nbt.getList("palettes", NbtElement.LIST_TYPE).getList(0);
        boolean[] ignored = new boolean[palette.size()];
        for (int i = 0; i < palette.size(); i++) {
            ignored[i] = IGNORED_BLOCKS.contains(palette.getCompound(i).getString("Name"));
        }
        int sizeX = Math.max(1, template.getSize().getX());
        int sizeZ = Math.max(1, template.getSize().getZ());
        int[] lowest = new int[sizeX * sizeZ];
        Arrays.fill(lowest, Integer.MAX_VALUE);
        NbtList blocks = nbt.getList("blocks", NbtElement.COMPOUND_TYPE);
        for (int i = 0; i < blocks.size(); i++) {
            NbtCompound block = blocks.getCompound(i);
            int state = block.getInt("state");
            if (state < 0 || state >= ignored.length || ignored[state]) {
                continue;
            }
            NbtList pos = block.getList("pos", NbtElement.INT_TYPE);
            int x = pos.getInt(0);
            int y = pos.getInt(1);
            int z = pos.getInt(2);
            if (x >= 0 && z >= 0 && x < sizeX && z < sizeZ) {
                lowest[x * sizeZ + z] = Math.min(lowest[x * sizeZ + z], y);
            }
        }
        int count = 0;
        for (int value : lowest) {
            if (value != Integer.MAX_VALUE) {
                count++;
            }
        }
        int[] columns = new int[count * 3];
        int n = 0;
        for (int x = 0; x < sizeX; x++) {
            for (int z = 0; z < sizeZ; z++) {
                int value = lowest[x * sizeZ + z];
                if (value != Integer.MAX_VALUE) {
                    columns[n++] = x;
                    columns[n++] = value;
                    columns[n++] = z;
                }
            }
        }
        synchronized (FOOTPRINTS) {
            FOOTPRINTS.put(template, columns);
        }
        return columns;
    }

    // Horizontal distance of every column to the nearest skull column, capped past the outer margin.
    private int[] distances() {
        if (this.distances != null) {
            return this.distances;
        }
        int[] result = new int[this.footprint.length];
        Arrays.fill(result, this.marginMax + 1);
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        for (int i = 0; i < this.footprint.length; i++) {
            if (this.footprint[i] >= 0) {
                result[i] = 0;
                queue.add(i);
            }
        }
        while (!queue.isEmpty()) {
            int current = queue.poll();
            int cx = current / this.sizeZ;
            int cz = current % this.sizeZ;
            int next = result[current] + 1;
            if (next > this.marginMax) {
                continue;
            }
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    int nx = cx + dx;
                    int nz = cz + dz;
                    if (nx < 0 || nz < 0 || nx >= this.sizeX || nz >= this.sizeZ) {
                        continue;
                    }
                    int index = nx * this.sizeZ + nz;
                    if (result[index] > next) {
                        result[index] = next;
                        queue.add(index);
                    }
                }
            }
        }
        this.distances = result;
        return result;
    }

    private static boolean isGround(BlockState state) {
        return !state.isAir() && state.getFluidState().isEmpty() && !state.isReplaceable()
                && !state.isIn(BlockTags.LEAVES) && !state.isIn(BlockTags.LOGS);
    }

    private boolean inShaft(int x, int z) {
        return x >= this.shaft[0] && x <= this.shaft[2] && z >= this.shaft[1] && z <= this.shaft[3];
    }

    @Override
    public void generate(StructureWorldAccess world, StructureAccessor structureAccessor, ChunkGenerator chunkGenerator, Random random,
                         BlockBox chunkBox, ChunkPos chunkPos, BlockPos pivot) {
        int[] distance = distances();
        BlockPos.Mutable pos = new BlockPos.Mutable();
        int minX = Math.max(chunkBox.getMinX(), this.boundingBox.getMinX());
        int maxX = Math.min(chunkBox.getMaxX(), this.boundingBox.getMaxX());
        int minZ = Math.max(chunkBox.getMinZ(), this.boundingBox.getMinZ());
        int maxZ = Math.min(chunkBox.getMaxZ(), this.boundingBox.getMaxZ());
        if (this.terrain == null) {
            generateLegacy(world, pos, distance, minX, maxX, minZ, maxZ);
            return;
        }
        int bottom = world.getBottomY();
        int worldTop = world.getTopY() - 1;
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                int index = index(x, z);
                int d = distance[index];
                if (d > this.marginMax) {
                    continue;
                }
                double terrainY = this.terrain.at(x, z);
                // Starts at the column's real top, a hill higher than the sampled grid would otherwise keep a floating cap.
                int columnTop = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, x, z) - 1;
                int clearTop = Math.min(worldTop, Math.max(Math.max(this.topY, columnTop), MathHelper.ceil(terrainY) + EDGE_WINDOW + 2));
                if (d == 0) {
                    clearAbove(world, pos, x, z, this.groundY, clearTop);
                    if (!inShaft(x, z)) {
                        int fillTop = this.footprint[index] <= this.groundY - this.skullMinY ? this.skullMinY + this.footprint[index] - 1 : this.groundY;
                        fill(world, pos, x, z, fillTop, Math.max(bottom, fillTop - this.maxFill), false);
                    }
                    continue;
                }
                double delta = terrainY - this.groundY;
                int reach = MathHelper.clamp(MathHelper.ceil(Math.abs(delta) * this.slope), this.marginMin, this.marginMax);
                if (d >= reach) {
                    continue;
                }
                // Towards its outer edge the ring follows this column's real ground, so it meets the untouched terrain without a step.
                // Closer to the skull the smooth grid height wins and small dips get filled.
                int actual = groundHeight(world, pos, x, z, clearTop, MathHelper.floor(terrainY) - EDGE_WINDOW - 1);
                double t = d / (double) reach;
                double end = actual == Integer.MIN_VALUE ? terrainY
                        : terrainY + t * t * t * MathHelper.clamp(actual - terrainY, -EDGE_WINDOW, EDGE_WINDOW);
                int target = target(x, z, d, reach, end - this.groundY);
                boolean snow = clearAbove(world, pos, x, z, target, clearTop);
                if (!inShaft(x, z)) {
                    snow |= fill(world, pos, x, z, target, Math.max(bottom, target - this.maxFill), true);
                }
                if (snow && world.getBlockState(pos.set(x, target + 1, z)).isAir() && Blocks.SNOW.getDefaultState().canPlaceAt(world, pos)) {
                    world.setBlockState(pos, Blocks.SNOW.getDefaultState(), Block.NOTIFY_LISTENERS);
                }
            }
        }
    }

    // Height of the blended ground at ring distance d: smoothstep from the skull's ground level out to the terrain.
    private int target(int x, int z, int d, int reach, double delta) {
        double t = d / (double) reach;
        double eased = t * t * (3.0 - 2.0 * t);
        int target = (int) Math.round(this.groundY + delta * eased);
        if (this.terrace > 0) {
            return this.groundY + Math.round((target - this.groundY) / (float) this.terrace) * this.terrace;
        }
        if (d >= 2 && reach - d >= 2 && Math.abs(delta) >= 3) {
            target += (int) Math.floorMod(MathHelper.hashCode(x, 0, z) >> 16, 3L) - 1;
        }
        return target;
    }

    private static int groundHeight(StructureWorldAccess world, BlockPos.Mutable pos, int x, int z, int top, int limit) {
        for (int y = top; y >= limit; y--) {
            if (isGround(world.getBlockState(pos.set(x, y, z)))) {
                return y;
            }
        }
        return Integer.MIN_VALUE;
    }

    private static BlockState asFill(BlockState state) {
        if (state.isOf(Blocks.POWDER_SNOW)) {
            return Blocks.SNOW_BLOCK.getDefaultState();
        }
        return state.hasBlockEntity() ? Blocks.DIRT.getDefaultState() : state;
    }

    // Clears everything above allowedTop and moves the old surface block down onto it. Returns whether the column had a snow layer.
    private static boolean clearAbove(StructureWorldAccess world, BlockPos.Mutable pos, int x, int z, int allowedTop, int top) {
        BlockState surface = null;
        boolean snow = false;
        boolean first = true;
        for (int y = top; y > allowedTop; y--) {
            BlockState state = world.getBlockState(pos.set(x, y, z));
            if (state.isAir()) {
                continue;
            }
            if (first) {
                snow = state.isOf(Blocks.SNOW);
                first = false;
            }
            if (surface == null && isGround(state) && !state.hasBlockEntity()) {
                surface = asFill(state);
            }
            world.setBlockState(pos, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS);
        }
        if (surface != null && isGround(world.getBlockState(pos.set(x, allowedTop, z)))) {
            world.setBlockState(pos, surface, Block.NOTIFY_LISTENERS);
        }
        return snow;
    }

    // Fills the column up to fillTop: surface block on top, a few blocks of subsoil, stone below. Returns whether the old ground had snow on it.
    private static boolean fill(StructureWorldAccess world, BlockPos.Mutable pos, int x, int z, int fillTop, int limit, boolean exposed) {
        int ground = Integer.MIN_VALUE;
        for (int y = fillTop; y >= limit; y--) {
            if (isGround(world.getBlockState(pos.set(x, y, z)))) {
                ground = y;
                break;
            }
        }
        if (ground == Integer.MIN_VALUE || ground >= fillTop) {
            return false;
        }
        boolean snow = world.getBlockState(pos.set(x, ground + 1, z)).isOf(Blocks.SNOW);
        BlockState surface = asFill(world.getBlockState(pos.set(x, ground, z)));
        BlockState below = world.getBlockState(pos.set(x, ground - 1, z));
        BlockState subsoil = isGround(below) ? asFill(below) : surface;
        BlockState stone = null;
        for (int y = fillTop; y >= ground; y--) {
            int depth = fillTop - y;
            BlockState state;
            if (depth == 0) {
                state = exposed ? surface : subsoil;
            } else if (depth <= SUBSOIL_DEPTH) {
                state = subsoil;
            } else {
                if (stone == null) {
                    stone = findStone(world, pos, x, z, ground - 1);
                }
                state = stone;
            }
            world.setBlockState(pos.set(x, y, z), state, Block.NOTIFY_LISTENERS);
        }
        return snow;
    }

    private static BlockState findStone(StructureWorldAccess world, BlockPos.Mutable pos, int x, int z, int from) {
        int limit = Math.max(world.getBottomY(), from - STONE_SEARCH);
        for (int y = from; y >= limit; y--) {
            BlockState state = world.getBlockState(pos.set(x, y, z));
            if (state.isIn(BlockTags.BASE_STONE_OVERWORLD)) {
                return state;
            }
        }
        return Blocks.STONE.getDefaultState();
    }

    private void generateLegacy(StructureWorldAccess world, BlockPos.Mutable pos, int[] distance, int minX, int maxX, int minZ, int maxZ) {
        int bottom = Math.max(this.boundingBox.getMinY(), world.getBottomY());
        int top = Math.min(this.topY, world.getTopY() - 1);
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                int index = index(x, z);
                int d = distance[index];
                if (d > LEGACY_MARGIN) {
                    continue;
                }
                legacyClearAbove(world, pos, x, z, this.groundY + Math.max(0, d - 1), top);
                if (inShaft(x, z)) {
                    continue;
                }
                int fillTop;
                if (d == 0 && this.footprint[index] <= this.groundY - this.skullMinY) {
                    fillTop = this.skullMinY + this.footprint[index] - 1;
                } else {
                    fillTop = this.groundY - Math.max(0, d - 1);
                }
                legacyFillBelow(world, pos, x, z, fillTop, bottom, d > 0);
            }
        }
    }

    private static void legacyClearAbove(StructureWorldAccess world, BlockPos.Mutable pos, int x, int z, int allowedTop, int top) {
        BlockState surface = null;
        for (int y = top; y > allowedTop; y--) {
            BlockState state = world.getBlockState(pos.set(x, y, z));
            if (state.isAir()) {
                continue;
            }
            if (surface == null && isGround(state) && !state.hasBlockEntity()) {
                surface = state;
            }
            world.setBlockState(pos, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS);
        }
        if (surface != null && isGround(world.getBlockState(pos.set(x, allowedTop, z)))) {
            world.setBlockState(pos, surface, Block.NOTIFY_LISTENERS);
        }
    }

    private static void legacyFillBelow(StructureWorldAccess world, BlockPos.Mutable pos, int x, int z, int fillTop, int bottom, boolean exposed) {
        int ground = Integer.MIN_VALUE;
        for (int y = fillTop; y >= bottom; y--) {
            if (isGround(world.getBlockState(pos.set(x, y, z)))) {
                ground = y;
                break;
            }
        }
        if (ground == Integer.MIN_VALUE || ground >= fillTop) {
            return;
        }
        BlockState surface = world.getBlockState(pos.set(x, ground, z));
        BlockState below = world.getBlockState(pos.set(x, ground - 1, z));
        BlockState filler = isGround(below) && !below.hasBlockEntity() ? below : surface;
        if (surface.hasBlockEntity()) {
            surface = Blocks.DIRT.getDefaultState();
            filler = surface;
        }
        for (int y = ground; y < fillTop; y++) {
            world.setBlockState(pos.set(x, y, z), filler, Block.NOTIFY_LISTENERS);
        }
        world.setBlockState(pos.set(x, fillTop, z), exposed ? surface : filler, Block.NOTIFY_LISTENERS);
    }
}
