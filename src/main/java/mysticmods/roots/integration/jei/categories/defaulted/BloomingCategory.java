package mysticmods.roots.integration.jei.categories.defaulted;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.ingredients.IIngredientRenderer;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mysticmods.roots.api.RootsTags;
import mysticmods.roots.init.ModItems;
import mysticmods.roots.integration.jei.RootsJEIPlugin;
import mysticmods.roots.integration.jei.categories.RootsDefaultCategory;
import mysticmods.roots.integration.jei.ingredient.CustomIngredient;
import mysticmods.roots.recipe.fake.FakeBloomingRecipe;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class BloomingCategory extends RootsDefaultCategory<FakeBloomingRecipe, RecipeHolder<FakeBloomingRecipe>> {
  public BloomingCategory(IGuiHelper helper) {
    super(RootsJEIPlugin.BLOOMING_RECIPE_TYPE, helper, () -> new ItemStack(ModItems.RITUAL_BLOOMING.value()), Component.translatable("roots.jei.blooming"));
  }

  @Override
  public List<CustomIngredient<?>> gatherOutputs(FakeBloomingRecipe recipe) {
    List<CustomIngredient<?>> result = new ArrayList<>();
    result.add(new CustomIngredient<>(RecipeIngredientRole.OUTPUT, VanillaTypes.ITEM_STACK, List.of(recipe.getOutput().getItems())));
    result.addAll(super.gatherOutputs(recipe));
    return result;
  }

  @Override
  protected void addDevice(IRecipeLayoutBuilder builder, FakeBloomingRecipe recipe, IFocusGroup iFocusGroup) {
    if (!recipe.getIngredients().isEmpty()) {
      builder.addSlot(RecipeIngredientRole.RENDER_ONLY, 80, 26)
          .addIngredients(Ingredient.of(RootsTags.Items.RITUAL_PEDESTALS));
    } else {
      builder.addSlot(RecipeIngredientRole.RENDER_ONLY, 80, 26)
          .addIngredients(Ingredient.of(ModItems.RITUAL_BLOOMING.get()));
    }
  }

  @Override
  protected @Nullable IIngredientRenderer<ItemStack> getInputRenderer() {
    return RootsJEIPlugin.RITUAL_INGREDIENT_RENDERER;
  }
}