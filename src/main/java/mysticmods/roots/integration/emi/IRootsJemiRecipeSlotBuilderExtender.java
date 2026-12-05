package mysticmods.roots.integration.emi;

import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.ingredients.IIngredientHelper;
import mezz.jei.api.ingredients.IIngredientRenderer;
import mezz.jei.api.ingredients.IIngredientType;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public interface IRootsJemiRecipeSlotBuilderExtender {
  <I> IRecipeSlotBuilder roots_1_21$addIngredients(IIngredientType<I> ingredientType, List<@Nullable I> ingredients, IIngredientHelper<I> helper, IIngredientRenderer<I> renderer);
}
