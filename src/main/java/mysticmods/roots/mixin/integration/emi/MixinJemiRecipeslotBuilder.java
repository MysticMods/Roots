package mysticmods.roots.mixin.integration.emi;

import dev.emi.emi.jemi.impl.JemiIngredientAcceptor;
import dev.emi.emi.jemi.impl.JemiRecipeSlotBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.ingredients.IIngredientHelper;
import mezz.jei.api.ingredients.IIngredientRenderer;
import mezz.jei.api.ingredients.IIngredientType;
import mysticmods.roots.api.RootsAPI;
import mysticmods.roots.integration.emi.IRootsJemiIngredientAcceptorExtender;
import mysticmods.roots.integration.emi.IRootsJemiRecipeSlotBuilderExtender;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

import java.util.List;

@Pseudo
@Mixin(JemiRecipeSlotBuilder.class)
public abstract class MixinJemiRecipeslotBuilder implements IRootsJemiRecipeSlotBuilderExtender {
  @Shadow
  @Final
  public JemiIngredientAcceptor acceptor;

  @Override
  public <I> IRecipeSlotBuilder roots_1_21$addIngredients(IIngredientType<I> ingredientType, List<I> ingredients, IIngredientHelper<I> helper, IIngredientRenderer<I> renderer) {
    if (acceptor instanceof IRootsJemiIngredientAcceptorExtender extender) {
      extender.roots_1_21$addIngredients(ingredientType, ingredients, helper, renderer);
    } else {
      RootsAPI.LOG.error("Failed to add ingredients '{}' as the acceptor does not provide the extension required.", ingredients);
    }
    return (IRecipeSlotBuilder) this;
  }
}
