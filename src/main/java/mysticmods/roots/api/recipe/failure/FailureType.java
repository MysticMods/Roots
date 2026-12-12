package mysticmods.roots.api.recipe.failure;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import mysticmods.roots.api.ExtraStreamCodecs;
import mysticmods.roots.api.RootsAPI;
import mysticmods.roots.api.condition.ICondition;
import mysticmods.roots.api.grove.power.consumer.PowerCollection;
import mysticmods.roots.api.recipe.IRootsRecipe;
import net.minecraft.core.Holder;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public record FailureType<T, R extends IRootsRecipe<?>>(ResourceLocation id,
                                                        Function<R, List<T>> failureGetter) {
  private static final Map<ResourceLocation, FailureType<?, ?>> FAILURE_TYPES = new HashMap<>();

  public static final Codec<FailureType<?, ?>> CODEC = ExtraStreamCodecs.rlResolver(FailureType::id, FAILURE_TYPES::get);
  public static final StreamCodec<ByteBuf, FailureType<?, ?>> STREAM_CODEC = ResourceLocation.STREAM_CODEC.map(FAILURE_TYPES::get, FailureType::id);

  public static final FailureType<Ingredient, IRootsRecipe<?>> INGREDIENT = register(RootsAPI.rl("ingredient"), IRootsRecipe::getIngredients);
  public static final FailureType<Holder<ICondition>, IRootsRecipe<?>> CONDITION = register(RootsAPI.rl("condition"), IRootsRecipe::getConditions);
  public static final FailureType<PowerCollection, IRootsRecipe<?>> POWER = register(RootsAPI.rl("power"), single(IRootsRecipe::getPowerRequirements));
  public static final FailureType<Integer, IRootsRecipe<?>> COOLDOWN = register(RootsAPI.rl("cooldown"), single(IRootsRecipe::getCooldown));

  public FailureType(ResourceLocation id, Function<R, List<T>> failureGetter) {
    this.id = id;
    this.failureGetter = failureGetter;
  }

  public static <T, R extends IRootsRecipe<?>> Function<R, List<T>> single(Function<R, T> singleFunction) {
    return r -> List.of(singleFunction.apply(r));
  }

  public static <T, R extends IRootsRecipe<?>> FailureType<T, R> register(ResourceLocation id, Function<R, List<T>> failureGetter) {
    //noinspection unchecked
    return (FailureType<T, R>) FAILURE_TYPES.putIfAbsent(id, new FailureType<>(id, failureGetter));
  }

  public static <T, R extends IRootsRecipe<?>> FailureType<T, R> get(ResourceLocation id) {
    //noinspection unchecked
    return (FailureType<T, R>) FAILURE_TYPES.get(id);
  }
}
