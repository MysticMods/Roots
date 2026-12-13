package mysticmods.roots.integration.jei.ingredient.item;

import mezz.jei.api.ingredients.IIngredientRenderer;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.IIngredientTypeWithSubtypes;
import mysticmods.roots.integration.jei.RootsJEIPlugin;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class RootsRitualPedestalIngredientRenderer<T> implements IIngredientRenderer<T> {
  private final TagKey<Item> tag;
  private final IIngredientType<T> type;
  private IIngredientRenderer<T> renderer;
  //private final IIngredientRenderer<ItemStack> itemRenderer;
  private final Component tooltip;

  public RootsRitualPedestalIngredientRenderer(IIngredientType<T> type, TagKey<Item> tag, Component tooltip) {
    this.tag = tag;
    this.type = type;
    //this.itemRenderer = RootsJEIPlugin.get().getIngredientManager().getIngredientRenderer(VanillaTypes.ITEM_STACK);
    this.tooltip = tooltip;
  }

  protected IIngredientRenderer<T> getRenderer () {
    if (renderer == null) {
      this.renderer = RootsJEIPlugin.get().getIngredientManager().getIngredientRenderer(type);
    }
    return this.renderer;
  }

  @Override
  public void render(GuiGraphics guiGraphics, T ingredient) {
    getRenderer().render(guiGraphics, ingredient);
  }

  @Override
  public List<Component> getTooltip(T ingredient, TooltipFlag tooltipFlag) {
    List<Component> result = getRenderer().getTooltip(ingredient, tooltipFlag);
    result.add(Component.empty());
    result.add(tooltip);
    return result;
  }
}
