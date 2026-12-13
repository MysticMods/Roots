package mysticmods.roots.mixin.accessor;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(LivingEntity.class)
public interface AccessorMixinLivingEntity {
  @Invoker("tickEffects")
  void roots$CallTickEffects();

  @Invoker("shouldDropLoot")
  boolean roots$shouldDropLoot();
}
