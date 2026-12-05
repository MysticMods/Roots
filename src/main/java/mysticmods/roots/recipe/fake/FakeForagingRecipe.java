package mysticmods.roots.recipe.fake;

import mysticmods.roots.api.recipe.BaseRecipeData;
import mysticmods.roots.api.recipe.RootsRecipe;
import mysticmods.roots.api.recipe.output.ChanceOutput;
import mysticmods.roots.recipe.AnimalHarvestRecipe;
import mysticmods.roots.recipe.SimpleWorldCrafting;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class FakeForagingRecipe extends RootsRecipe<ItemStackHandler, SimpleWorldCrafting> {
private final Ingredient tool;
private final TagKey<Block> input;
private final List<ChanceOutput> output;
private final boolean waterlogged;

  public FakeForagingRecipe(@Nullable TagKey<Item> tool, TagKey<Block> input, List<ChanceOutput> output, boolean waterlogged) {
    super(new BaseRecipeData());
    this.tool = tool == null ? Ingredient.EMPTY : Ingredient.of(tool);
    this.input = input;
    this.output = output;
    this.waterlogged = waterlogged;
  }

  public boolean isWaterlogged () {
    return waterlogged;
  }

  public TagKey<Block> getInput () {
    return input;
  }

  public Ingredient getTool () {
    return tool;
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
    return output;
  }

  @Override
  public boolean hasItemOutput(HolderLookup.Provider provider) {
    return false;
  }
}
