package mysticmods.roots.recipe.fake;

import mysticmods.roots.api.recipe.BaseRecipeData;
import mysticmods.roots.api.recipe.RootsRecipe;
import mysticmods.roots.api.recipe.output.ChanceOutput;
import mysticmods.roots.api.test.entity.EntityTest;
import mysticmods.roots.recipe.AnimalHarvestRecipe;
import mysticmods.roots.recipe.SimpleWorldCrafting;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.List;

public class FakeEntityInteractionRecipe extends RootsRecipe<ItemStackHandler, SimpleWorldCrafting> {
  private final EntityInteractionRecipe recipe;

  public FakeEntityInteractionRecipe(EntityInteractionRecipe recipe) {
    super(new BaseRecipeData());
    this.recipe = recipe;
  }

  public Ingredient getInput () {
    return recipe.input();
  }

  public EntityTest entity() {
    return recipe.test();
  }

  @Override
  public int getCooldown() {
    return recipe.cooldown();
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
  public List<ChanceOutput> getChanceOutputs() {
    return recipe.outputs();
  }

  @Override
  public boolean hasItemOutput(HolderLookup.Provider provider) {
    return false;
  }
}
