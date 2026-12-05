package mysticmods.roots.mixin.integration.emi;

import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.stack.ListEmiIngredient;
import dev.emi.emi.jemi.JemiStack;
import dev.emi.emi.jemi.impl.JemiIngredientAcceptor;
import mezz.jei.api.ingredients.IIngredientHelper;
import mezz.jei.api.ingredients.IIngredientRenderer;
import mezz.jei.api.ingredients.IIngredientType;
import mysticmods.roots.integration.emi.IRootsJemiIngredientAcceptorExtender;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

import java.util.ArrayList;
import java.util.List;

@Pseudo
@Mixin(JemiIngredientAcceptor.class)
public abstract class MixinJemiIngredientAcceptor implements IRootsJemiIngredientAcceptorExtender {
  @Shadow
  protected abstract void addStack(EmiStack stack);

  @Override
  public <I> JemiIngredientAcceptor roots_1_21$addIngredients(IIngredientType<I> ingredientType, List<I> ingredients, IIngredientHelper<I> helper, IIngredientRenderer<I> renderer) {
    List<JemiStack<?>> stacks = new ArrayList<>();
    for (I ingredient : ingredients) {
      stacks.add(new JemiStack<>(ingredientType, helper, renderer, ingredient));
    }
    EmiIngredient ingredient = EmiIngredient.of(stacks, 1);
    return (JemiIngredientAcceptor) (Object) this;
  }
}
