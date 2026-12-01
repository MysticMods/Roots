package mysticmods.roots.block;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;
import java.util.Map;

public class AntlersBlock extends Block implements SimpleWaterloggedBlock {
  public static final MapCodec<AntlersBlock> CODEC = simpleCodec(AntlersBlock::new);
  public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
  public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
  protected static final float AABB_THICKNESS = 2.0F;
  protected static final float AABB_BOTTOM = 4.5F;
  protected static final float AABB_TOP = 12.5F;
  private static final Map<Direction, VoxelShape> AABBS = Maps.newEnumMap(
      ImmutableMap.of(
          Direction.NORTH,
          Block.box(0.0, 4.5, 14.0, 16.0, 12.5, 16.0),
          Direction.SOUTH,
          Block.box(0.0, 4.5, 0.0, 16.0, 12.5, 2.0),
          Direction.EAST,
          Block.box(0.0, 4.5, 0.0, 2.0, 12.5, 16.0),
          Direction.WEST,
          Block.box(14.0, 4.5, 0.0, 16.0, 12.5, 16.0)
      )
  );

  @Override
  public MapCodec<AntlersBlock> codec() {
    return CODEC;
  }

  public AntlersBlock(BlockBehaviour.Properties properties) {
    super(properties);
    this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH)
        .setValue(BlockStateProperties.WATERLOGGED, false));
  }

  @Override
  protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
    return AABBS.get(state.getValue(FACING));
  }

  @Override
  protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
    return level.getBlockState(pos.relative(state.getValue(FACING).getOpposite())).isSolid();
  }

  @Nullable
  @Override
  public BlockState getStateForPlacement(BlockPlaceContext context) {
    BlockState blockstate = this.defaultBlockState();
    FluidState fluidstate = context.getLevel().getFluidState(context.getClickedPos());
    LevelReader levelreader = context.getLevel();
    BlockPos blockpos = context.getClickedPos();
    Direction[] adirection = context.getNearestLookingDirections();

    for (Direction direction : adirection) {
      if (direction.getAxis().isHorizontal()) {
        Direction direction1 = direction.getOpposite();
        blockstate = blockstate.setValue(FACING, direction1);
        if (blockstate.canSurvive(levelreader, blockpos)) {
          return blockstate.setValue(WATERLOGGED, Boolean.valueOf(fluidstate.getType() == Fluids.WATER));
        }
      }
    }

    return null;
  }

  @Override
  protected BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor level, BlockPos currentPos, BlockPos facingPos) {
    return facing.getOpposite() == state.getValue(FACING) && !state.canSurvive(level, currentPos)
        ? Blocks.AIR.defaultBlockState()
        : super.updateShape(state, facing, facingState, level, currentPos, facingPos);
  }

  @Override
  protected BlockState rotate(BlockState state, Rotation rotation) {
    return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
  }

  @Override
  protected BlockState mirror(BlockState state, Mirror mirror) {
    return state.rotate(mirror.getRotation(state.getValue(FACING)));
  }

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
    builder.add(FACING, WATERLOGGED);
  }
}