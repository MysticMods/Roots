package mysticmods.roots.api.recipe.cache;

import mysticmods.roots.api.recipe.IRootsRecipe;
import mysticmods.roots.api.recipe.type.ResolvingRecipeType;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

public class RecipeCache<V, R extends RecipeInput, T extends Recipe<R> & IRootsRecipe<R>> {
  @Nullable
  private RecipeHolder<T> holder;
  @Nullable
  private ResourceLocation cachedId;
  private final Supplier<R> craftingSupplier;
  private final ResolvingRecipeType<V, R, T> resolver;
  private final String name;
  private Runnable callback;

  public RecipeCache(String name, ResolvingRecipeType<V, R, T> resolver, Supplier<R> craftingSupplier) {
    this.name = name;
    this.resolver = resolver;
    this.craftingSupplier = craftingSupplier;
  }

  public void setRecipe(RecipeHolder<T> recipe) {
    this.holder = recipe;
    this.cachedId = null;
  }

  public void setCallback (Runnable runnable) {
    this.callback = runnable;
  }

  @Nullable
  public Runnable getCallback () {
    return this.callback;
  }

  @Nullable
  public RecipeHolder<T> getRecipeHolder() {
    return this.holder;
  }

  // Doesn't handle invalid recipe
  public RecipeHolder<T> getRecipeHolderOrThrow() {
    if (this.holder == null) {
      throw new IllegalStateException();
    }

    return this.holder;
  }

  // ???
  public boolean isEmpty() {
    return this.holder == null;
  }

  public boolean hasRecipe() {
    return !isEmpty();
  }

  public T getRecipeOrThrow() {
    return getRecipeHolderOrThrow().value();
  }

  @Nullable
  public T getRecipe() {
    var holder = getRecipeHolder();
    if (holder == null) {
      return null;
    }

    return holder.value();
  }

  public void loadAdditional(CompoundTag pTag, HolderLookup.Provider provider) {
    this.cachedId = null;
    this.holder = null;
    if (pTag.contains(this.name)) {
      this.cachedId = ResourceLocation.parse(pTag.getString(this.name));
    }
  }

  public void saveAdditional(CompoundTag pTag, HolderLookup.Provider provider) {
    if (pTag.contains(this.name)) {
      throw new IllegalStateException("CompoundTag '" + pTag + "' already contains RecipeCache named '" + this.name + "'!");
    }

    if (this.hasRecipe()) {
      pTag.putString(this.name, this.getRecipeHolderOrThrow().id().toString());
    }
  }

  public boolean validate(Level level) {
    if (this.cachedId != null) {
      this.holder = resolver.getRecipe(level, this.cachedId);

      if (this.holder != null) {
        this.cachedId = null;
      }

      return this.holder != null;
    }

    return false;
  }

  public void clear() {
    this.holder = null;
    this.cachedId = null;

    if (this.getCallback() != null) {
      this.getCallback().run();
    }
  }

  public boolean matches(R playerlessCrafting, Level level) {
    if (isEmpty()) {
      return false;
    }

    return getRecipeOrThrow().matches(playerlessCrafting, level);
  }

  public void promoteFrom(@NotNull RecipeCache<V, R, T> lastRecipe) {
    if (lastRecipe.isEmpty()) {
      return;
    }

    this.cachedId = null;
    this.holder = lastRecipe.getRecipeHolderOrThrow();
  }

  public boolean search(Level level) {
    var result = resolver.findRecipe(craftingSupplier.get(), level);
    if (result != null) {
      this.holder = result;
      this.cachedId = null;
    }
    return result != null;
  }

  public boolean is(RecipeCache<V, R, T> lastRecipe) {
    return this.cachedId != null && this.cachedId.equals(lastRecipe.cachedId) || this.holder != null && this.holder.equals(lastRecipe.holder);
  }
}
