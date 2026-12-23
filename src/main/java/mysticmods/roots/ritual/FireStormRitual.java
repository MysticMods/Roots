package mysticmods.roots.ritual;

import mysticmods.roots.api.datamap.DataMaps;
import mysticmods.roots.api.datamap.PropertyDataMap;
import mysticmods.roots.api.ritual.IRitualInstance;
import mysticmods.roots.api.ritual.Ritual;
import mysticmods.roots.blockentity.PyreBlockEntity;
import mysticmods.roots.entity.projectile.MeteorEntity;
import mysticmods.roots.init.ModEntities;
import mysticmods.roots.init.ModRituals;
import mysticmods.roots.util.PositionCache;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;
import java.util.List;

public class FireStormRitual extends Ritual {
  private int count;

  public FireStormRitual(Properties properties) {
    super(properties);
  }

  @Override
  public boolean requiresCache(IRitualInstance iRitualInstance) {
    return true;
  }

  @Override
  public boolean usesCacheThisTick(IRitualInstance iRitualInstance, Level pLevel, BlockPos pPos, BlockState pState, PyreBlockEntity blockEntity) {
    return duration % iRitualInstance.getInterval() == 0;
  }

  @Override
  protected void functionalTick(IRitualInstance instance, Level pLevel, BlockPos pPos, BlockState pState, @Nullable PositionCache pCache, PyreBlockEntity blockEntity, int duration, RandomSource randomSource) {
    assert pCache != null;

    if (duration % instance.getInterval() == 0) {
      List<MeteorEntity> entities = pLevel.getEntitiesOfClass(MeteorEntity.class, pCache.getAABB());
      if (entities.size() < count) {
        MeteorEntity meteor = ModEntities.METEOR.get().create(pLevel);
        double x = pPos.getX() + 16 * (randomSource.nextDouble() - 0.5);
        double y = pPos.getY() + 10;
        double z = pPos.getZ() + 16 * (randomSource.nextDouble() - 0.5);
        if (meteor == null) {
          return;
        }
        meteor.setMinimumHeight(pPos.getY() + 5);
        meteor.setPos(x, y, z);
        pLevel.addFreshEntity(meteor);
      }
    }
  }

  @Override
  protected void initialize(Holder<Ritual> holder) {
    PropertyDataMap properties = holder.getData(DataMaps.RITUAL_PROPERTY_DATA);
    count = properties.get(ModRituals.FIRE_STORM_COUNT);
  }
}
