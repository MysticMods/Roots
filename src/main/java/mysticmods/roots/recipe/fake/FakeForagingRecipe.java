package mysticmods.roots.recipe.fake;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import mysticmods.roots.api.RootsAPI;
import mysticmods.roots.api.RootsTags;
import mysticmods.roots.api.recipe.BaseRecipeData;
import mysticmods.roots.api.recipe.WorldRecipe;
import mysticmods.roots.api.recipe.output.StaticChanceOutput;
import mysticmods.roots.api.recipe.output.VariableOutput;
import mysticmods.roots.api.recipe.output.VaryingChanceOutput;
import mysticmods.roots.api.reference.GLMs;
import mysticmods.roots.api.test.world.AlwaysTrueWorldTest;
import mysticmods.roots.api.test.world.TagMatchWorldTest;
import mysticmods.roots.block.WildRootsBlock;
import mysticmods.roots.config.ConfigManager;
import mysticmods.roots.init.ModBlocks;
import mysticmods.roots.init.ModItems;
import mysticmods.roots.loot.modifiers.AddGrassDropsModifier;
import mysticmods.roots.recipe.SimpleWorldCrafting;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public class FakeForagingRecipe extends WorldRecipe<SimpleWorldCrafting> {
  public static final Codec<FakeForagingRecipe> CODEC = RecordCodecBuilder.create(instance -> instance.group(
      TagKey.codec(Registries.ITEM).optionalFieldOf("tool").forGetter(o -> Optional.ofNullable(o.ingredient)),
      TagKey.codec(Registries.BLOCK).fieldOf("input").forGetter(o -> o.input),
      VariableOutput.LIST_CODEC.fieldOf("output").forGetter(o -> o.output),
      Codec.BOOL.fieldOf("waterlogged").forGetter(o -> o.waterlogged)).apply(instance, FakeForagingRecipe::new));

  private final Ingredient tool;
  private final TagKey<Item> ingredient;
  @Nullable
  private final TagKey<Block> input;
  private final List<VariableOutput> output;
  @Nullable
  private final BlockState inputState;
  private final boolean waterlogged;

  public FakeForagingRecipe(TagKey<Block> input, List<VariableOutput> output, boolean waterlogged) {
    this((TagKey<Item>) null, input, output, waterlogged);
  }

  private FakeForagingRecipe(@SuppressWarnings("OptionalUsedAsFieldOrParameterType") Optional<TagKey<Item>> tool, TagKey<Block> input, List<VariableOutput> output, boolean waterlogged) {
    this(tool.orElse(null), input, output, waterlogged);
  }

  public FakeForagingRecipe(@Nullable TagKey<Item> tool, TagKey<Block> input, List<VariableOutput> output, boolean waterlogged) {
    super(new BaseRecipeData(), new TagMatchWorldTest(input), null, Collections.emptyList(), Collections.emptyList());
    this.ingredient = tool;
    this.tool = tool == null ? Ingredient.EMPTY : Ingredient.of(tool);
    this.input = input;
    this.output = output;
    this.waterlogged = waterlogged;
    this.inputState = null;
  }

  public FakeForagingRecipe(BlockState input, List<VariableOutput> output) {
    super(new BaseRecipeData(), new AlwaysTrueWorldTest(), null, Collections.emptyList(), Collections.emptyList());
    this.input = null;
    this.output = output;
    this.inputState = input;
    this.waterlogged = false;
    this.tool = Ingredient.EMPTY;
    this.ingredient = null;
  }

  public boolean isWaterlogged() {
    return waterlogged;
  }

  @Nullable
  public TagKey<Block> getInput() {
    return input;
  }

  @Nullable
  public BlockState getInputState () {
    return inputState;
  }

  public Ingredient getTool() {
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
  public List<VariableOutput> getVaryingOutputs() {
    return output;
  }

  @Override
  public boolean hasItemOutput(HolderLookup.Provider provider) {
    return false;
  }

  public static List<RecipeHolder<FakeForagingRecipe>> getFakeForagingRecipes() {
    Set<ResourceLocation> loaded = AddGrassDropsModifier.getLoadedGrassModifiers();

    List<RecipeHolder<FakeForagingRecipe>> result = new ArrayList<>();

    // Default grass drops:
    List<VariableOutput> defaultOutputs = new ArrayList<>();

    if (loaded.contains(GLMs.AUBERGINE_SHORT_GRASS) || loaded.contains(GLMs.AUBERGINE_TALL_GRASS)) {
      if (ConfigManager.DROP_AUBERGINE_SEEDS.getAsBoolean()) {
        defaultOutputs.add(new StaticChanceOutput(new ItemStack(ModItems.AUBERGINE_SEEDS), 0.01f));
      }
    }
    if (loaded.contains(GLMs.WILDROOT_SHORT_GRASS) || loaded.contains(GLMs.WILDROOT_TALL_GRASS)) {
      if (ConfigManager.DROP_WILDROOT.getAsBoolean()) {
        defaultOutputs.add(new StaticChanceOutput(new ItemStack(ModItems.WILDROOT), 0.004f));
      }
    }
    if (loaded.contains(GLMs.GROVE_SPORES_SHORT_GRASS) || loaded.contains(GLMs.GROVE_SPORES_TALL_GRASS)) {
      if (ConfigManager.DROP_GROVE_SPORES.getAsBoolean()) {
        defaultOutputs.add(new StaticChanceOutput(new ItemStack(ModItems.GROVE_SPORES), 0.008f));
      }
    }

    if (!defaultOutputs.isEmpty()) {
      result.add(new RecipeHolder<>(RootsAPI.rl("/default_grass_drops"), new FakeForagingRecipe(RootsTags.Blocks.GRASS, defaultOutputs, false)));
    }

    if (loaded.contains(GLMs.GROVE_SPORES_DOUBLE_WATERLOGGED) || loaded.contains(GLMs.GROVE_SPORES_SINGLE_WATERLOGGED)) {
      // TODO: Change this to "item with foraging" rather than RootsTags.Items.KNIVES
      result.add(new RecipeHolder<>(RootsAPI.rl("/waterlogged_foragables"), new FakeForagingRecipe(RootsTags.Items.KNIVES, RootsTags.Blocks.FORAGEABLES, List.of(new VaryingChanceOutput(new ItemStack(ModItems.GROVE_SPORES))), true)));
    }

    List<VariableOutput> otherForagables = new ArrayList<>();

    if (loaded.contains(GLMs.GROVE_SPORES_SINGLE) || loaded.contains(GLMs.GROVE_SPORES_DOUBLE)) {
      otherForagables.add(new VaryingChanceOutput(new ItemStack(ModItems.GROVE_SPORES)));
    }

    if (loaded.contains(GLMs.WILDROOT_DOUBLE) || loaded.contains(GLMs.WILDROOT_SINGLE)) {
      otherForagables.add(new VaryingChanceOutput(new ItemStack(ModItems.WILDROOT)));
    }

    if (!otherForagables.isEmpty()) {
      result.add(new RecipeHolder<>(RootsAPI.rl("/default_foragables"), new FakeForagingRecipe(RootsTags.Items.KNIVES, RootsTags.Blocks.FORAGEABLES, otherForagables, false)));
    }

    // TODO: Squeeze in default block drops
    result.add(new RecipeHolder<>(RootsAPI.rl("/default_wildroot_drops"), new FakeForagingRecipe(ModBlocks.WILD_ROOTS.value().defaultBlockState(), List.of(new StaticChanceOutput(new ItemStack(ModItems.WILDROOT), 1f)))));
    result.add(new RecipeHolder<>(RootsAPI.rl("/default_mossy_wildroot_drops"), new FakeForagingRecipe(ModBlocks.WILD_ROOTS.value().defaultBlockState().setValue(WildRootsBlock.MOSSY, true), List.of(new StaticChanceOutput(new ItemStack(ModItems.WILDROOT), 1f), new StaticChanceOutput(new ItemStack(ModItems.GROVE_SPORES), 1f)))));
    result.add(new RecipeHolder<>(RootsAPI.rl("/default_grove_moss_drops"), new FakeForagingRecipe(RootsTags.Blocks.GROVE_MOSS, List.of(new StaticChanceOutput(new ItemStack(ModItems.GROVE_MOSS), 1f)), false)));

    return result;
  }
}
