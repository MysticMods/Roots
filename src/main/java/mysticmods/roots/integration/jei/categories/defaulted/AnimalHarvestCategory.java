package mysticmods.roots.integration.jei.categories.defaulted;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mysticmods.roots.init.ModItems;
import mysticmods.roots.init.ModRituals;
import mysticmods.roots.integration.jei.RootsJEIPlugin;
import mysticmods.roots.integration.jei.categories.RootsDefaultCategory;
import mysticmods.roots.integration.jei.ingredient.entity.RootsEntityType;
import mysticmods.roots.recipe.fake.FakeAnimalHarvestRecipe;
import mysticmods.roots.util.Pos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;

import java.util.List;

// TODO: Conditions
public class AnimalHarvestCategory extends RootsDefaultCategory<FakeAnimalHarvestRecipe, RecipeHolder<FakeAnimalHarvestRecipe>> {
  public AnimalHarvestCategory(IGuiHelper helper) {
    super(RootsJEIPlugin.ANIMAL_HARVEST_RECIPE_TYPE, helper, () -> new ItemStack(ModItems.RITUAL_ANIMAL_HARVEST.get()), Component.translatable("roots.jei.animal_harvest"));
  }

  @Override
  protected void addInputs(IRecipeLayoutBuilder builder, FakeAnimalHarvestRecipe recipe, IFocusGroup iFocusGroup, Pos pos) {
    super.addInputs(builder, recipe, iFocusGroup, pos);

    var collector = builder.addInvisibleIngredients(RecipeIngredientRole.INPUT);

    SpawnEggItem inputItem = DeferredSpawnEggItem.byId(recipe.entity());
    collector.addIngredients(Ingredient.of(inputItem));

    List<RootsEntityType> types = List.of(new RootsEntityType(recipe.entity()));

    builder.addSlot(RecipeIngredientRole.INPUT, getIngredientXPadding() + 16, getIngredientYPadding() + 16)
        .setCustomRenderer(RootsJEIPlugin.ENTITY_TYPE, RootsJEIPlugin.MAIN_ENTITY_RENDERER)
        .addIngredients(RootsJEIPlugin.ENTITY_TYPE, types);
  }

  @Override
  protected void addDevice(IRecipeLayoutBuilder builder, FakeAnimalHarvestRecipe recipe, IFocusGroup iFocusGroup) {
    builder.addSlot(RecipeIngredientRole.RENDER_ONLY, 80, 26)
        .addIngredients(Ingredient.of(ModRituals.ANIMAL_HARVEST.get().simple().getRitualIcon()));
  }
}
