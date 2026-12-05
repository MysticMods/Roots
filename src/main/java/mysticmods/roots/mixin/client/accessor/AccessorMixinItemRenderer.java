package mysticmods.roots.mixin.client.accessor;

import net.minecraft.client.renderer.entity.ItemRenderer;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ItemRenderer.class)
public interface AccessorMixinItemRenderer {
/*  @Accessor("itemModelShaper")
  ItemModelShaper roots$GetItemModelShaper();

  @Accessor("TRIDENT_MODEL")
  ModelResourceLocation roots$GetTridentModel();

  @Accessor("TRIDENT_IN_HAND_MODEL")
  ModelResourceLocation roots$GetTridentInHandModel();

  @Accessor("SPYGLASS_MODEL")
  ModelResourceLocation roots$GetSpyglassModel();

  @Accessor("SPYGLASS_IN_HAND_MODEL")
  ModelResourceLocation roots$GetSpyglassInHandModel();*/
}
