package mysticmods.roots.recipe.fake;

import mysticmods.roots.api.RootsTags;
import mysticmods.roots.api.recipe.BaseRecipeData;
import mysticmods.roots.api.recipe.RootsRecipe;
import mysticmods.roots.recipe.SimpleWorldCrafting;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class FakeBloomingRecipe extends RootsRecipe<ItemStackHandler, SimpleWorldCrafting> {
  private final TagKey<Block> tag;
  private final NonNullList<Ingredient> input;
  private final List<ItemStack> output;

  public FakeBloomingRecipe(@Nullable Ingredient input, List<ItemStack> output, TagKey<Block> tag) {
    super(new BaseRecipeData());
    this.tag = tag;
    this.input = input == null ? NonNullList.create() : NonNullList.copyOf(List.of(input));
    this.output = output;
/*    this.input = Ingredient.of(BuiltInRegistries.BLOCK.getTag(tag).map(HolderSet::stream).orElse(Stream.empty())
        .map(Holder::value).map(ItemStack::new).filter(o -> !o.isEmpty()));*/
  }

  @Override
  public NonNullList<Ingredient> getIngredients() {
    return input;
  }

  public TagKey<Block> getTag() {
    return tag;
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
  public List<ItemStack> getOtherOutputs() {
    return output;
  }

  @Override
  public boolean hasItemOutput(HolderLookup.Provider provider) {
    return false;
  }

  public static List<FakeBloomingRecipe> getRecipes() {
    List<FakeBloomingRecipe> result = new ArrayList<>();

    List<ItemStack> mainOutput = BuiltInRegistries.BLOCK.getTag(RootsTags.Blocks.BLOOMING_ELIGIBLE_FLOWERS)
        .map(HolderSet::stream).orElse(Stream.empty()).filter(o -> !o.is(RootsTags.Blocks.BLOOMING_INELIGIBLE_BLOCKS))
        .map(Holder::value).map(ItemStack::new).filter(o -> !o.isEmpty()).toList();
    result.add(new FakeBloomingRecipe(null, mainOutput, RootsTags.Blocks.BLOOMING_ELIGIBLE_FLOWERS));

    BuiltInRegistries.BLOCK.getTag(RootsTags.Blocks.BLOOMING_ELIGIBLE_PEDESTAL_FLOWERS).map(HolderSet::stream).orElse(Stream.empty()).filter(o -> !o.is(RootsTags.Blocks.BLOOMING_INELIGIBLE_BLOCKS)).map(Holder::value).forEach(o -> {
      result.add(new FakeBloomingRecipe(Ingredient.of(o), List.of(new ItemStack(o)), RootsTags.Blocks.BLOOMING_ELIGIBLE_PEDESTAL_FLOWERS));
    });

    return result;
  }
}
