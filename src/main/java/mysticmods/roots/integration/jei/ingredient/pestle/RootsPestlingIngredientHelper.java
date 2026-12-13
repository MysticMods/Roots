package mysticmods.roots.integration.jei.ingredient.pestle;

import mezz.jei.api.ingredients.IIngredientHelper;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mysticmods.roots.api.RootsAPI;
import mysticmods.roots.api.recipe.input.Pestling;
import mysticmods.roots.integration.jei.RootsJEIPlugin;
import net.minecraft.resources.ResourceLocation;

import javax.annotation.Nullable;

public class RootsPestlingIngredientHelper implements IIngredientHelper<Pestling> {
  @Override
  public IIngredientType<Pestling> getIngredientType() {
    return RootsJEIPlugin.PESTLING_INGREDIENT;
  }

  @Override
  public String getDisplayName(Pestling type) {
    return type.asComponent().getString();
  }

  @SuppressWarnings("removal")
  @Override
  public String getUniqueId(Pestling ingredient, UidContext context) {
    return getUid(ingredient, context);
  }

  @Override
  public String getUid(Pestling type, UidContext context) {
    return getResourceLocation(type).toString();
  }

  @Override
  public ResourceLocation getResourceLocation(Pestling type) {
    return RootsAPI.rl("pestling");
  }

  @Override
  public Pestling copyIngredient(Pestling type) {
    return type;
  }

  @Override
  public String getErrorInfo(@Nullable Pestling type) {
    if (type == null) {
      return "null";
    }
    ResourceLocation name = getResourceLocation(type);
    if (name == null) {
      return "unnamed";
    }
    return name.toString();
  }
}