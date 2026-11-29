package mysticmods.roots.integration.jei.categories.conditionless;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mysticmods.roots.api.recipe.output.ChanceOutput;
import mysticmods.roots.integration.jei.RootsJEIPlugin;
import mysticmods.roots.integration.jei.categories.defaulted.RootsDefaultCategory;
import mysticmods.roots.integration.jei.ingredient.entity.RootsEntityType;
import mysticmods.roots.integration.jei.widget.CooldownWidget;
import mysticmods.roots.recipe.fake.EntityInteractionRecipe;
import mysticmods.roots.recipe.fake.FakeEntityInteractionRecipe;
import mysticmods.roots.util.Pos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;

import java.util.List;

public class EntityInteractionCategory extends RootsDefaultCategory<FakeEntityInteractionRecipe> {
  public EntityInteractionCategory(IGuiHelper helper) {
    super(RootsJEIPlugin.ENTITY_INTERACTION_TYPE, helper, () -> new ItemStack(Items.GLASS_BOTTLE), Component.translatable("roots.jei.entity_interaction"));
  }

  @Override
  protected void addInputs(IRecipeLayoutBuilder builder, FakeEntityInteractionRecipe recipe, IFocusGroup iFocusGroup, Pos pos) {
    super.addInputs(builder, recipe, iFocusGroup, pos);

    var collector = builder.addInvisibleIngredients(RecipeIngredientRole.INPUT);

    for (EntityType<?> entityType : recipe.entity().getEntityTypes()) {
      SpawnEggItem inputItem = DeferredSpawnEggItem.byId(entityType);
      collector.addIngredients(Ingredient.of(inputItem));
    }

    List<RootsEntityType> types = recipe.entity().getEntityTypes().stream().map(RootsEntityType::new).toList();

    builder.addSlot(RecipeIngredientRole.INPUT, getIngredientXPadding() + 16, getIngredientYPadding() + 16)
        .setCustomRenderer(RootsJEIPlugin.ENTITY_TYPE, RootsJEIPlugin.MAIN_ENTITY_RENDERER)
        .addIngredients(RootsJEIPlugin.ENTITY_TYPE, types);
  }

  @Override
  protected void addDevice(IRecipeLayoutBuilder builder, FakeEntityInteractionRecipe recipe, IFocusGroup iFocusGroup) {
    builder.addSlot(RecipeIngredientRole.RENDER_ONLY, 80, 26)
        .addIngredients(recipe.getInput());
  }
}
