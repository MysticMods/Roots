package mysticmods.roots.recipe.fake;

import mysticmods.roots.api.RootsAPI;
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
import net.minecraft.world.item.crafting.RecipeHolder;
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
  private final Ingredient output;

  public FakeBloomingRecipe(@Nullable Ingredient input, Ingredient output, TagKey<Block> tag) {
    super(new BaseRecipeData());
    this.tag = tag;
    this.input = input == null ? NonNullList.create() : NonNullList.copyOf(List.of(input));
    this.output = output;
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

  public Ingredient getOutput () {
    return output;
  }

  @Override
  public boolean hasItemOutput(HolderLookup.Provider provider) {
    return false;
  }

  public static List<RecipeHolder<FakeBloomingRecipe>> getRecipes() {
    List<RecipeHolder<FakeBloomingRecipe>> result = new ArrayList<>();

    List<ItemStack> mainOutput = BuiltInRegistries.BLOCK.getTag(RootsTags.Blocks.BLOOMING_ELIGIBLE_FLOWERS)
        .map(HolderSet::stream).orElse(Stream.empty()).filter(o -> !o.is(RootsTags.Blocks.BLOOMING_INELIGIBLE_BLOCKS))
        .map(Holder::value).map(ItemStack::new).filter(o -> !o.isEmpty()).toList();
    result.add(new RecipeHolder<>(RootsAPI.rl("/default_blooming_output"), new FakeBloomingRecipe(null, Ingredient.of(mainOutput.toArray(ItemStack[]::new)), RootsTags.Blocks.BLOOMING_ELIGIBLE_FLOWERS)));

    BuiltInRegistries.BLOCK.getTag(RootsTags.Blocks.BLOOMING_ELIGIBLE_PEDESTAL_FLOWERS).map(HolderSet::stream).orElse(Stream.empty()).filter(o -> !o.is(RootsTags.Blocks.BLOOMING_INELIGIBLE_BLOCKS)).forEach(o -> result.add(new RecipeHolder<>(RootsAPI.rl("/blooming_pedestal/" + o.getKey().location().getNamespace() + "/" + o.getKey().location().getPath()),  new FakeBloomingRecipe(Ingredient.of(o.value()), Ingredient.of(new ItemStack(o.value())), RootsTags.Blocks.BLOOMING_ELIGIBLE_PEDESTAL_FLOWERS))));

    return result;
  }
}
