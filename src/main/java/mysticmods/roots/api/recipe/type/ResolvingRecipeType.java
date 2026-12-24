package mysticmods.roots.api.recipe.type;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import mysticmods.roots.api.RootsAPI;
import mysticmods.roots.api.recipe.IRootsRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.RandomSource;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.*;
import java.util.function.Function;
import java.util.function.Supplier;

public class ResolvingRecipeType<V, C extends RecipeInput, T extends Recipe<C> & IRootsRecipe<C>> extends SimpleJsonResourceReloadListener {
  protected static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
  protected final Supplier<RecipeType<T>> type;
  protected List<RecipeHolder<T>> cache = null;
  protected final Comparator<? super RecipeHolder<T>> comparator;
  protected final Function<T, @org.jetbrains.annotations.Nullable V> resolver;
  private RecipeHolder<T> lastRecipe = null;

  public ResolvingRecipeType(Supplier<RecipeType<T>> type, Comparator<? super RecipeHolder<T>> comparator, Function<T, @org.jetbrains.annotations.Nullable V> resolver) {
    super(GSON, "recipes");
    this.type = type;
    this.comparator = comparator;
    this.resolver = resolver;
  }

  protected List<RecipeHolder<T>> getRecipesList(Level level) {
    RecipeManager manager = level.getRecipeManager();
    List<RecipeHolder<T>> val = new ArrayList<>(manager.getAllRecipesFor(type.get()));
    val.sort(comparator);
    return val;
  }

  public List<RecipeHolder<T>> getRecipes(Level level) {
    if (cache == null) {
      cache = getRecipesList(level);
    }
    if (cache != null) {
      return cache;
    } else {
      return Collections.emptyList();
    }
  }

  @Nullable
  public RecipeHolder<T> getRecipe(Level level, ResourceLocation location) {
    RecipeManager manager = level.getRecipeManager();
    // INCORRECT: It can be null
    //noinspection ConstantValue
    if (manager == null) {
      RootsAPI.LOG.error("Unable to locate recipe {}, as the recipe manager is null.", location);
      return null;
    }
    //noinspection unchecked
    return (RecipeHolder<T>) manager.byKey(location).orElse(null);
  }

  @Nullable
  public RecipeHolder<T> getRandomRecipe (Level level, RandomSource random) {
    List<RecipeHolder<T>> recipes = getRecipes(level);
    if (recipes.isEmpty()) {
      return null;
    }

    return recipes.get(random.nextInt(recipes.size()));
  }

  @Override
  protected void apply(Map<ResourceLocation, JsonElement> pObject, ResourceManager pResourceManager, ProfilerFiller pProfiler) {
    reset();
  }

  public void reset() {
    cache = null;
    lastRecipe = null;
  }

  public List<RecipeHolder<T>> getPartialMatches(C inventory, Level level) {
    List<RecipeHolder<T>> matches = new ArrayList<>();
    for (RecipeHolder<T> recipe : getRecipes(level)) {
      if (recipe.value().partiallyMatches(inventory, level)) {
        matches.add(recipe);
      }
    }
    return matches;
  }

  @Nullable
  public RecipeHolder<T> findRecipe(C inventory, Level level) {
    if (lastRecipe != null && !lastRecipe.value().isDynamic() && lastRecipe.value()
        .getPriority() >= 0 && lastRecipe.value().matches(inventory, level)) {
      return lastRecipe;
    }
    for (RecipeHolder<T> recipe : getRecipes(level)) {
      if (recipe.value().matches(inventory, level)) {
        lastRecipe = recipe;
        return recipe;
      }
    }

    return null;
  }

  @Nullable
  public RecipeHolder<T> findRecipe(Level level, V output) {
    if (resolver == null) {
      return null;
    }

    if (lastRecipe != null) {
      V lastValue = resolver.apply(lastRecipe.value());
      if (lastValue != null && lastValue.equals(output)) {
        return lastRecipe;
      }
    }

    for (RecipeHolder<T> recipe : getRecipes(level)) {
      V value = resolver.apply(recipe.value());
      if (value != null && value.equals(output)) {
        lastRecipe = recipe;
        return recipe;
      }
    }

    return null;
  }
}
