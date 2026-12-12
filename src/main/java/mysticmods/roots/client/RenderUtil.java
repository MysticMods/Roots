package mysticmods.roots.client;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.shaders.Uniform;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import com.mojang.math.MatrixUtil;
import mysticmods.roots.api.Color;
import mysticmods.roots.api.RootsAPI;
import mysticmods.roots.api.client.PoseStackWrappedVertexConsumer;
import mysticmods.roots.api.client.SingleStateBlockGetter;
import mysticmods.roots.api.util.FontUtil;
import mysticmods.roots.mixin.client.accessor.AccessorMixinCompositeRenderType;
import mysticmods.roots.mixin.client.accessor.AccessorMixinCompositeState;
import mysticmods.roots.mixin.client.accessor.AccessorMixinFrustum;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HalfTransparentBlock;
import net.minecraft.world.level.block.StainedGlassPaneBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.ClientHooks;
import net.neoforged.neoforge.client.NeoForgeRenderTypes;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionf;

import javax.annotation.Nullable;
import java.util.*;
import java.util.function.Supplier;

public class RenderUtil {
  private static final RenderType TRANSLUCENT = RenderType.entityTranslucent(TextureAtlas.LOCATION_BLOCKS);
  private static final int[][] BOX_EDGES = {
      {0, 1}, {1, 3}, {3, 2}, {2, 0}, // bottom face: z = 0
      {4, 5}, {5, 7}, {7, 6}, {6, 4}, // top face: z = 1
      {0, 4}, {1, 5}, {3, 7}, {2, 6}  // vertical edges
  };

  public static void renderAABB(PoseStack pPoseStack, MultiBufferSource bufferSource, AABB bounds) {
    renderAABB(pPoseStack, bufferSource, bounds, null, null, null);
  }

  public static void renderAABB(PoseStack pPoseStack, MultiBufferSource bufferSource, BlockPos position) {
    renderAABB(pPoseStack, bufferSource, position, (BlockPos) null, null, null);
  }

  public static void renderAABB(PoseStack pPoseStack, MultiBufferSource bufferSource, AABB bounds, BlockPos position) {
    renderAABB(pPoseStack, bufferSource, bounds, position, null, null);
  }

  public static void renderAABB(PoseStack pPoseStack, MultiBufferSource bufferSource, @NotNull BlockPos position, @Nullable Color color, @Nullable Frustum frustum, @Nullable Camera camera) {
    renderAABB(pPoseStack, bufferSource, position, color, frustum, camera, false);
  }

  public static void renderAABB(PoseStack pPoseStack, MultiBufferSource bufferSource, @NotNull BlockPos position, @Nullable Color color, @Nullable Frustum frustum, @Nullable Camera camera, boolean always) {
    double minX = position.getX();
    double minY = position.getY();
    double minZ = position.getZ();
    double maxX = minX + 1;
    double maxY = minY + 1;
    double maxZ = minZ + 1;

    if (frustum != null && !((AccessorMixinFrustum) frustum).roots_1_21$cubeInFrustum(minX, minY, minZ, maxX, maxY, maxZ)) {
      return;
    }

    pPoseStack.pushPose();

    if (camera != null) {
      Vec3 camPos = camera.getPosition();
      minX -= camPos.x;
      minY -= camPos.y;
      minZ -= camPos.z;
      maxX -= camPos.x;
      maxY -= camPos.y;
      maxZ -= camPos.z;
    }

    VertexConsumer consumer = bufferSource.getBuffer(always ? RootsRenderTypes.ALWAYS_VISIBLE_LINES : RenderType.lines());
    PoseStack.Pose pose = pPoseStack.last();

    for (int[] edge : BOX_EDGES) {
      int a = edge[0];
      int b = edge[1];

      float x1 = ((a & 1) == 0 ? (float) minX : (float) maxX);
      float y1 = ((a & 2) == 0 ? (float) minY : (float) maxY);
      float z1 = ((a & 4) == 0 ? (float) minZ : (float) maxZ);
      float x2 = ((b & 1) == 0 ? (float) minX : (float) maxX);
      float y2 = ((b & 2) == 0 ? (float) minY : (float) maxY);
      float z2 = ((b & 4) == 0 ? (float) minZ : (float) maxZ);

      float dx = x2 - x1;
      float dy = y2 - y1;
      float dz = z2 - z1;

      consumer.addVertex(pose.pose(), x1, y1, z1).setColor(color.ri(), color.gi(), color.bi(), color.ai())
          .setNormal(pose, dx, dy, dz);
      consumer.addVertex(pose.pose(), x2, y2, z2).setColor(color.ri(), color.gi(), color.bi(), color.ai())
          .setNormal(pose, dx, dy, dz);
    }

    pPoseStack.popPose();
  }


  // This doesn't require multiple AABB creations every render frame
  public static void renderAABB(PoseStack pPoseStack, MultiBufferSource bufferSource, @NotNull BlockPos position, @Nullable BlockPos colorPos, @Nullable Frustum frustum, @Nullable Camera camera) {
    Color color = Color.color(colorPos == null ? position : colorPos);
    renderAABB(pPoseStack, bufferSource, position, color, frustum, camera);
  }

  public static void renderAABB(PoseStack pPoseStack, MultiBufferSource bufferSource, AABB bounds, @Nullable BlockPos position, @Nullable Frustum frustum, @Nullable Camera camera) {
    renderAABB(pPoseStack, bufferSource, bounds, position, position, frustum, camera);
  }

  public static void renderAABB(PoseStack pPoseStack, MultiBufferSource bufferSource, AABB bounds, @Nullable BlockPos position, @Nullable BlockPos colorPosition, @Nullable Frustum frustum, @Nullable Camera camera) {
    if (position == null) {
      position = BlockPos.containing(bounds.getCenter());
    }
    Color color = Color.color(colorPosition == null ? position : colorPosition);
    renderAABB(pPoseStack, bufferSource, bounds, null, color, frustum, camera);
  }

  public static void renderAABB(PoseStack pPoseStack, MultiBufferSource bufferSource, AABB bounds, @Nullable Vec3 center, @NotNull Color color, @Nullable Frustum frustum, @Nullable Camera camera) {
    renderAABB(pPoseStack, bufferSource, bounds, center, color, frustum, camera, false);
  }

  public static void renderAABB(PoseStack pPoseStack, MultiBufferSource bufferSource, AABB bounds, @Nullable Vec3 center, @NotNull Color color, @Nullable Frustum frustum, @Nullable Camera camera, boolean always) {
    if (center != null) {
      bounds = bounds.move(center);
    }

    if (frustum != null && !frustum.isVisible(bounds)) {
      return;
    }

    pPoseStack.pushPose();

    double offsetX = 0, offsetY = 0, offsetZ = 0;
    if (camera != null) {
      Vec3 camPos = camera.getPosition();
      offsetX = -camPos.x;
      offsetY = -camPos.y;
      offsetZ = -camPos.z;
    }

    double minX = bounds.minX + offsetX;
    double minY = bounds.minY + offsetY;
    double minZ = bounds.minZ + offsetZ;
    double maxX = bounds.maxX + offsetX;
    double maxY = bounds.maxY + offsetY;
    double maxZ = bounds.maxZ + offsetZ;

    VertexConsumer consumer = bufferSource.getBuffer(always ? RootsRenderTypes.ALWAYS_VISIBLE_LINES : RenderType.lines());
    PoseStack.Pose pose = pPoseStack.last();

    for (int[] edge : BOX_EDGES) {
      int a = edge[0];
      int b = edge[1];

      float x1 = ((a & 1) == 0 ? (float) minX : (float) maxX);
      float y1 = ((a & 2) == 0 ? (float) minY : (float) maxY);
      float z1 = ((a & 4) == 0 ? (float) minZ : (float) maxZ);
      float x2 = ((b & 1) == 0 ? (float) minX : (float) maxX);
      float y2 = ((b & 2) == 0 ? (float) minY : (float) maxY);
      float z2 = ((b & 4) == 0 ? (float) minZ : (float) maxZ);

      float dx = x2 - x1;
      float dy = y2 - y1;
      float dz = z2 - z1;

      consumer.addVertex(pose.pose(), x1, y1, z1).setColor(color.ri(), color.gi(), color.bi(), color.ai())
          .setNormal(pose, dx, dy, dz);
      consumer.addVertex(pose.pose(), x2, y2, z2).setColor(color.ri(), color.gi(), color.bi(), color.ai())
          .setNormal(pose, dx, dy, dz);
    }

    pPoseStack.popPose();
  }

  // TODO: Improve batching: just like JEI, render all of these in two passes, one for flat gui lighting and the other for gui3d lighting.
  // TODO: Overhaul all of this; where is the guiGraphics gooey goodness?
  public static void renderItemAsIcon(GuiGraphics graphics, ItemStack stack, PoseStack poseStack, int pX, int pY, int size,
                                      boolean transparent) {
    if (stack.isEmpty()) {
      RootsAPI.LOG.info("Attempted to render empty item stack {}", stack);
    }
    Minecraft instance = Minecraft.getInstance();
    ItemRenderer itemRenderer = instance.getItemRenderer();
    BakedModel itemBakedModel = itemRenderer.getModel(stack, null, null, 0);
    poseStack.pushPose();
    poseStack.translate(pX + 8, pY + 8, 100);
    poseStack.scale(size, -size, size);
    MultiBufferSource.BufferSource bufferSource = instance.renderBuffers().bufferSource();
    boolean flag = !itemBakedModel.usesBlockLight();
    if (flag) {
      Lighting.setupForFlatItems();
    } else {
      Lighting.setupFor3DItems();
    }
    if (transparent) {
      itemRenderer.render(stack, ItemDisplayContext.GUI, false, poseStack, transparentBuffer(bufferSource), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, itemBakedModel);
    } else {
      itemRenderer.render(stack, ItemDisplayContext.GUI, false, poseStack, bufferSource, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, itemBakedModel);
    }
    graphics.flush();
    bufferSource.endBatch();
    if (flag) {
      Lighting.setupFor3DItems();
    } else {
      Lighting.setupForFlatItems();
    }

    poseStack.popPose();
  }

  // Only used for rendering icons (re #1289)
  // TODO: Shouldn't this use `type` instead of `translucent`?
  private static MultiBufferSource transparentBuffer(MultiBufferSource.BufferSource bufferSource) {
    return (type) -> new TintWrappedVertexConsumer(bufferSource.getBuffer(TRANSLUCENT), 1.0f, 1.0f, 1.0f, 0.25f);
  }

  public static void renderBlock(GuiGraphics guiGraphics, BlockState block, float x, float y, float z, float rotate,
                                 float scale) {
    Minecraft mc = Minecraft.getInstance();
    BlockRenderDispatcher dispatcher = mc.getBlockRenderer();
    PoseStack pose = guiGraphics.pose();
    MultiBufferSource.BufferSource bufferSource = guiGraphics.bufferSource();

    pose.pushPose();
    pose.translate(x, y, z);
    pose.scale(-scale, -scale, -scale);
    pose.translate(-0.5F, -0.5F, 0);
    pose.mulPose(Axis.XP.rotationDegrees(-30F));
    pose.translate(0.5F, 0, -0.5F);
    pose.mulPose(Axis.YP.rotationDegrees(rotate));
    pose.translate(-0.5F, 0, -0.5F); // = your (-0.5, 0, 0.5) + (0, 0, -1)

    dispatcher.renderSingleBlock(block, pose, bufferSource, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
        ModelData.EMPTY, null);

    FluidState fluid = block.getFluidState();
    if (!fluid.isEmpty()) {
      VertexConsumer vc = new PoseStackWrappedVertexConsumer(
          bufferSource.getBuffer(Sheets.translucentCullBlockSheet()), pose.last(), LightTexture.FULL_BRIGHT);
      dispatcher.renderLiquid(BlockPos.ZERO, new SingleStateBlockGetter(block), vc, block, fluid);
    }

    bufferSource.endBatch();
    pose.popPose();
  }

  private static final Set<EntityType<?>> IGNORED_ENTITIES = new HashSet<>();
  private static final Map<EntityType<?>, Entity> ENTITY_MAP = new HashMap<>();

  public static void clearEntityMap() {
    ENTITY_MAP.clear();
  }

  @Nullable
  public static Entity fetchEntity(EntityType<?> type, @Nullable Level level) {
    if (level != null && !IGNORED_ENTITIES.contains(type)) {
      Entity entity;
      if (type == EntityType.PLAYER) {
        entity = Minecraft.getInstance().player;
      } else {
        entity = ENTITY_MAP.computeIfAbsent(type, t -> {
          Entity created = t.create(level);
          if (created != null) {
            created.setYRot(0.0F);
            created.setYHeadRot(0.0F);
            created.setYBodyRot(0.0F);
            created.hasImpulse = false;
            if (created instanceof Mob mob) {
              mob.setNoAi(true);
            }
          }
          return created;
        });
      }
      return entity;
    }
    return null;
  }

  public static void renderEntity(GuiGraphics graphics, EntityType<?> type, int size) {
    Entity entity = fetchEntity(type, Minecraft.getInstance().level);
    if (entity instanceof LivingEntity living) {
      // scale down large mobs, but don't scale up small ones
      int scale = size / 2;
      float height = entity.getBbHeight();
      float width = entity.getBbWidth();
      if (height > 2.25F || width > 2.25F) {
        scale = (int) (20 / Math.max(height, width));
      }
      // catch exceptions drawing the entity to be safe, any caught exceptions blacklist the entity
      try {
        renderTheEntity(graphics, size / 2, size - 2, scale, living);
      } catch (Exception e) {
        RootsAPI.LOG.error("Error drawing entity " + BuiltInRegistries.ENTITY_TYPE.getKey(type), e);
        IGNORED_ENTITIES.add(type);
        ENTITY_MAP.remove(type);
      }
    }
  }

  //[VanillaCopy] of InventoryScreen.renderEntityInInventory, with added rotations and some other modified values
  private static void renderTheEntity(GuiGraphics graphics, int x, int y, int scale, LivingEntity entity) {
    PoseStack posestack = graphics.pose();
    Quaternionf quaternion = Axis.ZP.rotationDegrees(180.0F);
    Quaternionf quaternion1 = Axis.XP.rotationDegrees(20.0F);
    quaternion.mul(quaternion1);
    float f2 = entity.yBodyRot;
    float f3 = entity.getYRot();
    float f4 = entity.getXRot();
    float f5 = entity.yHeadRotO;
    float f6 = entity.yHeadRot;
    entity.yBodyRot = 0.0F;
    entity.setYRot(0.0F);
    entity.setXRot(0.0F);
    entity.yHeadRot = entity.getYRot();
    entity.yHeadRotO = entity.getYRot();
    posestack.pushPose();
    posestack.translate(x, y, 50.0D);
    applyAdditionalTransforms(entity.getType(), posestack);
    posestack.scale((float) scale, (float) scale, (float) -scale);
    posestack.mulPose(quaternion);
    posestack.mulPose(Axis.XN.rotationDegrees(35.0F));
    posestack.mulPose(Axis.YN.rotationDegrees(145.0F));
    Lighting.setupForEntityInInventory();
    EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
    quaternion1.conjugate();
    dispatcher.overrideCameraOrientation(quaternion1);
    boolean hitboxes = dispatcher.shouldRenderHitBoxes();
    dispatcher.setRenderShadow(false);
    dispatcher.setRenderHitBoxes(false);
    RenderSystem.runAsFancy(() -> dispatcher.render(entity, 0.0D, 0.0D, 0.0D, 0.0F, 0.0F, posestack, graphics.bufferSource(), 15728880));
    graphics.flush();
    dispatcher.setRenderShadow(true);
    dispatcher.setRenderHitBoxes(hitboxes);
    posestack.popPose();
    Lighting.setupFor3DItems();
    entity.yBodyRot = f2;
    entity.setYRot(f3);
    entity.setXRot(f4);
    entity.yHeadRotO = f5;
    entity.yHeadRot = f6;
  }

  //certain entities are a pain. This exists to fix vanilla cases.
  private static void applyAdditionalTransforms(EntityType<?> entity, PoseStack stack) {
    if (entity == EntityType.GHAST) {
      stack.translate(0.0D, -12.5D, 0.0D);
      stack.scale(0.5F, 0.5F, 0.5F);
    }
    if (entity == EntityType.ENDER_DRAGON) stack.translate(0.0D, -4.0D, 0.0D);
    if (entity == EntityType.WITHER) stack.translate(0.0D, 5.0D, 0.0D);
    if (entity == EntityType.SQUID || entity == EntityType.GLOW_SQUID) stack.translate(0.0D, -3.0D, 0.0D);
    if (entity == EntityType.ELDER_GUARDIAN) stack.scale(0.6F, 0.6F, 0.6F);
  }

  public static List<Component> getMobTooltip(EntityType<?> type) {
    List<Component> components = new ArrayList<>();
    components.add(type.getDescription());
    if (Minecraft.getInstance().options.advancedItemTooltips) {
      components.add(Component.literal(BuiltInRegistries.ENTITY_TYPE.getKey(type).toString())
          .withStyle(ChatFormatting.DARK_GRAY));
    }
    return components;
  }

  private static final ModelResourceLocation TRIDENT_MODEL = ModelResourceLocation.inventory(ResourceLocation.withDefaultNamespace("trident"));
  private static final ModelResourceLocation SPYGLASS_MODEL = ModelResourceLocation.inventory(ResourceLocation.withDefaultNamespace("spyglass"));

  public static void renderItemDissolve(ItemRenderer itemRenderer, ItemStack itemStack, ItemDisplayContext displayContext, boolean leftHand, PoseStack poseStack, MultiBufferSource bufferSource, int combinedLight, int combinedOverlay, BakedModel p_model, float dissolveProgress) {
    RenderSystem.runAsFancy(() ->
        renderItemDissolveInternal(itemRenderer, itemStack, displayContext, leftHand, poseStack, bufferSource, combinedLight, combinedOverlay, p_model, dissolveProgress)
    );
  }

  private static final Set<RenderType> EQUAL_RENDER_TYPES = new HashSet<>();
  private static final Set<RenderType> OTHER_RENDER_TYPES = new HashSet<>();

  public static boolean isEqualRenderType(RenderType type) {
    if (EQUAL_RENDER_TYPES.contains(type)) {
      return true;
    }
    if (OTHER_RENDER_TYPES.contains(type)) {
      return false;
    }
    boolean equal = ((AccessorMixinCompositeState) (Object) ((AccessorMixinCompositeRenderType) type).rootsGetState()).roots$GetDepthTestState()
        .equals(RenderType.EQUAL_DEPTH_TEST);
    if (equal) {
      EQUAL_RENDER_TYPES.add(type);
    } else {
      OTHER_RENDER_TYPES.add(type);
    }
    return equal;
  }

  private static final Map<RenderType, RenderTypeInformation> RENDER_TYPE_INFO_CACHE = Util.make(new HashMap<>(), map -> {
    map.put(Sheets.cutoutBlockSheet(), new RenderTypeInformation(RootsRenderTypes.BLOCK_SHEET_ENTITY_CUTOUT_DISSOLVE, RootsShaders::getRenderTypeEntityCutoutDissolveShader));
    map.put(Sheets.solidBlockSheet(), new RenderTypeInformation(RootsRenderTypes.BLOCK_SHEET_ENTITY_SOLID_DISSOLVE, RootsShaders::getRenderTypeEntitySolidDissolveShader));
    map.put(Sheets.bedSheet(), new RenderTypeInformation(RootsRenderTypes.BED_SHEET_DISSOLVE, RootsShaders::getRenderTypeEntitySolidDissolveShader));
    map.put(Sheets.chestSheet(), new RenderTypeInformation(RootsRenderTypes.CHEST_SHEET_ENTITY_CUTOUT_DISSOLVE, RootsShaders::getRenderTypeEntityCutoutDissolveShader));
    map.put(Sheets.translucentItemSheet(), new RenderTypeInformation(RootsRenderTypes.ITEM_ENTITY_TRANSLUCENT_CULL_DISSOLVE, RootsShaders::getRenderTypeEntityTranslucentCullDissolveShader));
    map.put(Sheets.translucentCullBlockSheet(), new RenderTypeInformation(RootsRenderTypes.ENTITY_TRANSLUCENT_CULL_DISSOLVE, RootsShaders::getRenderTypeEntityTranslucentCullDissolveShader));
    map.put(Sheets.bannerSheet(), new RenderTypeInformation(RootsRenderTypes.BANNER_SHEET_DISSOLVE, RootsShaders::getRenderTypeEntityNoOutlineDissolveShader));
    map.put(Sheets.shieldSheet(), new RenderTypeInformation(RootsRenderTypes.SHIELD_SHEET_DISSOLVE, RootsShaders::getRenderTypeEntityNoOutlineDissolveShader));
    map.put(Sheets.shulkerBoxSheet(), new RenderTypeInformation(RootsRenderTypes.SHULKER_SHEET_DISSOLVE, RootsShaders::getRenderTypeEntityCutoutNoCullDissolveShader));
    map.put(Sheets.signSheet(), new RenderTypeInformation(RootsRenderTypes.SIGN_SHEET_DISSOLVE, RootsShaders::getRenderTypeEntityCutoutNoCullDissolveShader));
    map.put(Sheets.hangingSignSheet(), new RenderTypeInformation(RootsRenderTypes.SIGN_SHEET_DISSOLVE, RootsShaders::getRenderTypeEntityCutoutNoCullDissolveShader));
    map.put(NeoForgeRenderTypes.ITEM_LAYERED_SOLID.get(), new RenderTypeInformation(RootsRenderTypes.BLOCK_SHEET_ENTITY_SOLID_DISSOLVE, RootsShaders::getRenderTypeEntitySolidDissolveShader));
    map.put(NeoForgeRenderTypes.ITEM_LAYERED_CUTOUT.get(), new RenderTypeInformation(RootsRenderTypes.BLOCK_SHEET_ENTITY_CUTOUT_DISSOLVE, RootsShaders::getRenderTypeEntityCutoutDissolveShader));
    map.put(NeoForgeRenderTypes.ITEM_LAYERED_TRANSLUCENT.get(), new RenderTypeInformation(RootsRenderTypes.ENTITY_TRANSLUCENT_DISSOLVE, RootsShaders::getRenderTypeEntityTranslucentDissolveShader));
  });
  // TODO: Clear this on reload
  private static final Set<BakedModel> DISSOLVE_FALLBACK_MODELS = new HashSet<>();

  public static boolean isCompatibleRenderType(RenderType type) {
    if (RENDER_TYPE_INFO_CACHE.containsKey(type)) {
      return true;
    }
    if (type.mode() != VertexFormat.Mode.QUADS) {
      return false;
    }
    RenderType.CompositeState state = ((AccessorMixinCompositeRenderType) type).rootsGetState();
    if (((AccessorMixinCompositeState) (Object) state).roots$GetTextureState() instanceof RenderStateShard.MultiTextureStateShard) {
      return false;
    }

    // There will be other considerations
    return true;
  }

  // Re: #1289 this is never actually called at the minute
  private static void renderItemDissolveInternal(ItemRenderer itemRenderer, ItemStack itemStack, ItemDisplayContext displayContext, boolean isLeftHand, PoseStack poseStack, MultiBufferSource bufferSource, int combinedLight, int combinedOverlay, BakedModel bakedModel, float dissolveProgress) {
    if (itemStack.isEmpty()) {
      return;
    }
    if (!(bufferSource instanceof MultiBufferSource.BufferSource bufferSource2)) {
      // Fallback
      RootsAPI.LOG.error("BufferSource must be a BufferSource, got: {}, falling back on default item renderer.", bufferSource.getClass());
      itemRenderer.render(itemStack, displayContext, isLeftHand, poseStack, bufferSource, combinedLight, combinedOverlay, bakedModel);
      return;
    }

    poseStack.pushPose();
    boolean nonInvOrHand = displayContext == ItemDisplayContext.GUI || displayContext == ItemDisplayContext.GROUND || displayContext == ItemDisplayContext.FIXED;
    if (nonInvOrHand) {
      // Adjust model based on ItemRenderer::render
      if (itemStack.is(Items.TRIDENT)) {
        bakedModel = itemRenderer.getItemModelShaper().getModelManager().getModel(TRIDENT_MODEL);
      } else if (itemStack.is(Items.SPYGLASS)) {
        bakedModel = itemRenderer.getItemModelShaper().getModelManager().getModel(SPYGLASS_MODEL);
      }
    }

    bakedModel = ClientHooks.handleCameraTransforms(poseStack, bakedModel, displayContext, isLeftHand);
    poseStack.translate(-0.5F, -0.5F, -0.5F);
    //
    if (!bakedModel.isCustomRenderer() && (!itemStack.is(Items.TRIDENT) || nonInvOrHand)) {
      boolean fabulous;
      if (displayContext != ItemDisplayContext.GUI && !displayContext.firstPerson() && itemStack.getItem() instanceof BlockItem blockitem) {
        Block block = blockitem.getBlock();
        fabulous = !(block instanceof HalfTransparentBlock) && !(block instanceof StainedGlassPaneBlock);
      } else {
        fabulous = true;
      }

      // "Fabulous" seems weird here
      List<BakedModel> renderPasses = bakedModel.getRenderPasses(itemStack, fabulous);

      boolean dissolveFallback = DISSOLVE_FALLBACK_MODELS.contains(bakedModel);

      if (!dissolveFallback) {
        for (BakedModel pass : renderPasses) {
          if (pass.isCustomRenderer()) {
            // Any custom renderer needs to be handled with the wrapped BufferSource
            DISSOLVE_FALLBACK_MODELS.add(bakedModel);
            dissolveFallback = true;
            break;
          }
        }

        if (!dissolveFallback) {
          for (BakedModel pass : renderPasses) {
            List<RenderType> rendertypes = pass.getRenderTypes(itemStack, fabulous);
            for (RenderType type : rendertypes) {
              if (!isEqualRenderType(type) && !RENDER_TYPE_INFO_CACHE.containsKey(type)) {
                dissolveFallback = true;
                DISSOLVE_FALLBACK_MODELS.add(bakedModel);
                break;
              }
            }
            if (dissolveFallback) {
              break;
            }
            for (RenderType passType : rendertypes) {
              RenderType type;
              VertexConsumer vertexconsumer;
              if (!isEqualRenderType(passType)) {
                RenderTypeInformation info = RENDER_TYPE_INFO_CACHE.get(passType);
                ShaderInstance shader = info.shader.get();
                type = info.newType();

                Uniform uniform = shader.getUniform("DissolveThreshold");
                if (uniform != null) {
                  uniform.set(dissolveProgress);
                }
                shader.setSampler("NoiseTexture", Minecraft.getInstance().getTextureManager()
                    .getTexture(RootsRenderTypes.ITEM_DISSOLVE_TEXTURE));
                shader.apply();
              } else {
                type = passType;
              }

              // Handle animation, glint
              if (hasAnimatedTexture(itemStack) && itemStack.hasFoil()) {
                PoseStack.Pose posestack$pose = poseStack.last().copy();
                if (displayContext == ItemDisplayContext.GUI) {
                  MatrixUtil.mulComponentWise(posestack$pose.pose(), 0.5F);
                } else if (displayContext.firstPerson()) {
                  MatrixUtil.mulComponentWise(posestack$pose.pose(), 0.75F);
                }

                vertexconsumer = ItemRenderer.getCompassFoilBuffer(bufferSource2, type, posestack$pose);
              } else if (fabulous) {
                vertexconsumer = ItemRenderer.getFoilBufferDirect(bufferSource2, type, true, itemStack.hasFoil());
              } else {
                vertexconsumer = ItemRenderer.getFoilBuffer(bufferSource2, type, true, itemStack.hasFoil());
              }

              itemRenderer.renderModelLists(pass, itemStack, combinedLight, combinedOverlay, poseStack, vertexconsumer);
              bufferSource2.endLastBatch();
            }
          }
        }
      }

      if (dissolveFallback) {
        ShaderInstance dissolveShader = RootsShaders.getDissolveShader();
        Uniform uniform = dissolveShader.getUniform("DissolveThreshold");
        if (uniform != null) {
          uniform.set(dissolveProgress);
        }

        for (var model : bakedModel.getRenderPasses(itemStack, fabulous)) {
          VertexConsumer vertexconsumer2 = bufferSource2.getBuffer(RootsRenderTypes.DISSOLVE);
          itemRenderer.renderModelLists(model, itemStack, combinedLight, combinedOverlay, poseStack, vertexconsumer2);
          bufferSource2.endBatch(RootsRenderTypes.DISSOLVE);
        }

        MultiBufferSource bufferSource3 = new DepthWrappedMultiBufferSource(bufferSource2);

        for (var model : bakedModel.getRenderPasses(itemStack, fabulous)) {
          for (var rendertype1 : model.getRenderTypes(itemStack, fabulous)) {
            VertexConsumer vertexconsumer;
            if (hasAnimatedTexture(itemStack) && itemStack.hasFoil()) {
              PoseStack.Pose posestack$pose = poseStack.last().copy();
              if (displayContext == ItemDisplayContext.GUI) {
                MatrixUtil.mulComponentWise(posestack$pose.pose(), 0.5F);
              } else if (displayContext.firstPerson()) {
                MatrixUtil.mulComponentWise(posestack$pose.pose(), 0.75F);
              }

              vertexconsumer = ItemRenderer.getCompassFoilBuffer(bufferSource3, rendertype1, posestack$pose);
            } else if (fabulous) {
              vertexconsumer = ItemRenderer.getFoilBufferDirect(bufferSource3, rendertype1, true, itemStack.hasFoil());
            } else {
              vertexconsumer = ItemRenderer.getFoilBuffer(bufferSource3, rendertype1, true, itemStack.hasFoil());
            }

            itemRenderer.renderModelLists(model, itemStack, combinedLight, combinedOverlay, poseStack, vertexconsumer);
          }
        }
      }
    } else {
      IClientItemExtensions itemExtensions = IClientItemExtensions.of(itemStack);

      ShaderInstance dissolveShader = RootsShaders.getDissolveShader();
      Uniform uniform = dissolveShader.getUniform("DissolveThreshold");
      if (uniform != null) {
        uniform.set(dissolveProgress);
      }

      DissolveBufferSource dissolve = new DissolveBufferSource(bufferSource2);
      itemExtensions.getCustomRenderer()
          .renderByItem(itemStack, displayContext, poseStack, dissolve, combinedLight, combinedOverlay);
      for (RenderType type : dissolve.getUsedRenderTypes()) {
        bufferSource2.endBatch(type);
      }

      MultiBufferSource bufferSource3 = new DepthWrappedMultiBufferSource(bufferSource2);
      itemExtensions.getCustomRenderer()
          .renderByItem(itemStack, displayContext, poseStack, bufferSource3, combinedLight, combinedOverlay);
    }

    poseStack.popPose();
  }

  private static boolean hasAnimatedTexture(ItemStack stack) {
    return stack.is(ItemTags.COMPASSES) || stack.is(Items.CLOCK);
  }

  public static void renderItemDecorationsInMini(GuiGraphics graphics, Font font, ItemStack stack, int x, int y, int customValue) {
    renderItemDecorationsInMini(graphics, font, stack, x, y, customValue, false);
  }

  public static void renderItemDecorationsInMini(GuiGraphics graphics, Font font, ItemStack stack, int x, int y, int customValue, boolean doColour) {
    renderItemDecorationsInMini(graphics, font, stack, x, y, FontUtil.outlineLiteral(customValue).withStyle(s -> {
      if (doColour) {
        s = s.withColor(customValue < 0 ? TextColor.fromRgb(16733525) : TextColor.fromRgb(16777215));
      }
      return s;
    }));
  }

  public static void renderItemDecorationsInMini(GuiGraphics graphics, Font font, ItemStack stack, int x, int y, Component textComp) {
    if (!stack.isEmpty()) {
      Minecraft mc = Minecraft.getInstance();
      graphics.pose().pushPose();
      graphics.pose().translate(0.0F, 0.0F, 200.0F);
      graphics.drawString(font, textComp, x + 17 - font.width(textComp), y + 6 + 4, 16777215, false);

      if (stack.isBarVisible()) {
        int l = stack.getBarWidth();
        int i = stack.getBarColor();
        int j = x + 2;
        int k = y + 13;
        graphics.fill(RenderType.guiOverlay(), j, k, j + 13, k + 2, -16777216);
        graphics.fill(RenderType.guiOverlay(), j, k, j + l, k + 1, i | 0xFF000000);
      }

      LocalPlayer localplayer = mc.player;
      float f = localplayer == null
          ? 0.0F
          : localplayer.getCooldowns()
          .getCooldownPercent(stack.getItem(), mc.getTimer().getGameTimeDeltaPartialTick(true));
      if (f > 0.0F) {
        int i1 = y + Mth.floor(16.0F * (1.0F - f));
        int j1 = i1 + Mth.ceil(16.0F * f);
        graphics.fill(RenderType.guiOverlay(), x, i1, x + 16, j1, Integer.MAX_VALUE);
      }

      graphics.pose().popPose();
      net.neoforged.neoforge.client.ItemDecoratorHandler.of(stack).render(graphics, font, stack, x, y);
    }
  }

  private record RenderTypeInformation(RenderType newType, Supplier<ShaderInstance> shader) {
  }


}