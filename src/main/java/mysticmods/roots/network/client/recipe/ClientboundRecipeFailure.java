package mysticmods.roots.network.client.recipe;

import mysticmods.roots.api.RootsAPI;
import mysticmods.roots.api.network.IRootsPacket;
import mysticmods.roots.api.recipe.failure.RecipeFailure;
import mysticmods.roots.client.RootsClientHooks;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ClientboundRecipeFailure (RecipeFailure failure) implements IRootsPacket {
  public static StreamCodec<RegistryFriendlyByteBuf, ClientboundRecipeFailure> CODEC = RecipeFailure.STREAM_CODEC.map(ClientboundRecipeFailure::new, ClientboundRecipeFailure::failure);
  public static final Type<ClientboundRecipeFailure> TYPE = new Type<>(RootsAPI.rl("clientbound_recipe_failure"));

  @Override
  public void handle(IPayloadContext context) {
    RootsClientHooks.notifyRecipeFailed (failure);
  }

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }
}
