package mysticmods.roots.integration.jei.ingredient.durability;

import com.mojang.blaze3d.systems.RenderSystem;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.ingredients.IIngredientRenderer;
import mysticmods.roots.api.RootsAPI;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public record RootsDurabilityRenderer(int damage) implements IIngredientRenderer<ItemStack> {
  public MutableComponent asNumber() {
    return Component.literal(String.join("\uf801", String.valueOf(damage)
        .split(""))).withStyle(style -> style.withFont(RootsAPI.MINI_OUTLINE_FONT));
  }

  @Override
  public void render(GuiGraphics guiGraphics, @Nullable ItemStack ingredient) {
    if (ingredient != null) {
      RenderSystem.enableDepthTest();

      Minecraft minecraft = Minecraft.getInstance();
      Font font = getFontRenderer(minecraft, ingredient);
      guiGraphics.renderFakeItem(ingredient, 0, 0);
      guiGraphics.pose().pushPose();
      guiGraphics.pose().translate(0.0F, 0.0F, 200.0F);
      float calDamage = ingredient.getMaxDamage() - damage;
      int l = Math.max(1, Math.round(13.0F - calDamage * 13.0F / (float)ingredient.getMaxDamage()));
      int i = 0xff0000;
      int j = 2;
      int k = 13;
      guiGraphics.fill(RenderType.guiOverlay(), j, k, j + 13, k + 2, -16777216);
      guiGraphics.fill(RenderType.guiOverlay(), j, k, j + l, k + 1, i | 0xFF000000);
      Component text = asNumber();
      guiGraphics.drawString(font, text, 19 - 2 - font.width(text), 6 + 3, 16777215, false);
      guiGraphics.pose().popPose();
      RenderSystem.disableBlend();
    }
  }

  // TODO:
  @SuppressWarnings("removal")
  @Override
  public List<Component> getTooltip(ItemStack ingredient, TooltipFlag tooltipFlag) {
    List<Component> result = new ArrayList<>();
    result.add(Component.translatable("roots.text.durability", damage));
    result.add(Component.empty());
    result.add(Component.translatable("roots.text.durability.description", damage));
    result.add(Component.empty());
    return result;
  }

  @Override
  public void getTooltip(ITooltipBuilder tooltip, ItemStack ingredient, TooltipFlag tooltipFlag) {
    tooltip.addAll(getTooltip(ingredient, tooltipFlag));
  }
}
