package mysticmods.roots.blockentity.template;

import mysticmods.roots.api.blockentity.ClientTickBlockEntity;
import mysticmods.roots.api.blockentity.ServerTickBlockEntity;
import mysticmods.roots.api.recipe.cache.IRecipeValidator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;
import java.util.function.Consumer;

public abstract class BaseBlockEntity extends BlockEntity {
  private boolean syncRequested = false;
  private boolean validateRequested = false;

  public BaseBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
    super(type, pos, blockState);
  }

  public static <T extends BlockEntity> void clientTick(Level pLevel, BlockPos pPos, BlockState pState, T pBlockEntity) {
    if (pLevel.isClientSide() && pBlockEntity instanceof ClientTickBlockEntity clientBlockEntity) {
      clientBlockEntity.clientTick(pLevel, pPos, pState);
    }
  }

  public static <T extends BlockEntity> void serverTick(Level pLevel, BlockPos pPos, BlockState pState, T pBlockEntity) {
    if (!pLevel.isClientSide() && pBlockEntity instanceof ServerTickBlockEntity serverBlockEntity) {
      serverBlockEntity.serverTick((ServerLevel) pLevel, pPos, pState);
    }
    if (pBlockEntity instanceof BaseBlockEntity base) {
      base.maybeDoValidateThisTick();

      if (!pLevel.isClientSide()) {
        base.maybeDoThisTickUpdate();
      }
    }
  }

  protected void maybeDoThisTickUpdate() {
    if (syncRequested) {
      transmitUpdatePacket();
      syncRequested = false;
    }
  }

  protected void maybeDoValidateThisTick () {
    if (validateRequested) {
      revalidateRecipe();
      validateRequested = false;
    }
  }

  @Nullable
  protected IRecipeValidator<?, ?, ?> getRecipeValidator () {
    return null;
  }

  protected void tryOperation (Consumer<IRecipeValidator<?, ?, ?>> consumer) {
    var validator = getRecipeValidator();
    if (validator != null) {
      consumer.accept(validator);
    }
  }

  protected void revalidateRecipe() {
    tryOperation(validator -> {
      var level = getLevel();
      if (level == null) {
        return;
      }
      var result = validator.revalidateRecipe(level);
      recomputeState();

      if (result && !level.isClientSide()) {
        setChanged();
        requestUpdateThisTick();
      }
    });
  }

  protected boolean recomputeState() {
    return false;
  }

  @Override
  @SuppressWarnings("deprecation")
  public void setBlockState(BlockState blockState) {
    super.setBlockState(blockState);
    if (level != null && level.isClientSide()) {
      recomputeState();
    }
  }

  public void updateStateHolder() {
    if (level != null && !level.isClientSide() && recomputeState()) {
      requestUpdateThisTick();
    }
  }

  public void transmitUpdatePacket () {
    setChanged();
    ClientboundBlockEntityDataPacket packet = getUpdatePacket();
    if (packet == null) {
      return;
    }
    BlockPos pos = getBlockPos();
    ((ServerLevel) level).getServer().getPlayerList()
        .broadcast(null, pos.getX(), pos.getY(), pos.getZ(), 64, level.dimension(), packet);
  }

  public void requestValidateThisTick () {
    validateRequested = true;
  }

  public void requestUpdateThisTick() {
    syncRequested = true;
  }

  @Nullable
  @Override
  public ClientboundBlockEntityDataPacket getUpdatePacket() {
    return ClientboundBlockEntityDataPacket.create(this);
  }

  @Override
  public CompoundTag getUpdateTag(HolderLookup.Provider lookup) {
    CompoundTag pTag = new CompoundTag();
    saveAdditional(pTag, lookup);
    return pTag;
  }

  @Override
  protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
    super.saveAdditional(tag, registries);
    tryOperation(v -> v.saveAdditional(tag, registries));
  }

  @Override
  protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
    super.loadAdditional(tag, registries);
    tryOperation(v -> v.loadAdditional(tag, registries));
  }
}