package mysticmods.roots.recipe.fake;

import mysticmods.roots.api.recipe.BaseRecipeData;
import mysticmods.roots.api.recipe.RootsRecipe;
import mysticmods.roots.api.recipe.output.VariableOutput;
import mysticmods.roots.recipe.AnimalHarvestRecipe;
import mysticmods.roots.recipe.SimpleWorldCrafting;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.List;

public class FakeAnimalHarvestRecipe extends RootsRecipe<ItemStackHandler, SimpleWorldCrafting> {
  private final AnimalHarvestRecipe recipe;

  public FakeAnimalHarvestRecipe(AnimalHarvestRecipe recipe) {
    super(new BaseRecipeData());
    this.recipe = recipe;
  }

  public EntityType<?> entity() {
    return recipe.entity();
  }

  @Override
  public RecipeSerializer<?> getSerializer() {
    return null;
  }

  @Override
  public RecipeType<?> getType() {
    return null;
  }

  @Override
  public List<VariableOutput> getVaryingOutputs() {
    return recipe.loot();
  }

  @Override
  public boolean hasItemOutput(HolderLookup.Provider provider) {
    return false;
  }
}
