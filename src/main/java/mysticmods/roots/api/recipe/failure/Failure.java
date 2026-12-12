package mysticmods.roots.api.recipe.failure;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import mysticmods.roots.api.recipe.IRootsRecipe;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record Failure<T, R extends IRootsRecipe<?>>(FailureType<T, R> type, int index) {
  public static final Codec<Failure<?, ?>> CODEC = RecordCodecBuilder.create(instance -> instance.group(FailureType.CODEC.fieldOf("type")
      .forGetter(Failure::type), Codec.INT.fieldOf("index").forGetter(Failure::index)).apply(instance, Failure::new));
  public static final StreamCodec<ByteBuf, Failure<?, ?>> STREAM_CODEC = StreamCodec.composite(
      FailureType.STREAM_CODEC, Failure::type,
      ByteBufCodecs.VAR_INT, Failure::index,
      Failure::new
  );

  public T getCauseOrThrow(R recipe) {
    return type.failureGetter().apply(recipe).get(index);
  }
}
