package mysticmods.roots.mixin.head;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import mysticmods.roots.init.ModItems;
import net.minecraft.world.entity.monster.Drowned;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Drowned.class)
public class MixinDrowned$DropHead {
  @WrapMethod(method = "getSkull")
  private ItemStack roots$getSkull(Operation<ItemStack> original) {
    return new ItemStack(ModItems.DROWNED_HEAD);
  }
}
