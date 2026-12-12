package mysticmods.roots.api.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.texture.OverlayTexture;

public record PoseStackWrappedVertexConsumer(VertexConsumer delegateConsumer, PoseStack.Pose stack, int light,
                                             boolean addOverlay) implements VertexConsumer {
  public PoseStackWrappedVertexConsumer(VertexConsumer consumer, PoseStack.Pose stack, int light) {
    this(consumer, stack, light, true);
  }

  @Override
  public VertexConsumer addVertex(float x, float y, float z) {
    delegateConsumer.addVertex(stack, x, y, z);
    if (addOverlay) {
      delegateConsumer.setOverlay(OverlayTexture.NO_OVERLAY);
    }
    return this;
  }

  @Override
  public VertexConsumer setColor(int red, int green, int blue, int alpha) {
    delegateConsumer.setColor(red, green, blue, alpha);
    return this;
  }

  @Override
  public VertexConsumer setUv(float u, float v) {
    delegateConsumer.setUv(u, v);
    return this;
  }

  @Override
  public VertexConsumer setUv1(int u, int v) {
    delegateConsumer.setUv1(u, v);
    return this;
  }

  @Override
  public VertexConsumer setUv2(int u, int v) {
    // Don't use the lightmap?
    delegateConsumer.setLight(light);
    return this;
  }

  @Override
  public VertexConsumer setNormal(float normalX, float normalY, float normalZ) {
    delegateConsumer.setNormal(stack, normalX, normalY, normalZ);
    return this;
  }
}
