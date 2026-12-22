package mysticmods.roots.block;

import mysticmods.roots.api.block.StateProperties;
import mysticmods.roots.api.blockentity.InventoryBlockEntity;
import mysticmods.roots.api.reference.Shapes;
import mysticmods.roots.blockentity.GroveCrafterBlockEntity;
import mysticmods.roots.blockentity.template.BaseBlockEntity;
import mysticmods.roots.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class GroveCrafterBlock extends UseDelegatedBlock implements EntityBlock {
  public static final BooleanProperty ACTIVE = StateProperties.ACTIVE;
  public static final BooleanProperty CRAFTING = StateProperties.CRAFTING;

  public GroveCrafterBlock(Properties builder) {
    super(builder);
    this.registerDefaultState(this.defaultBlockState().setValue(ACTIVE, false).setValue(CRAFTING, false));
  }

  @Override
  public VoxelShape getShape(BlockState p_220053_1_, BlockGetter p_220053_2_, BlockPos p_220053_3_, CollisionContext p_220053_4_) {
    return Shapes.GROVE_CRAFTER;
  }

  @Nullable
  @Override
  public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
    return new GroveCrafterBlockEntity(ModBlockEntities.GROVE_CRAFTER.get(), pPos, pState);
  }

  @Nullable
  @Override
  public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level pLevel, BlockState pState, BlockEntityType<T> pBlockEntityType) {
    if (pLevel.isClientSide()) {
      return BaseBlockEntity::clientTick;
    } else {
      return BaseBlockEntity::serverTick;
    }
  }

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
    super.createBlockStateDefinition(builder);
    builder.add(ACTIVE, CRAFTING);
  }

  @Override
  protected void onRemove(BlockState pState, Level level, BlockPos pos, BlockState pNewState, boolean movedByPiston) {
    if (pState.hasBlockEntity() && (!pState.is(pNewState.getBlock()) || !pNewState.hasBlockEntity()) && level.getBlockEntity(pos) instanceof GroveCrafterBlockEntity gcbe) {
      gcbe.outputStoredItems(null);
    }

    super.onRemove(pState, level, pos, pNewState, movedByPiston);
  }
}
