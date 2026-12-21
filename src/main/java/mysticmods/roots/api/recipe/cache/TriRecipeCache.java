package mysticmods.roots.api.recipe.cache;

import mysticmods.roots.api.recipe.IRootsRecipe;
import mysticmods.roots.api.recipe.type.ResolvingRecipeType;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.function.Supplier;

public class TriRecipeCache<V, R extends RecipeInput, T extends Recipe<R> & IRootsRecipe<R>> extends BiRecipeCache<V, R, T> {
  protected final RecipeCache<V, R, T> currentRecipe;

  public TriRecipeCache(ResolvingRecipeType<V, R, T> resolver, Supplier<R> craftingSupplier) {
    super(resolver, craftingSupplier);
    this.currentRecipe = new RecipeCache<>("current_recipe", resolver, craftingSupplier);
  }

  @Override
  public boolean checkMatches(Level level, boolean changed) {
    if (currentRecipe.hasRecipe() && !currentRecipe.matches(craftingSupplier.get(), level)) {
      clearCurrentRecipe();
      changed = true;
    }

    return super.checkMatches(level, changed);
  }

  @Override
  public void saveAdditional(CompoundTag pTag, HolderLookup.Provider provider) {
    super.saveAdditional(pTag, provider);
    currentRecipe.saveAdditional(pTag, provider);
  }

  @Override
  public void loadAdditional(CompoundTag pTag, HolderLookup.Provider provider) {
    super.loadAdditional(pTag, provider);
    currentRecipe.loadAdditional(pTag, provider);
  }

  @Override
  public @Nullable RecipeHolder<T> getCurrentRecipeHolder() {
    return currentRecipe.getRecipeHolder();
  }

  @Override
  public void setCurrentRecipe(RecipeHolder<T> recipe) {
    currentRecipe.setRecipe(recipe);
  }

  @Override
  public Collection<RecipeCache<V, R, T>> getCaches() {
    return List.of(lastRecipe, cachedRecipe, currentRecipe);
  }

  @Override
  public void clearCurrentRecipe() {
    currentRecipe.clear();
  }

  @Override
  @NotNull
  public RecipeCache<V, R, T> getCurrentRecipeCache() {
    return currentRecipe;
  }
}
