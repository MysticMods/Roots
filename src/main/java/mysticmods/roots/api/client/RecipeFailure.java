package mysticmods.roots.api.client;

import mysticmods.roots.api.recipe.IRootsRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;

// Send one of these/a list of htese to indicate
// - an ingredient is missing
// - conditions haven't been met
// - power isn't available
// - something is on cooldown
public record RecipeFailure<T extends IRootsRecipe<?>>(RecipeHolder<T> recipe, FailureType type) {
  public enum FailureType {
    INGREDIENT,
    CONDITION,
    POWER,
    COOLDOWN
  }
}
