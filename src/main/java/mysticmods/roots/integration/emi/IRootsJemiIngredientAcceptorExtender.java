package mysticmods.roots.integration.emi;

import dev.emi.emi.jemi.impl.JemiIngredientAcceptor;
import mezz.jei.api.ingredients.IIngredientHelper;
import mezz.jei.api.ingredients.IIngredientRenderer;
import mezz.jei.api.ingredients.IIngredientType;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public interface IRootsJemiIngredientAcceptorExtender {
  <I> JemiIngredientAcceptor roots_1_21$addIngredients(IIngredientType<I> ingredientType, List<@Nullable I> ingredients, IIngredientHelper<I> helper, IIngredientRenderer<I> renderer);
}
