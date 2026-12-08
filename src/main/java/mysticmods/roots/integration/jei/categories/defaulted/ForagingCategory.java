package mysticmods.roots.integration.jei.categories.defaulted;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mysticmods.roots.api.RootsAPI;
import mysticmods.roots.api.RootsTags;
import mysticmods.roots.block.WaterloggedBlock;
import mysticmods.roots.init.ModItems;
import mysticmods.roots.integration.jei.RootsJEIPlugin;
import mysticmods.roots.integration.jei.categories.RootsDefaultCategory;
import mysticmods.roots.integration.jei.ingredient.block.SimpleBlockType;
import mysticmods.roots.recipe.fake.FakeForagingRecipe;
import mysticmods.roots.util.Pos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ForagingCategory extends RootsDefaultCategory<FakeForagingRecipe, RecipeHolder<FakeForagingRecipe>> {
  public ForagingCategory(IGuiHelper helper) {
    super(RootsJEIPlugin.FORAGING_RECIPE_TYPE, helper, () -> new ItemStack(ModItems.STONE_KNIFE.get()), Component.translatable("roots.jei.foraging"), RootsAPI.rl("textures/gui/jei/default_block_break.png"));
  }

  @Override
  protected void addInputs(IRecipeLayoutBuilder builder, FakeForagingRecipe recipe, IFocusGroup iFocusGroup, Pos pos) {
    super.addInputs(builder, recipe, iFocusGroup, pos);

    Set<Item> invisibleItems = new HashSet<>();
    List<SimpleBlockType> ingredient = new ArrayList<>();
    if (recipe.getInput() != null) {
      BuiltInRegistries.BLOCK.getTag(recipe.getInput()).ifPresent(tag -> {
        for (Holder<Block> holder : tag) {
          BlockState state = holder.value().defaultBlockState();
          if (state.hasProperty(DoublePlantBlock.HALF)) {
            state = state.setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER);
          }

          if (recipe.isWaterlogged()) {
            if (state.hasProperty(WaterloggedBlock.WATERLOGGED)) {
              state = state.setValue(WaterloggedBlock.WATERLOGGED, true);
              invisibleItems.add(state.getBlock().asItem());
              ingredient.add(new SimpleBlockType(state));
            }
          } else {
            ingredient.add(new SimpleBlockType(state));
            invisibleItems.add(state.getBlock().asItem());
          }
        }
      });
    }
    if (recipe.getInputState() != null) {
      ingredient.add(new SimpleBlockType(recipe.getInputState()));
      invisibleItems.add(recipe.getInputState().getBlock().asItem());
    }
    builder.addSlot(RecipeIngredientRole.INPUT, 76, 25)
        .addIngredients(RootsJEIPlugin.BLOCK_TYPE, ingredient)
        .setCustomRenderer(RootsJEIPlugin.BLOCK_TYPE, RootsJEIPlugin.BLOCK_RENDERER);
    invisibleItems.removeIf(o -> o == Items.AIR);
    builder.addInvisibleIngredients(RecipeIngredientRole.INPUT).addItemStacks(invisibleItems.stream().map(ItemStack::new).toList());
  }

  @Override
  protected void addDevice(IRecipeLayoutBuilder builder, FakeForagingRecipe recipe, IFocusGroup iFocusGroup) {
    var tool = recipe.getTool();
    if (tool != null && !tool.isEmpty()) {
      builder.addSlot(RecipeIngredientRole.RENDER_ONLY, 26, 25)
          .addIngredients(tool);
    }
  }

  @Override
  protected Ingredient getTool() {
    // TODO: ???
    return Ingredient.of(RootsTags.Items.KNIVES);
  }
}