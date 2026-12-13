package mysticmods.roots.recipe.mortar;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import mysticmods.roots.api.attachment.Unlock;
import mysticmods.roots.api.recipe.BaseRecipeData;
import mysticmods.roots.api.recipe.RootsTileRecipe;
import mysticmods.roots.api.reference.Identifiers;
import mysticmods.roots.api.spell.Spell;
import mysticmods.roots.blockentity.MortarBlockEntity;
import mysticmods.roots.init.ModRecipes;
import mysticmods.roots.init.ModSerializers;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

import java.util.List;

public class MortarRecipe extends RootsTileRecipe<MortarInventory, MortarBlockEntity, MortarCrafting> {
  public static MapCodec<MortarRecipe> CODEC = RecordCodecBuilder.mapCodec((instance) -> instance.group(
      BaseRecipeData.CODEC.fieldOf("data").forGetter(o -> o.data),
      Codec.INT.fieldOf("actions").forGetter(o -> o.actions)
  ).apply(instance, MortarRecipe::new));
  public static StreamCodec<RegistryFriendlyByteBuf, MortarRecipe> STREAM_CODEC = StreamCodec.composite(
      BaseRecipeData.STREAM_CODEC, o -> o.data,
      ByteBufCodecs.VAR_INT, o -> o.actions,
      MortarRecipe::new
  );

  private final int actions;

  public MortarRecipe(BaseRecipeData data, int actions) {
    super(data);
    this.actions = actions;
  }

  @Override
  public int getActionCount() {
    return actions;
  }

  public Either<ItemStack, Spell> getOutputItemOrSpell(HolderLookup.Provider provider) {
    if (!getUnlocks().isEmpty() && getUnlocks().getFirst() instanceof Unlock.SpellUnlock(Holder<Spell> value)) {
      return Either.right(value.value());
    } else {
      return Either.left(getResultItem(provider));
    }
  }

  @Override
  public RecipeSerializer<?> getSerializer() {
    return ModSerializers.MORTAR.get();
  }

  @Override
  public RecipeType<?> getType() {
    return ModRecipes.MORTAR.get();
  }

  @Override
  public String getGroup() {
    return Identifiers.MORTAR_RECIPE_GROUP;
  }

  @Override
  public List<ItemStack> getOtherOutputs() {
    List<ItemStack> others = super.getOtherOutputs();
    if (!getUnlocks().isEmpty()) {
      for (Unlock<?> unlock : getUnlocks()) {
        if (unlock instanceof Unlock.SpellUnlock spellUnlock) {
          others.add(spellUnlock.getIcon());
        } else if (unlock instanceof Unlock.SpellModifierUnlock modifierUnlock) {
          others.add(modifierUnlock.getIcon());
        }
      }
    }
    return others;
  }

  public static class Serializer implements RecipeSerializer<MortarRecipe> {

    @Override
    public MapCodec<MortarRecipe> codec() {
      return CODEC;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, MortarRecipe> streamCodec() {
      return STREAM_CODEC;
    }
  }

  public static class Builder {
    private int actions;

    protected Builder() {
    }

    public Builder actions(int actions) {
      this.actions = actions;
      return this;
    }

    public MortarRecipe build(BaseRecipeData data) {
      return new MortarRecipe(data, actions);
    }

    public MortarRecipe build(BaseRecipeData.Builder data) {
      return build(data.build());
    }

    public static Builder create() {
      return new Builder();
    }
  }
}
