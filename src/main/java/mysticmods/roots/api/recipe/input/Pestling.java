package mysticmods.roots.api.recipe.input;

import com.mojang.serialization.Codec;
import mysticmods.roots.api.util.FontUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public record Pestling(int tries) {
  public static final Codec<Pestling> CODEC = Codec.INT.xmap(Pestling::new, Pestling::tries);

  public MutableComponent asNumber() {
    return FontUtil.outlineLiteral(tries);
  }

  public Component asComponent() {
    return Component.translatable("roots.text.pestling", String.valueOf(tries));
  }

  public Component asTooltip() {
    return Component.translatable("roots.text.pestling.description", String.valueOf(tries));
  }

  public Pestling copy() {
    return new Pestling(tries);
  }

  public Pestling multiply(int amount) {
    return new Pestling(tries * amount);
  }
}
