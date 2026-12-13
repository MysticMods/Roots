package mysticmods.roots.integration.jei.categories.defaulted;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.ingredients.IIngredientRenderer;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mysticmods.roots.api.RootsAPI;
import mysticmods.roots.api.RootsTags;
import mysticmods.roots.api.recipe.ComplexEntityType;
import mysticmods.roots.init.ModItems;
import mysticmods.roots.integration.jei.RootsJEIPlugin;
import mysticmods.roots.integration.jei.categories.RootsDefaultCategory;
import mysticmods.roots.integration.jei.ingredient.CustomIngredient;
import mysticmods.roots.integration.jei.ingredient.entity.RootsEntityType;
import mysticmods.roots.recipe.pyre.SummonCreaturesRecipe;
import mysticmods.roots.util.Pos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class SummonCreaturesCategory extends RootsDefaultCategory<SummonCreaturesRecipe, RecipeHolder<SummonCreaturesRecipe>> {
  public SummonCreaturesCategory(IGuiHelper helper) {
    super(RootsJEIPlugin.SUMMON_CREATURES_RECIPE_TYPE, helper, () -> new ItemStack(ModItems.RITUAL_SUMMON_CREATURES.get()), Component.translatable("roots.jei.summon_creatures"));
  }

  @Override
  public void setRecipe(IRecipeLayoutBuilder builder, SummonCreaturesRecipe recipe, IFocusGroup iFocusGroup) {
    super.setRecipe(builder, recipe, iFocusGroup);

    ComplexEntityType entityType = recipe.getEntity();

    var collector = builder.addInvisibleIngredients(RecipeIngredientRole.OUTPUT);
    collector.addIngredients(Ingredient.of(DeferredSpawnEggItem.byId(entityType.type())));

    List<RootsEntityType> types = List.of(new RootsEntityType(entityType.type()));

    builder.addSlot(RecipeIngredientRole.OUTPUT, 128, 16 + getOutputYPadding())
        .setCustomRenderer(RootsJEIPlugin.ENTITY_TYPE, RootsJEIPlugin.MAIN_ENTITY_RENDERER)
        .addIngredients(RootsJEIPlugin.ENTITY_TYPE, types);
  }

  @Override
  protected void addOutputs(IRecipeLayoutBuilder builder, SummonCreaturesRecipe recipe, IFocusGroup iFocusGroup, Pos pos) {
    List<CustomIngredient<?>> outputs = gatherOutputs(recipe);
    if (!outputs.isEmpty()) {
      RootsAPI.LOG.error("Summon Creatures recipe {} has outputs, this is not expected!");
    }
  }

  @Override
  protected void addDevice(IRecipeLayoutBuilder builder, SummonCreaturesRecipe recipe, IFocusGroup iFocusGroup) {
    builder.addSlot(RecipeIngredientRole.RENDER_ONLY, 80, 26)
        .addIngredients(Ingredient.of(RootsTags.Items.RITUAL_PEDESTALS));
  }

  @Override
  protected @Nullable IIngredientRenderer<ItemStack> getInputRenderer() {
    return RootsJEIPlugin.RITUAL_INGREDIENT_RENDERER;
  }
}
