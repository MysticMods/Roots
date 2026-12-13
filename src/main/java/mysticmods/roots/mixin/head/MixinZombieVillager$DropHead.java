package mysticmods.roots.mixin.head;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import mysticmods.roots.init.ModItems;
import net.minecraft.world.entity.monster.Drowned;
import net.minecraft.world.entity.monster.ZombieVillager;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ZombieVillager.class)
public class MixinZombieVillager$DropHead {
  @WrapMethod(method = "getSkull")
  private ItemStack roots$getSkull(Operation<ItemStack> original) {
    return new ItemStack(ModItems.ZOMBIE_VILLAGER_HEAD);
  }
}
