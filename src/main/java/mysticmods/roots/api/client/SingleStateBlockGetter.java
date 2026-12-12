package mysticmods.roots.api.client;

import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import org.apache.commons.lang3.NotImplementedException;
import org.jetbrains.annotations.Nullable;

public record SingleStateBlockGetter(BlockState state) implements BlockAndTintGetter {
  @Override
  public float getShade(Direction direction, boolean shade) {
    if (!shade) return 1.0F;
    return switch (direction) {
      case DOWN -> 0.5F;
      case UP -> 1.0F;
      case NORTH, SOUTH -> 0.8F;
      case WEST, EAST -> 0.6F;
    };
  }

  @Override
  public LevelLightEngine getLightEngine() {
    throw new NotImplementedException();
  }

  @Override
  public int getBlockTint(BlockPos blockPos, ColorResolver colorResolver) {
    if (colorResolver == BiomeColors.WATER_COLOR_RESOLVER) {
      return 0x3f76e4;
    } else if (colorResolver == BiomeColors.FOLIAGE_COLOR_RESOLVER) {
      return FoliageColor.getDefaultColor();
    }

    return GrassColor.getDefaultColor();
  }

  @Override
  public @Nullable BlockEntity getBlockEntity(BlockPos pos) {
    return null;
  }

  @Override
  public BlockState getBlockState(BlockPos pos) {
    return pos.equals(BlockPos.ZERO) ? state : Blocks.AIR.defaultBlockState();
  }

  @Override
  public FluidState getFluidState(BlockPos pos) {
    return getBlockState(pos).getFluidState();
  }

  @Override
  public int getHeight() {
    return 16;
  }

  @Override
  public int getMinBuildHeight() {
    return -8;
  }

  @Override
  public int getBrightness(LightLayer lightType, BlockPos blockPos) {
    return 15;
  }

  @Override
  public int getRawBrightness(BlockPos blockPos, int amount) {
    return 15;
  }

  @Override
  public boolean canSeeSky(BlockPos blockPos) {
    return true;
  }
}
