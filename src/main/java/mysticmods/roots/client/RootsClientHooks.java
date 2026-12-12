package mysticmods.roots.client;

import it.unimi.dsi.fastutil.objects.Object2DoubleMap;
import mysticmods.roots.api.RootsAPI;
import mysticmods.roots.api.attachment.*;
import mysticmods.roots.api.grove.Grove;
import mysticmods.roots.api.herb.Herb;
import mysticmods.roots.api.recipe.failure.RecipeFailure;
import mysticmods.roots.api.registry.RootsRegistries;
import mysticmods.roots.client.gui.layer.HerbOverlay;
import mysticmods.roots.client.gui.layer.ReputationOverlay;
import mysticmods.roots.client.gui.screen.ReputationScreen;
import mysticmods.roots.client.gui.screen.fake.SpellModifierScreen;
import mysticmods.roots.client.gui.screen.fake.StaffScreen;
import mysticmods.roots.client.gui.toasts.KeybindItemToast;
import mysticmods.roots.config.ConfigManager;
import mysticmods.roots.entity.other.LightDrifterEntity;
import mysticmods.roots.init.ModAttachments;
import mysticmods.roots.init.ModEffects;
import mysticmods.roots.item.TokenItem;
import mysticmods.roots.mixin.client.accessor.AccessorMixinGui;
import mysticmods.roots.recipe.AnimalHarvestRecipe;
import mysticmods.roots.recipe.fake.FakeAnimalHarvestRecipe;
import mysticmods.roots.util.LightDrifterUtil;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.client.ClientTooltipFlag;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class RootsClientHooks {
  public static void clearTooltipItem() {
    ((AccessorMixinGui) Minecraft.getInstance().gui).roots$SetLastToolHighlight(ItemStack.EMPTY);
  }

  public static void setAnimalHarvestRecipes(List<AnimalHarvestRecipe> recipes) {
    if (ConfigManager.DEBUG_JEI.getAsBoolean()) {
      RootsAPI.LOG.error("Setting animal harvest recipes on client: {}", recipes);
    }
    ClientRecipes.ANIMAL_HARVEST_RECIPES = new ArrayList<>();
    recipes.forEach(o -> {
      var key = o.entity().builtInRegistryHolder().getKey().location();
      ClientRecipes.ANIMAL_HARVEST_RECIPES.add(new RecipeHolder<>(RootsAPI.rl("/animal_harvest/" + key.getNamespace() + "/" + key.getPath()), new FakeAnimalHarvestRecipe(o)));
    });
  }

  public static void setGrantStorage(GrantStorage storage) {
    if (Minecraft.getInstance() == null) {
      return;
    }
    Player player = Minecraft.getInstance().player;

    if (player == null) {
      return;
    }

    GrantStorage oldStorage = player.getData(ModAttachments.GRANT_STORAGE);
    oldStorage.difference(storage);

    player.setData(ModAttachments.GRANT_STORAGE, storage);
  }

  public static void setHerbStorage(HerbStorage storage) {
    if (Minecraft.getInstance() == null) {
      return;
    }
    Player player = Minecraft.getInstance().player;

    if (player == null) {
      return;
    }

    player.setData(ModAttachments.HERB_STORAGE, storage);
  }

  public static void setCooldownStorage(CooldownStorage storage) {
    if (Minecraft.getInstance() == null) {
      return;
    }
    Player player = Minecraft.getInstance().player;

    if (player == null) {
      return;
    }

    player.setData(ModAttachments.COOLDOWN_STORAGE, storage);
  }

  public static void setReputationStorage(ReputationStorage storage) {
    if (Minecraft.getInstance() == null) {
      return;
    }
    Player player = Minecraft.getInstance().player;

    if (player == null) {
      return;
    }

    player.setData(ModAttachments.REPUTATION_STORAGE, storage);
  }

  public static void openLibrary(@Nullable InteractionHand hand, int inventorySlot) {
    StaffScreen.open(hand, inventorySlot);
  }

  public static void openLibraryAndModify(@Nullable InteractionHand hand, int inventorySlot, int spellSlot) {
    StaffScreen.openAndModify(hand, inventorySlot, spellSlot);
  }

  public static void openReputation() {
    ReputationScreen.open();
  }

  public static void setEntitySnapshot(int entity, SnapshotStorage storage) {
    Minecraft minecraft = Minecraft.getInstance();
    if (minecraft == null || minecraft.level == null) {
      return;
    }

    Entity actualEntity = minecraft.level.getEntity(entity);
    if (actualEntity != null) {
      actualEntity.setData(ModAttachments.SNAPSHOT_STORAGE, storage);
    }
  }

  public static void discardEntityAttachment(String attachmentType, int entity) {
    Minecraft minecraft = Minecraft.getInstance();
    if (minecraft == null || minecraft.level == null) {
      return;
    }

    Entity actualEntity = minecraft.level.getEntity(entity);
    if (actualEntity == null) {
      return;
    }
    if (attachmentType.equals(ModAttachments.SNAPSHOT_STORAGE.getKey().location().toString())) {
      actualEntity.removeData(ModAttachments.SNAPSHOT_STORAGE);
    } else if (attachmentType.equals(ModAttachments.GRANT_STORAGE.getKey().location().toString())) {
      actualEntity.removeData(ModAttachments.GRANT_STORAGE);
    } else if (attachmentType.equals(ModAttachments.HERB_STORAGE.getKey().location().toString())) {
      actualEntity.removeData(ModAttachments.HERB_STORAGE);
    } else if (attachmentType.equals(ModAttachments.REPUTATION_STORAGE.getKey().location().toString())) {
      actualEntity.removeData(ModAttachments.REPUTATION_STORAGE);
    }
  }

  public static void discardBlockEntityAttachment(String attachmentType, long entity) {
    Minecraft minecraft = Minecraft.getInstance();
    if (minecraft == null || minecraft.level == null) {
      return;
    }

    BlockEntity actualEntity = minecraft.level.getBlockEntity(BlockPos.of(entity));
    if (actualEntity == null) {
      return;
    }
    if (attachmentType.equals(ModAttachments.SNAPSHOT_STORAGE.getKey().location().toString())) {
      actualEntity.removeData(ModAttachments.SNAPSHOT_STORAGE);
    } else if (attachmentType.equals(ModAttachments.GRANT_STORAGE.getKey().location().toString())) {
      actualEntity.removeData(ModAttachments.GRANT_STORAGE);
    } else if (attachmentType.equals(ModAttachments.HERB_STORAGE.getKey().location().toString())) {
      actualEntity.removeData(ModAttachments.HERB_STORAGE);
    } else if (attachmentType.equals(ModAttachments.REPUTATION_STORAGE.getKey().location().toString())) {
      actualEntity.removeData(ModAttachments.REPUTATION_STORAGE);
    }
  }

  // TODO: Make this a syncing attachment
  public static void syncGeas(int entityId, boolean value) {
    Minecraft minecraft = Minecraft.getInstance();
    if (minecraft == null || minecraft.level == null) {
      return;
    }

    Entity actualEntity = minecraft.level.getEntity(entityId);
    if (actualEntity != null) {
      actualEntity.setData(ModAttachments.HAS_GEAS, value);
    }
  }

  public static void setHerbCount(Object2DoubleMap<Herb> map) {
    for (Object2DoubleMap.Entry<Herb> entry : map.object2DoubleEntrySet()) {
      HerbOverlay.updateHerb(entry.getKey(), entry.getDoubleValue());
    }
  }

  public static Component getKey(@Nullable TooltipFlag tooltipFlag, String key) {
    if (tooltipFlag == null) {
      tooltipFlag = tooltipFlag();
    }
    return getKey(tooltipFlag, key, "'", "'");
  }

  public static Component getKey(@Nullable TooltipFlag tooltipFlag, String key, String prefix, String suffix) {
    if (tooltipFlag == null) {
      tooltipFlag = tooltipFlag();
    }
    KeyMapping boundKey = BoundKeys.getKey(key);

    MutableComponent base = Component.empty().append(prefix).append(boundKey.getTranslatedKeyMessage()).append(suffix);

    if (tooltipFlag.hasControlDown() || tooltipFlag.hasAltDown()) {
      return getExtendedKey(key, prefix, suffix);
    } else {
      return base;
    }
  }

  public static Component getKey(String key) {
    return getKey(key, "'", "'");
  }

  public static Component getKey(String key, String prefix, String suffix) {
    KeyMapping boundKey = BoundKeys.getKey(key);

    return Component.empty().append(prefix).append(boundKey.getTranslatedKeyMessage()).append(suffix);
  }

  public static Component getExtendedKey(String key) {
    return getExtendedKey(key, "'", "'");
  }

  public static boolean isBound(String key) {
    return !BoundKeys.getKey(key).isUnbound();
  }

  public static Component getExtendedKey(String key, String prefix, String suffix) {
    KeyMapping boundKey = BoundKeys.getKey(key);

    MutableComponent base = Component.empty().append(prefix).append(boundKey.getTranslatedKeyMessage()).append(suffix);

    return Component.translatable("roots.tooltip.extended_key_binding", base, Component.translatable(boundKey.getCategory()), Component.translatable(boundKey.getName()));
  }

  public static Component describeKey(String key) {
    KeyMapping boundKey = BoundKeys.getKey(key);

    return Component.translatable("roots.tooltip.describe_key_binding", Component.translatable(boundKey.getCategory()), Component.translatable(boundKey.getName()));
  }

  public static TooltipFlag tooltipFlag() {
    Minecraft mc = Minecraft.getInstance();
    if (mc == null || mc.player == null) {
      return TooltipFlag.NORMAL;
    }
    TooltipFlag.Default tooltipflag$default = mc.options.advancedItemTooltips ? TooltipFlag.Default.ADVANCED : TooltipFlag.Default.NORMAL;
    TooltipFlag tooltipflag = mc.player.isCreative() ? tooltipflag$default.asCreative() : tooltipflag$default;
    return ClientTooltipFlag.of(tooltipflag);
  }

  public static void appendSpellTokenHoverText(TokenItem item, ItemStack stack, Item.TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
    Minecraft minecraft = Minecraft.getInstance();
    if (minecraft.player == null) {
      return;
    }

    if (minecraft.screen instanceof StaffScreen) {
      if (stack.has(ModAttachments.DELETABLE) || stack.has(ModAttachments.MODIFIABLE)) {
        tooltipComponents.add(CommonComponents.EMPTY);
      }
      if (stack.has(ModAttachments.DELETABLE)) {
        tooltipComponents.add(Component.translatable("roots.tooltip.token.delete", Component.keybind(BoundKeys.DELETE_SPELL.getName())));
      }
      if (stack.has(ModAttachments.MODIFIABLE)) {
        tooltipComponents.add(Component.translatable("roots.tooltip.token.modify", Component.keybind(BoundKeys.MODIFY_SPELL.getName())));
      }
      return;
    } else if (minecraft.screen instanceof SpellModifierScreen) {
      return;
    }


    GrantStorage grants = minecraft.player.getData(ModAttachments.GRANT_STORAGE);
    if (item instanceof TokenItem.SpellTokenItem spellTokenItem) {
      tooltipComponents.add(CommonComponents.EMPTY);
      if (grants.hasSpell(spellTokenItem.getSpell())) {
        tooltipComponents.add(Component.translatable("roots.tooltip.token.unlocked"));
      } else {
        tooltipComponents.add(Component.translatable("roots.tooltip.token.unlock"));
      }
    } else if (item instanceof TokenItem.SpellModifierTokenItem spellTokenItem) {
      tooltipComponents.add(CommonComponents.EMPTY);
      if (grants.hasSpellModifier(spellTokenItem.getSpellModifier())) {
        tooltipComponents.add(Component.translatable("roots.tooltip.token.unlocked"));
      } else {
        tooltipComponents.add(Component.translatable("roots.tooltip.token.unlock"));
      }
    }
  }

  public static void appendRitualTokenHoverText(TokenItem item, ItemStack stack, Item.TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
  }

  @Nullable
  public static Player getPlayer() {
    Minecraft minecraft = Minecraft.getInstance();
    if (minecraft == null) {
      return null;
    }
    return minecraft.player;
  }

  public static void stopUsingItem(Screen newScreen) {
    Minecraft mc = Minecraft.getInstance();
    if (mc.gameMode != null && mc.player != null) {
      mc.gameMode.releaseUsingItem(mc.player);

      if (mc.screen == null) {
        mc.setScreen(newScreen);
      } else {
        mc.pushGuiLayer(newScreen);
      }
    }
  }

  public static void setLightDrifterSync(int entityId) {
    Minecraft mc = Minecraft.getInstance();
    if (mc.player == null) {
      return;
    }

    if (!mc.player.hasEffect(ModEffects.LIGHT_DRIFTER) || entityId == -1) {
      // Entity will be discarded by the server
      mc.player.removeData(ModAttachments.DRIFTER_CLIENT_STORAGE);
      mc.setCameraEntity(mc.player);
      return;
    }

    LightDrifterStorage storage = mc.player.getData(ModAttachments.DRIFTER_CLIENT_STORAGE);
    storage.setEntityId(entityId);
    mc.player.setData(ModAttachments.DRIFTER_CLIENT_STORAGE, storage);

    LightDrifterEntity drifter = LightDrifterUtil.getLightDrifterEntity(mc.player);
    if (drifter != null) {
      mc.setCameraEntity(drifter);
    }
  }

  public static void stopPlayerMovement() {
    Minecraft mc = Minecraft.getInstance();
    if (mc.player != null) {
      mc.player.zza = 0;
      mc.player.xxa = 0;
      mc.player.setJumping(false);
    }
  }

  public static void showTomeTooltip(boolean modeChanged) {
    Minecraft mc = Minecraft.getInstance();
    mc.tell(() -> {
      ;
      if (mc.player != null) {
/*      if (!mc.player.getMainHandItem().is(RootsTags.Items.GRAMARIES) && !mc.player.getOffhandItem()
          .is(RootsTags.Items.GRAMARIES)) {*/
        ItemStack tome = RootsAPI.getInstance().getTome(mc.player);
        if (tome.isEmpty()) {
          return;
        }

        ((AccessorMixinGui) Minecraft.getInstance().gui).roots$SetLastToolHighlight(tome);
        ((AccessorMixinGui) Minecraft.getInstance().gui).roots$SetToolHighlightTimer((int) (40.0 * mc.options.notificationDisplayTime()
            .get()));
      }
      /*    }*/
    });
  }

  public static ContainerLevelAccess getLevelAccess(BlockPos pos) {
    Minecraft mc = Minecraft.getInstance();
    if (mc.level == null) {
      return ContainerLevelAccess.NULL;
    }
    return ContainerLevelAccess.create(mc.level, pos);
  }

  public static Component getUseKeyBind() {
    Minecraft mc = Minecraft.getInstance();
    return mc.options.keyUse.getKey().getDisplayName();
  }

  public static void displayReputations() {
    Minecraft mc = Minecraft.getInstance();
    if (mc == null || mc.player == null) {
      return;
    }

    if (mc.level == null) {
      return;
    }

    ReputationStorage reputation = mc.player.getData(ModAttachments.REPUTATION_STORAGE);
    if (reputation == null) {
      return;
    }

    for (Map.Entry<ResourceKey<Grove>, Grove> entry : RootsRegistries.GROVES.entrySet()) {
      var grove = entry.getValue();
      var progress = reputation.getProgress(grove);
      ReputationOverlay.updateReputationAlert(grove, -1, progress);
      ReputationOverlay.updateReputationAlert(grove, 1, progress);
    }
  }

  public static boolean showBoundingBoxes() {
    return Minecraft.getInstance().getEntityRenderDispatcher().shouldRenderHitBoxes();
  }

  public static void notifyItem(Item item) {
    if (ConfigManager.SHOW_ACQUIRED_ITEM_KEY_BINDS.getAsBoolean()) {
      Minecraft mc = Minecraft.getInstance();
      mc.getToasts().addToast(new KeybindItemToast(item));
    }
  }

  public static void notifyRecipeFailed(RecipeFailure failure) {
    
  }
}
