package lne.worldgen.structure;

import lne.LneMod;
import net.minecraft.block.JigsawBlock;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.structure.JigsawJunction;
import net.minecraft.structure.PoolStructurePiece;
import net.minecraft.structure.StructureLiquidSettings;
import net.minecraft.structure.StructureTemplate;
import net.minecraft.structure.StructureTemplateManager;
import net.minecraft.structure.pool.EmptyPoolElement;
import net.minecraft.structure.pool.StructurePool;
import net.minecraft.structure.pool.StructurePoolElement;
import net.minecraft.structure.pool.StructurePools;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Identifier;
import net.minecraft.util.collection.PriorityIterator;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.HeightLimitView;
import net.minecraft.world.Heightmap;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.minecraft.world.gen.noise.NoiseConfig;
import net.minecraft.world.gen.structure.Structure;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Builds the tomb out of its jigsaw pieces.
 * Strict mode first searches a main path with exactly rooms_before rooms from the entrance to the guaranteed room,
 * backing out of dead ends, and grows side branches off that path afterwards.
 * Without strict mode every piece remembers how many rooms lie between it and the entrance.
 * The guaranteed room waits until enough rooms were placed, and gets put in afterwards if it is still missing.
 */
public final class TombJigsawAssembler {

    public record Boss(StructurePool pool, int roomsBefore, Set<StructurePool> countedPools, int maxCount, boolean strict, int branchDepth,
                       int pathBudget) {
    }

    public record Result(List<PoolStructurePiece> pieces, BlockPos startJigsaw, int bosses, int deepestRooms,
                         boolean complete) {
    }

    private static final int OUTWARD_PENALTY_FROM = 40;
    private static final int OUTWARD_PENALTY = 32;

    private static final class Node {
        final PoolStructurePiece piece;
        final Node parent;
        final int index;
        final int rooms;
        final boolean fromFallback;
        final boolean boss;
        final StructureTemplate.StructureBlockInfo parentJigsaw;
        final BlockPos connector;
        final List<Node> children = new ArrayList<>();
        final Set<BlockPos> usedJigsaws = new HashSet<>();
        JigsawJunction parentJunction;
        boolean removed;

        Node(PoolStructurePiece piece, Node parent, int index, int rooms, boolean fromFallback, boolean boss,
             StructureTemplate.StructureBlockInfo parentJigsaw, BlockPos connector) {
            this.piece = piece;
            this.parent = parent;
            this.index = index;
            this.rooms = rooms;
            this.fromFallback = fromFallback;
            this.boss = boss;
            this.parentJigsaw = parentJigsaw;
            this.connector = connector;
        }
    }

    private record State(Node node, int depth) {
    }

    private record Candidate(StructurePoolElement element, StructurePool source, boolean fromFallback, boolean boss) {
    }

    // A child piece worked out against its parent's jigsaw, not attached yet.
    private record Placement(StructureTemplate.StructureBlockInfo jigsaw, StructurePoolElement element, StructurePool source, boolean boss,
                             BlockPos origin, BlockBox box, BlockRotation rotation, int verticalOffset, int placedMinY, int childJigsawY,
                             int surface, BlockPos connector, List<StructureTemplate.StructureBlockInfo> childJigsaws) {
    }

    // One step of the main path search, with the doors it still has to try.
    private final class Frame {
        final Placement placement;
        final BlockBox box;
        final boolean rigid;
        final int rooms;
        final List<StructureTemplate.StructureBlockInfo> doors;
        int door;
        List<Placement> options;
        int option;
        boolean bossTried;

        Frame(Placement placement, StructurePoolElement element, BlockPos origin, BlockRotation rotation, BlockBox box, int rooms, BlockPos connector) {
            this.placement = placement;
            this.box = box;
            this.rigid = element.getProjection() == StructurePool.Projection.RIGID;
            this.rooms = rooms;
            this.doors = sortedDoors(element.getStructureBlockInfos(TombJigsawAssembler.this.manager, origin, rotation,
                    TombJigsawAssembler.this.random), connector);
        }
    }

    private final Registry<StructurePool> pools;
    private final StructureTemplateManager manager;
    private final ChunkGenerator chunkGenerator;
    private final HeightLimitView world;
    private final NoiseConfig noiseConfig;
    private final Random random;
    private final int maxDepth;
    private final Optional<Boss> boss;
    private final StructureLiquidSettings liquidSettings;
    private final int maxPieces;

    private final List<Node> nodes = new ArrayList<>();
    private final Map<BlockPos, Direction> doors = new HashMap<>();
    private final Map<BlockPos, Direction> pathDoors = new HashMap<>();
    private final PriorityIterator<State> queue = new PriorityIterator<>();
    private Box limits;
    private int bosses;
    private int centerX;
    private int centerZ;
    private int pathPlacements;

    private TombJigsawAssembler(Structure.Context context, int maxDepth, Optional<Boss> boss, StructureLiquidSettings liquidSettings, int maxPieces) {
        this.pools = context.dynamicRegistryManager().get(RegistryKeys.TEMPLATE_POOL);
        this.manager = context.structureTemplateManager();
        this.chunkGenerator = context.chunkGenerator();
        this.world = context.world();
        this.noiseConfig = context.noiseConfig();
        this.random = context.random();
        this.maxDepth = maxDepth;
        this.boss = boss;
        this.liquidSettings = liquidSettings;
        this.maxPieces = maxPieces;
    }

    public static Optional<Result> assemble(Structure.Context context, RegistryEntry<StructurePool> startPool, Identifier startJigsawName,
                                            int maxDepth, BlockPos anchor, BlockRotation rotation, int maxDistance, Optional<Boss> boss,
                                            StructureLiquidSettings liquidSettings, int maxPieces) {
        return new TombJigsawAssembler(context, maxDepth, boss, liquidSettings, maxPieces).run(startPool, startJigsawName, anchor, rotation,
                maxDistance);
    }

    static List<StructurePoolElement> distinct(List<StructurePoolElement> elements) {
        Set<StructurePoolElement> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        List<StructurePoolElement> result = new ArrayList<>(elements.size());
        for (StructurePoolElement element : elements) {
            if (seen.add(element)) {
                result.add(element);
            }
        }
        return result;
    }

    private Optional<Result> run(RegistryEntry<StructurePool> startPool, Identifier startJigsawName, BlockPos anchor, BlockRotation rotation,
                                 int maxDistance) {
        StructurePoolElement element = startPool.value().getRandomElement(this.random);
        if (element == EmptyPoolElement.INSTANCE) {
            return Optional.empty();
        }
        Optional<BlockPos> named = Optional.empty();
        String name = startJigsawName.toString();
        for (StructureTemplate.StructureBlockInfo info : element.getStructureBlockInfos(this.manager, anchor, rotation, this.random)) {
            if (info.nbt() != null && name.equals(info.nbt().getString("name"))) {
                named = Optional.of(info.pos());
                break;
            }
        }
        if (named.isEmpty()) {
            LneMod.LOGGER.error("No starting jigsaw {} found in start pool {}", startJigsawName,
                    startPool.getKey().map(key -> key.getValue().toString()).orElse("<unregistered>"));
            return Optional.empty();
        }
        BlockPos offset = named.get().subtract(anchor);
        BlockPos origin = anchor.subtract(offset);
        PoolStructurePiece start = new PoolStructurePiece(this.manager, element, origin, element.getGroundLevelDelta(), rotation,
                element.getBoundingBox(this.manager, origin, rotation), this.liquidSettings);
        BlockBox box = start.getBoundingBox();
        this.centerX = (box.getMaxX() + box.getMinX()) / 2;
        this.centerZ = (box.getMaxZ() + box.getMinZ()) / 2;
        int groundY = origin.getY();
        int lift = groundY - (box.getMinY() + start.getGroundLevelDelta());
        start.translate(0, lift, 0);
        int centerY = groundY + offset.getY();
        BlockPos startJigsaw = anchor.up(lift);

        StructurePool startSource = startPool.value();
        Node root = new Node(start, null, 0, isCounted(startSource) ? 1 : 0, false, false, null, null);
        this.nodes.add(root);
        registerDoors(this.doors, start.getPoolElement().getStructureBlockInfos(this.manager, start.getPos(), start.getRotation(), this.random),
                BlockPos.ORIGIN);
        this.limits = new Box(this.centerX - maxDistance, Math.max(centerY - maxDistance, this.world.getBottomY()), this.centerZ - maxDistance,
                this.centerX + maxDistance + 1, Math.min(centerY + maxDistance + 1, this.world.getTopY()), this.centerZ + maxDistance + 1);

        if (this.boss.isPresent() && this.boss.get().strict()) {
            return runStrict(root, startJigsaw);
        }

        if (this.maxDepth > 0) {
            placeChildren(root, 0, this.maxDepth);
            while (this.queue.hasNext()) {
                State state = this.queue.next();
                placeChildren(state.node(), state.depth(), this.maxDepth);
            }
        }

        int deepest = 0;
        for (Node node : this.nodes) {
            deepest = Math.max(deepest, node.rooms);
        }
        if (this.boss.isPresent() && this.bosses == 0 && !repairAtLeaf() && !repairAtEntrance(root)) {
            return Optional.of(new Result(List.of(), startJigsaw, 0, deepest, false));
        }
        return Optional.of(collect(startJigsaw, deepest));
    }

    private Result collect(BlockPos startJigsaw, int deepest) {
        List<PoolStructurePiece> pieces = new ArrayList<>();
        for (Node node : this.nodes) {
            if (node.removed) {
                continue;
            }
            pieces.add(node.piece);
        }
        return new Result(pieces, startJigsaw, this.bosses, deepest, true);
    }

    private Optional<Result> runStrict(Node root, BlockPos startJigsaw) {
        List<Node> path = buildMainPath(root);
        if (path == null) {
            return Optional.of(new Result(List.of(), startJigsaw, 0, 0, false));
        }
        int branchDepth = this.boss.get().branchDepth();
        for (Node node : path) {
            this.queue.enqueue(new State(node, 0), 0);
        }
        while (this.queue.hasNext()) {
            State state = this.queue.next();
            placeChildren(state.node(), state.depth(), branchDepth);
        }
        return Optional.of(collect(startJigsaw, this.boss.get().roomsBefore()));
    }

    /**
     * Depth-first search for the main path, on plain boxes so dead ends are cheap to undo.
     * Doors closer to the middle go first and doors leading outwards far from it go last, so the path curls up around the entrance.
     * Once exactly rooms_before rooms are on the path, every open door of the current piece tries the guaranteed room.
     */
    private List<Node> buildMainPath(Node root) {
        Boss boss = this.boss.get();
        PoolStructurePiece start = root.piece;
        List<Frame> stack = new ArrayList<>();
        stack.add(new Frame(null, start.getPoolElement(), start.getPos(), start.getRotation(), start.getBoundingBox(), root.rooms, null));
        this.pathDoors.putAll(this.doors);
        while (!stack.isEmpty()) {
            Frame top = stack.get(stack.size() - 1);
            if (!top.bossTried) {
                top.bossTried = true;
                if (top.rooms == boss.roomsBefore()) {
                    Placement bossPlacement = tryBoss(top, stack);
                    if (bossPlacement != null) {
                        return attachPath(root, stack, bossPlacement);
                    }
                }
            }
            Placement next = nextOption(top, stack);
            if (next == null) {
                Frame removed = stack.remove(stack.size() - 1);
                if (removed.placement != null) {
                    unregisterDoors(this.pathDoors, removed.placement);
                }
                continue;
            }
            if (this.pathPlacements >= boss.pathBudget()) {
                return null;
            }
            this.pathPlacements++;
            int rooms = top.rooms + (isCounted(next.source()) ? 1 : 0);
            stack.add(new Frame(next, next.element(), next.origin(), next.rotation(), next.box(), rooms, next.connector()));
            registerDoors(this.pathDoors, next.childJigsaws(), next.origin());
        }
        return null;
    }

    private List<Node> attachPath(Node root, List<Frame> stack, Placement bossPlacement) {
        List<Node> path = new ArrayList<>(stack.size() + 1);
        path.add(root);
        Node parent = root;
        for (int i = 1; i < stack.size(); i++) {
            parent = attach(parent, stack.get(i).placement, false);
            path.add(parent);
        }
        path.add(attach(parent, bossPlacement, false));
        return path;
    }

    private List<StructureTemplate.StructureBlockInfo> sortedDoors(List<StructureTemplate.StructureBlockInfo> jigsaws, BlockPos connector) {
        List<StructureTemplate.StructureBlockInfo> doors = new ArrayList<>();
        for (StructureTemplate.StructureBlockInfo jigsaw : jigsaws) {
            if (JigsawBlock.getFacing(jigsaw.state()).getAxis().isHorizontal() && !jigsaw.pos().equals(connector)) {
                doors.add(jigsaw);
            }
        }
        int[] scores = new int[doors.size()];
        int[] ties = new int[doors.size()];
        Integer[] order = new Integer[doors.size()];
        for (int i = 0; i < doors.size(); i++) {
            StructureTemplate.StructureBlockInfo door = doors.get(i);
            BlockPos target = door.pos().offset(JigsawBlock.getFacing(door.state()));
            int distance = distanceFromCenter(target);
            boolean outward = distance > distanceFromCenter(door.pos());
            scores[i] = distance + (outward && distance > OUTWARD_PENALTY_FROM ? OUTWARD_PENALTY : 0);
            ties[i] = this.random.nextInt(1 << 16);
            order[i] = i;
        }
        Arrays.sort(order, Comparator.<Integer>comparingInt(i -> scores[i]).thenComparingInt(i -> ties[i]));
        List<StructureTemplate.StructureBlockInfo> sorted = new ArrayList<>(doors.size());
        for (Integer i : order) {
            sorted.add(doors.get(i));
        }
        return sorted;
    }

    private int distanceFromCenter(BlockPos pos) {
        return Math.max(Math.abs(pos.getX() - this.centerX), Math.abs(pos.getZ() - this.centerZ));
    }

    private Placement nextOption(Frame frame, List<Frame> stack) {
        while (true) {
            if (frame.options == null) {
                if (frame.door >= frame.doors.size()) {
                    return null;
                }
                frame.options = pathOptions(frame, frame.doors.get(frame.door));
                frame.option = 0;
            }
            while (frame.option < frame.options.size()) {
                Placement placement = frame.options.get(frame.option++);
                if (fitsPath(placement.box(), stack) && !opensLoop(placement, this.pathDoors)) {
                    return placement;
                }
            }
            frame.options = null;
            frame.door++;
        }
    }

    // Pieces that can continue the path from this door. Pieces with the same box and the same doors would lead to the same search, so only one of them is kept.
    private List<Placement> pathOptions(Frame frame, StructureTemplate.StructureBlockInfo door) {
        StructurePool pool = this.pools.get(readPoolKey(door));
        Boss boss = this.boss.get();
        if (pool == null || pool == boss.pool() || frame.rooms + (isCounted(pool) ? 1 : 0) > boss.roomsBefore()) {
            return List.of();
        }
        List<Placement> options = new ArrayList<>();
        Set<List<Long>> shapes = new HashSet<>();
        for (StructurePoolElement element : distinct(pool.getElementIndicesInRandomOrder(this.random))) {
            if (element == EmptyPoolElement.INSTANCE) {
                break;
            }
            for (BlockRotation rotation : BlockRotation.randomRotationOrder(this.random)) {
                List<StructureTemplate.StructureBlockInfo> childJigsaws = element.getStructureBlockInfos(this.manager, BlockPos.ORIGIN, rotation,
                        this.random);
                for (StructureTemplate.StructureBlockInfo childJigsaw : childJigsaws) {
                    if (!JigsawBlock.attachmentMatches(door, childJigsaw)) {
                        continue;
                    }
                    Placement placement = place(frame.box, frame.rigid, door, element, rotation, childJigsaw, childJigsaws, pool, false);
                    if (shapes.add(shape(placement, childJigsaws))) {
                        options.add(placement);
                    }
                }
            }
        }
        return options;
    }

    private static List<Long> shape(Placement placement, List<StructureTemplate.StructureBlockInfo> childJigsaws) {
        BlockBox box = placement.box();
        List<Long> shape = new ArrayList<>(childJigsaws.size() + 2);
        for (StructureTemplate.StructureBlockInfo jigsaw : childJigsaws) {
            shape.add(placement.origin().add(jigsaw.pos()).asLong() * 31 + JigsawBlock.getFacing(jigsaw.state()).ordinal() * 7L
                    + (jigsaw.nbt() != null ? jigsaw.nbt().getString("pool").hashCode() : 0));
        }
        Collections.sort(shape);
        shape.add(BlockPos.asLong(box.getMinX(), box.getMinY(), box.getMinZ()));
        shape.add(BlockPos.asLong(box.getMaxX(), box.getMaxY(), box.getMaxZ()));
        return shape;
    }

    private Placement tryBoss(Frame frame, List<Frame> stack) {
        Boss boss = this.boss.get();
        List<StructurePoolElement> elements = distinct(boss.pool().getElementIndicesInRandomOrder(this.random));
        for (StructureTemplate.StructureBlockInfo door : frame.doors) {
            boolean bossJigsaw = this.pools.get(readPoolKey(door)) == boss.pool();
            for (StructurePoolElement element : elements) {
                if (element == EmptyPoolElement.INSTANCE) {
                    break;
                }
                for (BlockRotation rotation : BlockRotation.randomRotationOrder(this.random)) {
                    List<StructureTemplate.StructureBlockInfo> childJigsaws = element.getStructureBlockInfos(this.manager, BlockPos.ORIGIN, rotation,
                            this.random);
                    for (StructureTemplate.StructureBlockInfo childJigsaw : childJigsaws) {
                        if (!(bossJigsaw ? JigsawBlock.attachmentMatches(door, childJigsaw) : facesBack(door, childJigsaw))) {
                            continue;
                        }
                        Placement placement = place(frame.box, frame.rigid, door, element, rotation, childJigsaw, childJigsaws, boss.pool(), true);
                        if (fitsPath(placement.box(), stack) && !opensLoop(placement, this.pathDoors)) {
                            return placement;
                        }
                    }
                }
            }
        }
        return null;
    }

    private static void registerDoors(Map<BlockPos, Direction> into, List<StructureTemplate.StructureBlockInfo> jigsaws, BlockPos origin) {
        for (StructureTemplate.StructureBlockInfo jigsaw : jigsaws) {
            into.put(origin.add(jigsaw.pos()), JigsawBlock.getFacing(jigsaw.state()));
        }
    }

    private static void unregisterDoors(Map<BlockPos, Direction> from, Placement placement) {
        for (StructureTemplate.StructureBlockInfo jigsaw : placement.childJigsaws()) {
            from.remove(placement.origin().add(jigsaw.pos()));
        }
    }

    // Two doorways facing each other stay open even without a connection, a shortcut past the rooms in front of the boss.
    private static boolean opensLoop(Placement placement, Map<BlockPos, Direction> doors) {
        for (StructureTemplate.StructureBlockInfo jigsaw : placement.childJigsaws()) {
            BlockPos pos = placement.origin().add(jigsaw.pos());
            if (pos.equals(placement.connector())) {
                continue;
            }
            Direction facing = JigsawBlock.getFacing(jigsaw.state());
            if (doors.get(pos.offset(facing)) == facing.getOpposite()) {
                return true;
            }
        }
        return false;
    }

    private boolean fitsPath(BlockBox box, List<Frame> stack) {
        if (!withinLimits(box)) {
            return false;
        }
        for (Frame frame : stack) {
            if (frame.box.intersects(box)) {
                return false;
            }
        }
        return true;
    }

    private boolean withinLimits(BlockBox box) {
        return box.getMinX() >= this.limits.minX && box.getMaxX() + 1 <= this.limits.maxX
                && box.getMinY() >= this.limits.minY && box.getMaxY() + 1 <= this.limits.maxY
                && box.getMinZ() >= this.limits.minZ && box.getMaxZ() + 1 <= this.limits.maxZ;
    }

    private boolean isCounted(StructurePool pool) {
        return this.boss.map(boss -> boss.countedPools().contains(pool)).orElse(false);
    }

    private boolean bossMissing() {
        return this.boss.isPresent() && this.bosses == 0;
    }

    private boolean bossAllowedAfter(Node node) {
        return this.boss.isPresent() && this.bosses < this.boss.get().maxCount() && node.rooms >= this.boss.get().roomsBefore();
    }

    private void placeChildren(Node node, int depth, int maxDepth) {
        PoolStructurePiece piece = node.piece;
        StructurePoolElement element = piece.getPoolElement();
        BlockBox box = piece.getBoundingBox();
        boolean rigid = element.getProjection() == StructurePool.Projection.RIGID;

        jigsaws:
        for (StructureTemplate.StructureBlockInfo jigsaw : element.getStructureBlockInfos(this.manager, piece.getPos(), piece.getRotation(), this.random)) {
            if (this.nodes.size() >= this.maxPieces) {
                return;
            }
            BlockPos jigsawPos = jigsaw.pos();
            if (node.usedJigsaws.contains(jigsawPos) || jigsawPos.equals(node.connector)) {
                continue;
            }
            Direction facing = JigsawBlock.getFacing(jigsaw.state());
            BlockPos target = jigsawPos.offset(facing);
            RegistryKey<StructurePool> key = readPoolKey(jigsaw);
            Optional<RegistryEntry.Reference<StructurePool>> poolEntry = this.pools.getEntry(key);
            if (poolEntry.isEmpty()) {
                LneMod.LOGGER.warn("Empty or non-existent pool: {}", key.getValue());
                continue;
            }
            StructurePool pool = poolEntry.get().value();
            if (pool.getElementCount() == 0 && !poolEntry.get().matchesKey(StructurePools.EMPTY)) {
                LneMod.LOGGER.warn("Empty or non-existent pool: {}", key.getValue());
                continue;
            }
            RegistryEntry<StructurePool> fallbackEntry = pool.getFallback();
            StructurePool fallback = fallbackEntry.value();
            if (fallback.getElementCount() == 0 && !fallbackEntry.matchesKey(StructurePools.EMPTY)) {
                LneMod.LOGGER.warn("Empty or non-existent fallback pool: {}",
                        fallbackEntry.getKey().map(k -> k.getValue().toString()).orElse("<unregistered>"));
                continue;
            }
            boolean inside = box.contains(target);

            boolean bossJigsaw = this.boss.isPresent() && pool == this.boss.get().pool();
            List<Candidate> candidates = new ArrayList<>();
            // Once enough rooms lie behind this piece, every open doorway tries the boss room first.
            if (!bossJigsaw && bossMissing() && bossAllowedAfter(node) && facing.getAxis().isHorizontal()) {
                for (StructurePoolElement candidate : distinct(this.boss.get().pool().getElementIndicesInRandomOrder(this.random))) {
                    candidates.add(new Candidate(candidate, this.boss.get().pool(), false, true));
                }
            }
            if (bossJigsaw) {
                // Doorways that lead straight to the boss room stay shut until enough rooms were placed.
                if (bossAllowedAfter(node)) {
                    for (StructurePoolElement candidate : distinct(pool.getElementIndicesInRandomOrder(this.random))) {
                        candidates.add(new Candidate(candidate, pool, false, true));
                    }
                }
            } else if (depth != maxDepth) {
                for (StructurePoolElement candidate : distinct(pool.getElementIndicesInRandomOrder(this.random))) {
                    candidates.add(new Candidate(candidate, pool, false, false));
                }
            }
            for (StructurePoolElement candidate : distinct(fallback.getElementIndicesInRandomOrder(this.random))) {
                candidates.add(new Candidate(candidate, fallback, true, false));
            }
            int priority = jigsaw.nbt() != null ? jigsaw.nbt().getInt("placement_priority") : 0;

            for (Candidate candidate : candidates) {
                if (candidate.element() == EmptyPoolElement.INSTANCE) {
                    break;
                }
                if (candidate.boss() && this.bosses >= this.boss.get().maxCount()) {
                    continue;
                }
                boolean relaxed = candidate.boss() && !bossJigsaw;
                for (BlockRotation childRotation : BlockRotation.randomRotationOrder(this.random)) {
                    StructurePoolElement childElement = candidate.element();
                    List<StructureTemplate.StructureBlockInfo> childJigsaws = childElement.getStructureBlockInfos(this.manager, BlockPos.ORIGIN,
                            childRotation, this.random);
                    for (StructureTemplate.StructureBlockInfo childJigsaw : childJigsaws) {
                        if (!(relaxed ? facesBack(jigsaw, childJigsaw) : JigsawBlock.attachmentMatches(jigsaw, childJigsaw))) {
                            continue;
                        }
                        Placement placement = place(box, rigid, jigsaw, childElement, childRotation, childJigsaw, childJigsaws, candidate.source(),
                                candidate.boss());
                        if (!(inside ? fitsInside(node, placement.box()) : fits(placement.box(), Set.of())) || opensLoop(placement, this.doors)) {
                            continue;
                        }
                        Node child = attach(node, placement, candidate.fromFallback());
                        if (depth + 1 <= maxDepth) {
                            this.queue.enqueue(new State(child, depth + 1), priority);
                        }
                        continue jigsaws;
                    }
                }
            }
        }
    }

    private Placement place(BlockBox parentBox, boolean parentRigid, StructureTemplate.StructureBlockInfo jigsaw, StructurePoolElement element,
                            BlockRotation rotation, StructureTemplate.StructureBlockInfo childJigsaw, List<StructureTemplate.StructureBlockInfo> childJigsaws,
                            StructurePool source, boolean boss) {
        Direction facing = JigsawBlock.getFacing(jigsaw.state());
        BlockPos jigsawPos = jigsaw.pos();
        BlockPos target = jigsawPos.offset(facing);
        int minY = parentBox.getMinY();
        int jigsawY = jigsawPos.getY() - minY;
        BlockPos childJigsawPos = childJigsaw.pos();
        BlockPos childOrigin = target.subtract(childJigsawPos);
        BlockBox childBox = element.getBoundingBox(this.manager, childOrigin, rotation);
        boolean childRigid = element.getProjection() == StructurePool.Projection.RIGID;
        int childJigsawY = childJigsawPos.getY();
        int verticalOffset = jigsawY - childJigsawY + facing.getOffsetY();
        int surface = -1;
        int placedMinY;
        if (parentRigid && childRigid) {
            placedMinY = minY + verticalOffset;
        } else {
            surface = surface(jigsawPos);
            placedMinY = surface - childJigsawY;
        }
        int shift = placedMinY - childBox.getMinY();
        BlockPos placedOrigin = childOrigin.add(0, shift, 0);
        return new Placement(jigsaw, element, source, boss, placedOrigin, childBox.offset(0, shift, 0), rotation, verticalOffset, placedMinY,
                childJigsawY, surface, placedOrigin.add(childJigsawPos), childJigsaws);
    }

    private Node attach(Node parent, Placement placement, boolean fromFallback) {
        PoolStructurePiece parentPiece = parent.piece;
        StructurePoolElement parentElement = parentPiece.getPoolElement();
        StructurePoolElement element = placement.element();
        boolean rigid = parentElement.getProjection() == StructurePool.Projection.RIGID;
        boolean childRigid = element.getProjection() == StructurePool.Projection.RIGID;
        int verticalOffset = placement.verticalOffset();
        int parentDelta = parentPiece.getGroundLevelDelta();
        int childDelta = childRigid ? parentDelta - verticalOffset : element.getGroundLevelDelta();
        PoolStructurePiece piece = new PoolStructurePiece(this.manager, element, placement.origin(), childDelta, placement.rotation(), placement.box(),
                this.liquidSettings);
        StructureTemplate.StructureBlockInfo jigsaw = placement.jigsaw();
        BlockPos jigsawPos = jigsaw.pos();
        int jigsawY = jigsawPos.getY() - parentPiece.getBoundingBox().getMinY();
        int junctionY;
        if (rigid) {
            junctionY = parentPiece.getBoundingBox().getMinY() + jigsawY;
        } else if (childRigid) {
            junctionY = placement.placedMinY() + placement.childJigsawY();
        } else {
            junctionY = (placement.surface() == -1 ? surface(jigsawPos) : placement.surface()) + verticalOffset / 2;
        }
        BlockPos target = jigsawPos.offset(JigsawBlock.getFacing(jigsaw.state()));
        JigsawJunction parentJunction = new JigsawJunction(target.getX(), junctionY - jigsawY + parentDelta, target.getZ(), verticalOffset,
                element.getProjection());
        parentPiece.addJunction(parentJunction);
        piece.addJunction(new JigsawJunction(jigsawPos.getX(), junctionY - placement.childJigsawY() + childDelta, jigsawPos.getZ(), -verticalOffset,
                parentElement.getProjection()));

        boolean counted = !fromFallback && !placement.boss() && isCounted(placement.source());
        Node child = new Node(piece, parent, this.nodes.size(), parent.rooms + (counted ? 1 : 0), fromFallback, placement.boss(), jigsaw,
                placement.connector());
        child.parentJunction = parentJunction;
        parent.children.add(child);
        parent.usedJigsaws.add(jigsawPos);
        this.nodes.add(child);
        registerDoors(this.doors, placement.childJigsaws(), placement.origin());
        if (placement.boss()) {
            this.bosses++;
        }
        return child;
    }

    private int surface(BlockPos pos) {
        return this.chunkGenerator.getHeightOnGround(pos.getX(), pos.getZ(), Heightmap.Type.WORLD_SURFACE_WG, this.world, this.noiseConfig);
    }

    // The boss room's entrance is matched by direction only, so it can take the place of any room or door cap.
    private static boolean facesBack(StructureTemplate.StructureBlockInfo jigsaw, StructureTemplate.StructureBlockInfo child) {
        return JigsawBlock.getFacing(jigsaw.state()) == JigsawBlock.getFacing(child.state()).getOpposite()
                && JigsawBlock.getFacing(jigsaw.state()).getAxis().isHorizontal();
    }

    private static RegistryKey<StructurePool> readPoolKey(StructureTemplate.StructureBlockInfo info) {
        String pool = info.nbt() != null ? info.nbt().getString("pool") : "";
        Identifier id = Identifier.tryParse(pool);
        return id == null ? StructurePools.EMPTY : RegistryKey.of(RegistryKeys.TEMPLATE_POOL, id);
    }

    /**
     * Swaps a dead end for the boss room.
     * Door caps and rooms that only lead to door caps qualify, the one whose room count is closest to the target wins.
     */
    private boolean repairAtLeaf() {
        Boss boss = this.boss.get();
        List<Node> leaves = new ArrayList<>();
        for (Node node : this.nodes) {
            if (node.parent == null || node.removed || node.boss) {
                continue;
            }
            boolean deadEnd = node.children.stream().allMatch(child -> child.fromFallback && child.children.isEmpty());
            boolean countedRoom = node.rooms > node.parent.rooms;
            if ((node.fromFallback && node.children.isEmpty()) || (countedRoom && deadEnd)) {
                leaves.add(node);
            }
        }
        leaves.sort(Comparator.<Node>comparingInt(node -> Math.abs(boss.roomsBefore() - node.parent.rooms)).thenComparingInt(node -> node.index));
        for (Node leaf : leaves) {
            Set<PoolStructurePiece> ignored = Collections.newSetFromMap(new IdentityHashMap<>());
            collect(leaf, ignored);
            if (placeBossAt(leaf.parent, leaf.parentJigsaw, ignored)) {
                markRemoved(leaf);
                leaf.parent.piece.getJunctions().remove(leaf.parentJunction);
                return true;
            }
        }
        return false;
    }

    private boolean repairAtEntrance(Node root) {
        PoolStructurePiece piece = root.piece;
        for (StructureTemplate.StructureBlockInfo jigsaw : piece.getPoolElement().getStructureBlockInfos(this.manager, piece.getPos(),
                piece.getRotation(), this.random)) {
            if (root.usedJigsaws.contains(jigsaw.pos()) || !JigsawBlock.getFacing(jigsaw.state()).getAxis().isHorizontal()) {
                continue;
            }
            if (placeBossAt(root, jigsaw, Set.of())) {
                return true;
            }
        }
        return false;
    }

    private boolean placeBossAt(Node parent, StructureTemplate.StructureBlockInfo jigsaw, Set<PoolStructurePiece> ignored) {
        Boss boss = this.boss.get();
        BlockBox parentBox = parent.piece.getBoundingBox();
        for (StructurePoolElement element : distinct(boss.pool().getElementIndicesInRandomOrder(this.random))) {
            if (element == EmptyPoolElement.INSTANCE) {
                break;
            }
            for (BlockRotation rotation : BlockRotation.randomRotationOrder(this.random)) {
                List<StructureTemplate.StructureBlockInfo> childJigsaws = element.getStructureBlockInfos(this.manager, BlockPos.ORIGIN, rotation,
                        this.random);
                for (StructureTemplate.StructureBlockInfo childJigsaw : childJigsaws) {
                    if (!JigsawBlock.attachmentMatches(jigsaw, childJigsaw) && !facesBack(jigsaw, childJigsaw)) {
                        continue;
                    }
                    Placement placement = place(parentBox, true, jigsaw, element, rotation, childJigsaw, childJigsaws, boss.pool(), true);
                    if (!fits(placement.box(), ignored)) {
                        continue;
                    }
                    attach(parent, placement, false);
                    return true;
                }
            }
        }
        return false;
    }

    private boolean fits(BlockBox box, Set<PoolStructurePiece> ignored) {
        if (!withinLimits(box)) {
            return false;
        }
        for (Node node : this.nodes) {
            if (!node.removed && !ignored.contains(node.piece) && node.piece.getBoundingBox().intersects(box)) {
                return false;
            }
        }
        return true;
    }

    // Children whose jigsaw target lies inside the parent have to stay inside it.
    private boolean fitsInside(Node parent, BlockBox box) {
        BlockBox outer = parent.piece.getBoundingBox();
        if (box.getMinX() < outer.getMinX() || box.getMaxX() > outer.getMaxX() || box.getMinY() < outer.getMinY() || box.getMaxY() > outer.getMaxY()
                || box.getMinZ() < outer.getMinZ() || box.getMaxZ() > outer.getMaxZ()) {
            return false;
        }
        for (Node node : this.nodes) {
            if (node != parent && !node.removed && node.piece.getBoundingBox().intersects(box)) {
                return false;
            }
        }
        return true;
    }

    private static void collect(Node node, Set<PoolStructurePiece> into) {
        into.add(node.piece);
        for (Node child : node.children) {
            collect(child, into);
        }
    }

    private static void markRemoved(Node node) {
        node.removed = true;
        for (Node child : node.children) {
            markRemoved(child);
        }
    }
}
