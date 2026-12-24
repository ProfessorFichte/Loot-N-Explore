package lne.blocks.frozen_depths;

import lne.blocks.FrozenDepthsBlocks;
import lne.entity.ModEntities;
import lne.entity.frozen_depths.mob.frostmonarch.FrostMonarchEntity;
import net.minecraft.advancement.criterion.Criteria;
import net.minecraft.block.*;
import net.minecraft.block.pattern.BlockPattern;
import net.minecraft.block.pattern.BlockPatternBuilder;
import net.minecraft.block.pattern.CachedBlockPosition;
import net.minecraft.entity.LivingEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.predicate.block.BlockStatePredicate;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.TypeFilter;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.*;
import org.jetbrains.annotations.Nullable;



public class MonarchsCrownBlock extends Block{
    public static final VoxelShape SHAPE = VoxelShapes.union(
            VoxelShapes.cuboid(0.25, 0, 0.25, 0.75, 0.5, 0.75)
    );
    public static final DirectionProperty FACING = Properties.HORIZONTAL_FACING;
    public static final BooleanProperty WATERLOGGED = Properties.WATERLOGGED;

    @Nullable
    private static BlockPattern monarchBossPattern;
    public MonarchsCrownBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.stateManager.getDefaultState().with(FACING, Direction.NORTH).with(WATERLOGGED, false));
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return SHAPE;
    }
    @Nullable
    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        BlockPos blockPos = ctx.getBlockPos();
        World world = ctx.getWorld();
        FluidState fluidState = world.getFluidState(blockPos);
        return getDefaultState()
                .with(FACING, ctx.getHorizontalPlayerFacing().getOpposite())
                .with(WATERLOGGED, fluidState.getFluid() == Fluids.WATER);
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return Boolean.TRUE.equals(state.get(WATERLOGGED)) ? Fluids.WATER.getStill(false) : super.getFluidState(state);
    }

    @Override
    public BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState neighborState, WorldAccess world, BlockPos pos, BlockPos neighborPos) {
        if (direction == Direction.DOWN && !state.canPlaceAt(world, pos)) {
            return Blocks.AIR.getDefaultState();
        }
        return super.getStateForNeighborUpdate(state, direction, neighborState, world, pos, neighborPos);
    }

    @Override
    public boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos) {
        return world.getBlockState(pos.down()).isSolid();
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING, WATERLOGGED);
    }

    @Override
    public BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.MODEL;
    }


    @Override
    public BlockState rotate(BlockState state, BlockRotation rotation) {
        return state.with(FACING, rotation.rotate(state.get(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, BlockMirror mirror) {
        return state.rotate(mirror.getRotation(state.get(FACING)));
    }

    public void onPlaced(World world, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack itemStack) {
        super.onPlaced(world, pos, state, placer, itemStack);
        BlockState blockState = world.getBlockState(pos);
        if(blockState.isOf(FrozenDepthsBlocks.MONARCHS_CROWN.block())){
            if (!(world instanceof ServerWorld serverWorld) || hasLivingMonarch(serverWorld)) {
                return;
            }
            BlockPattern.Result result = getWitherBossPattern().searchAround(world, pos);
            if (result != null) {
                if (pos.getY() >= world.getBottomY() && world.getDifficulty() != Difficulty.PEACEFUL) {
                    FrostMonarchEntity frostMonarchEntity = (FrostMonarchEntity) ModEntities.FROST_MONARCH.create(world);
                    if (frostMonarchEntity != null) {
                        CarvedPumpkinBlock.breakPatternBlocks(world, result);
                        BlockPos blockPos = result.translate(0, 2, 0).getBlockPos();
                        float yaw = placer != null ? MathHelper.wrapDegrees(placer.getYaw() + 180.0F) : state.get(FACING).asRotation();
                        frostMonarchEntity.refreshPositionAndAngles((double)blockPos.getX() + 0.5, blockPos.getY() + 1.0 , (double)blockPos.getZ() + 0.5, yaw, 0.0F);
                        frostMonarchEntity.bodyYaw = yaw;
                        frostMonarchEntity.prevBodyYaw = yaw;
                        frostMonarchEntity.setHeadYaw(yaw);
                        frostMonarchEntity.summon(serverWorld);
                        for (ServerPlayerEntity serverPlayerEntity : world.getNonSpectatingEntities(ServerPlayerEntity.class, frostMonarchEntity.getBoundingBox().expand(50.0))) {
                            Criteria.SUMMONED_ENTITY.trigger(serverPlayerEntity, frostMonarchEntity);
                        }
                        world.spawnEntity(frostMonarchEntity);
                        CarvedPumpkinBlock.updatePatternBlocks(world, result);
                    }
                }
            }
        }

    }

    private static boolean hasLivingMonarch(ServerWorld world) {
        return !world.getEntitiesByType(TypeFilter.instanceOf(FrostMonarchEntity.class), LivingEntity::isAlive).isEmpty();
    }

    private static BlockPattern getWitherBossPattern() {
        if (monarchBossPattern == null) {
            monarchBossPattern = BlockPatternBuilder.start().aisle(new String[]{"^", "#"}).where('#', (pos) -> {
                return pos.getBlockState().isOf(FrozenDepthsBlocks.FROZEN_SOULS.block());
            }).where('^', CachedBlockPosition.matchesBlockState(BlockStatePredicate.forBlock(FrozenDepthsBlocks.MONARCHS_CROWN.block()))).build();
        }

        return monarchBossPattern;
    }


}
