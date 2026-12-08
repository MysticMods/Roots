package mysticmods.roots.api.recipe.output;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.List;

public interface VariableOutput {
  Codec<VariableOutput> CODEC = RecordCodecBuilder.create(instance -> instance.group(
      ItemStack.STRICT_CODEC.fieldOf("output").forGetter(VariableOutput::output),
      Codec.FLOAT.fieldOf("chance").forGetter(VariableOutput::chance),
      Codec.BOOL.optionalFieldOf("varies", false).forGetter(VariableOutput::varies)
  ).apply(instance, (i, f, v) -> v ? new VaryingChanceOutput(i) : new StaticChanceOutput(i, f)));
  Codec<List<VariableOutput>> LIST_CODEC = CODEC.listOf();
  StreamCodec<RegistryFriendlyByteBuf, VariableOutput> STREAM_CODEC = StreamCodec.composite(
      ItemStack.STREAM_CODEC, VariableOutput::output,
      ByteBufCodecs.FLOAT, VariableOutput::chance,
      ByteBufCodecs.BOOL, VariableOutput::varies,
      (i, f, v) ->
          v ? new VaryingChanceOutput(i) : new StaticChanceOutput(i, f)
  );
  StreamCodec<RegistryFriendlyByteBuf, List<VariableOutput>> LIST_STREAM_CODEC = STREAM_CODEC.apply(ByteBufCodecs.list());

  default ItemStack output() {
    return ItemStack.EMPTY;
  }

  default float chance() {
    return 1f;
  }

  // If true, the chance depends on a separate value
  default boolean varies() {
    return false;
  }

  @Nonnull
  default ItemStack getResult(RandomSource random) {
    if (varies()) {
      return this.output().copy();
    }

    if (random.nextFloat() < this.chance()) {
      return this.output().copy();
    }

    return ItemStack.EMPTY;
  }

  VariableOutput copy ();

  VariableOutput multiply (int amount);

  static List<ItemStack> getOutputs(List<VariableOutput> chanceOptions, RandomSource random) {
    List<ItemStack> result = new ArrayList<>();
    for (VariableOutput output : chanceOptions) {
      ItemStack thisResult = output.getResult(random);
      if (!thisResult.isEmpty()) {
        result.add(thisResult);
      }
    }
    return result;
  }
}
