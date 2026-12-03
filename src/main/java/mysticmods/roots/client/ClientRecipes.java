package mysticmods.roots.client;

import mysticmods.roots.api.RootsAPI;
import mysticmods.roots.config.ConfigManager;
import mysticmods.roots.recipe.AnimalHarvestRecipe;
import mysticmods.roots.recipe.fake.FakeAnimalHarvestRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.ArrayList;
import java.util.List;

public class ClientRecipes {
  public static List<RecipeHolder<FakeAnimalHarvestRecipe>> ANIMAL_HARVEST_RECIPES = new ArrayList<>();

  public static void clear() {
    if (ConfigManager.DEBUG_JEI.getAsBoolean()) {
      RootsAPI.LOG.error("Animal Harvest recipes cleared");
    }
    ANIMAL_HARVEST_RECIPES = new ArrayList<>();
  }
}
