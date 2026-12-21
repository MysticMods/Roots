package mysticmods.roots.api.recipe.cache;

import mysticmods.roots.api.recipe.IRootsRecipe;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;

public interface IRecipeValidator<V, R extends RecipeInput, T extends Recipe<R> & IRootsRecipe<R>> {
  boolean revalidateRecipe(Level level);

  boolean checkMatches(Level level, boolean changed);

  void saveAdditional(CompoundTag pTag, HolderLookup.Provider provider);

  void loadAdditional(CompoundTag pTag, HolderLookup.Provider provider);

  @Nullable
  RecipeHolder<T> getLastRecipeHolder();

  @Nullable
  RecipeHolder<T> getCachedRecipeHolder();

  @Nullable
  RecipeHolder<T> getCurrentRecipeHolder();

  Collection<RecipeCache<V, R, T>> getCaches();

  void setLastRecipe(RecipeHolder<T> recipe);

  void setCurrentRecipe(RecipeHolder<T> recipe);

  void setCachedRecipe(RecipeHolder<T> recipe);

  default boolean hasCachedRecipe() {
    return getCachedRecipeHolder() != null;
  }

  default boolean hasLastRecipe() {
    return getLastRecipeHolder() != null;
  }

  default boolean hasCurrentRecipe() {
    return getCurrentRecipeHolder() != null;
  }

  @Nullable
  default T getLastRecipe() {
    var holder = getLastRecipeHolder();

    if (holder == null) {
      return null;
    }

    return holder.value();
  }

  @Nullable
  default T getCachedRecipe() {
    var holder = getCachedRecipeHolder();

    if (holder == null) {
      return null;
    }

    return holder.value();
  }

  @Nullable
  default T getCurrentRecipe() {
    var holder = getCurrentRecipeHolder();

    if (holder == null) {
      return null;
    }

    return holder.value();
  }

  void clearCachedRecipe();

  void clearLastRecipe();

  void clearCurrentRecipe();

  void resetLastValidated ();

  @Nullable
  RecipeCache<V, R, T> getCachedRecipeCache ();

  @Nullable
  RecipeCache<V, R, T> getLastRecipeCache ();

  @Nullable
  default RecipeCache<V, R, T> getCurrentRecipeCache () {
    return null;
  }

  default void clear() {
    var cached = getCachedRecipeCache();
    if (cached != null) {
      cached.clear();
    }
    cached = getLastRecipeCache();
    if (cached != null) {
      cached.clear();
    }
    cached = getCurrentRecipeCache();
    if (cached != null) {
      cached.clear();
    }
  }
}
