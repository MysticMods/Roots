package mysticmods.roots.api.recipe.failure;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public record RecipeFailure(RecipeHolder<?> recipe, List<Failure<?, ?>> failures) {
  public static final StreamCodec<RegistryFriendlyByteBuf, RecipeFailure> STREAM_CODEC = StreamCodec.composite(
      RecipeHolder.STREAM_CODEC, RecipeFailure::recipe,
      Failure.STREAM_CODEC.apply(ByteBufCodecs.list()), RecipeFailure::failures,
      RecipeFailure::new);

  public void handle(FailureConsumer consumer, @Nullable Player player, @Nullable Level level, @Nullable BlockPos pos, @Nullable BlockEntity crafter) {
    for (Failure<?, ?> failure : failures) {
      consumer.accept(failure, recipe, player, level, pos, crafter);
    }
  }

  // This is called trying to be pre-emptive. I'll have to change it dramatically the moment I actually start using RecipeFailure.
  @FunctionalInterface
  public interface FailureConsumer {
    void accept(Failure<?, ?> failure, RecipeHolder<?> recipe, @Nullable Player player, Level level, BlockPos pos, @Nullable BlockEntity crafter);
  }
}
