package mysticmods.roots.api.recipe.cache;

import mysticmods.roots.api.recipe.IRootsRecipe;
import mysticmods.roots.api.recipe.type.ResolvingRecipeType;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.level.Level;
import org.apache.commons.lang3.NotImplementedException;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.function.Supplier;

public class BiRecipeCache<V, R extends RecipeInput, T extends Recipe<R> & IRootsRecipe<R>> implements IRecipeValidator<V, R, T> {
  protected final RecipeCache<V, R, T> cachedRecipe;
  protected final RecipeCache<V, R, T> lastRecipe;
  protected final Supplier<R> craftingSupplier;

  protected long lastValidated = -1;

  public BiRecipeCache(ResolvingRecipeType<V, R, T> resolver, Supplier<R> craftingSupplier) {
    this.cachedRecipe = new RecipeCache<>("cached_recipe", resolver, craftingSupplier);
    this.lastRecipe = new RecipeCache<>("last_recipe", resolver, craftingSupplier);
    this.craftingSupplier = craftingSupplier;
  }

  @Override
  public boolean revalidateRecipe(Level level) {
    if (level == null) {
      return false;
    }

    if (lastValidated == level.getGameTime() && !level.isClientSide()) {
      return false;
    }

    boolean changed = false;
    
    for (RecipeCache<V, R, T> cache : getCaches()) {
      if (cache.validate(level)) {
        changed = true;
      }
    }
    
    changed = checkMatches(level, changed);

    lastValidated = level.getGameTime();

    return changed;
  }

  @Override
  public boolean checkMatches(Level level, boolean changed) {
    boolean matched = false;
    if (cachedRecipe.isEmpty()) {
      if (lastRecipe.hasRecipe() && lastRecipe.matches(craftingSupplier.get(), level)) {
        cachedRecipe.promoteFrom(lastRecipe);
        matched = true;
        changed = true;
      } else {
        if (cachedRecipe.search(level)) {
          changed = true;
        }
      }
    }

    if (cachedRecipe.hasRecipe()) {
      // only test once
      if (!matched && !cachedRecipe.matches(craftingSupplier.get(), level)) {
        cachedRecipe.clear();
      }
    }
    return changed;
  }

  @Override
  public void saveAdditional(CompoundTag pTag, HolderLookup.Provider provider) {
    cachedRecipe.saveAdditional(pTag, provider);
    lastRecipe.saveAdditional(pTag, provider);
  }

  @Override
  public void loadAdditional(CompoundTag pTag, HolderLookup.Provider provider) {
    cachedRecipe.loadAdditional(pTag, provider);
    lastRecipe.loadAdditional(pTag, provider);
  }

  @Override
  public @Nullable RecipeHolder<T> getLastRecipeHolder() {
    return lastRecipe.getRecipeHolder();
  }

  @Override
  public @Nullable RecipeHolder<T> getCachedRecipeHolder() {
    return cachedRecipe.getRecipeHolder();
  }

  @Override
  public @Nullable RecipeHolder<T> getCurrentRecipeHolder() {
    return null;
  }

  @Override
  public Collection<RecipeCache<V, R, T>> getCaches() {
    return List.of(lastRecipe, cachedRecipe);
  }

  @Override
  public void setLastRecipe(RecipeHolder<T> recipe) {
    resetLastValidated();
    lastRecipe.setRecipe(recipe);
  }

  @Override
  public void setCurrentRecipe (RecipeHolder<T> recipe) {
    throw new NotImplementedException("BiRecipeCache has no current recipe cache");
  }

  @Override
  public void setCachedRecipe (RecipeHolder<T> recipe) {
    resetLastValidated();
    cachedRecipe.setRecipe(recipe);
  }

  public boolean areSameRecipe () {
    return cachedRecipe.is(lastRecipe);
  }

  @Override
  public void clearCachedRecipe() {
    resetLastValidated();
    cachedRecipe.clear();
  }

  @Override
  public void clearLastRecipe() {
    resetLastValidated();
    lastRecipe.clear();
  }

  @Override
  public void clearCurrentRecipe() {
    resetLastValidated();
  }

  @Override
  public void resetLastValidated() {
    lastValidated = -1;  }

  @Override
  public @Nullable RecipeCache<V, R, T> getCachedRecipeCache() {
    return cachedRecipe;
  }

  @Override
  public @Nullable RecipeCache<V, R, T> getLastRecipeCache() {
    return lastRecipe;
  }
}
