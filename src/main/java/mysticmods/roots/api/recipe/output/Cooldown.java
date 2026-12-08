package mysticmods.roots.api.recipe.output;

import com.mojang.serialization.Codec;
import mysticmods.roots.api.util.FontUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

// This is a variable output for reasons, TODO
public record Cooldown(int ticks) implements VariableOutput {
  public static final Codec<Cooldown> CODEC = Codec.INT.xmap(Cooldown::new, Cooldown::ticks);

  public MutableComponent asNumber() {
    return FontUtil.outlineLiteral(ticks / 20);
  }

  public Component asComponent () {
    return Component.translatable("roots.text.cooldown", String.valueOf(ticks / 20));
  }

  public Component asTooltip () {
    return Component.translatable("roots.text.cooldown.description", String.valueOf(ticks / 20));
  }

  @Override
  public VariableOutput copy() {
    return new Cooldown(ticks);
  }

  @Override
  public VariableOutput multiply(int amount) {
    return new Cooldown(ticks * amount);
  }
}
