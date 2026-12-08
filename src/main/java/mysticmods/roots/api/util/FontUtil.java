package mysticmods.roots.api.util;

import mysticmods.roots.api.RootsAPI;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public class FontUtil {
  public static MutableComponent outlineLiteral(int value) {
    return Component.literal(String.join("\uf801", String.valueOf(value)
        .split(""))).withStyle(style -> style.withFont(RootsAPI.MINI_OUTLINE_FONT));
  }
}
