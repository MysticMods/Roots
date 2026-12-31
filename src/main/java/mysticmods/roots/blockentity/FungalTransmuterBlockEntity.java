package mysticmods.roots.blockentity;

import mysticmods.roots.action.CraftItemAction;
import mysticmods.roots.action.CraftRecipeAction;
import mysticmods.roots.api.RootsAPI;
import mysticmods.roots.api.RootsTags;
import mysticmods.roots.api.blockentity.*;
import mysticmods.roots.api.grove.power.consumer.IGrovePowerConsumer;
import mysticmods.roots.api.grove.power.consumer.PowerCollection;
import mysticmods.roots.api.grove.power.consumer.PowerRecord;
import mysticmods.roots.api.grove.power.consumer.PowerTicket;
import mysticmods.roots.api.recipe.ConditionResult;
import mysticmods.roots.api.recipe.RecipeUtil;
import mysticmods.roots.api.recipe.UnlockResult;
import mysticmods.roots.api.recipe.cache.IRecipeValidator;
import mysticmods.roots.api.recipe.cache.TriRecipeCache;
import mysticmods.roots.api.recipe.inventory.RecipeInventory;
import mysticmods.roots.api.state.*;
import mysticmods.roots.blockentity.template.StatefulBlockEntity;
import mysticmods.roots.blockentity.template.UseDelegatedBlockEntity;
import mysticmods.roots.init.ModActions;
import mysticmods.roots.init.ModAttachments;
import mysticmods.roots.init.ModBlockEntities;
import mysticmods.roots.init.ResolvedRecipes;
import mysticmods.roots.inventory.fake.TransmuterContainer;
import mysticmods.roots.recipe.transmutation.TransmutationCrafting;
import mysticmods.roots.recipe.transmutation.TransmutationInventory;
import mysticmods.roots.recipe.transmutation.TransmutationRecipe;
import mysticmods.roots.util.ItemUtil;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.Connection;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

// TODO: Implement MeanderTarget
public class FungalTransmuterBlockEntity extends UseDelegatedBlockEntity implements ServerTickBlockEntity, ClientTickBlockEntity, IGrovePowerConsumer, InventoryBlockEntity, RefillProvider, ClearableBlockEntity, FakeMenuBlockEntity, StatefulBlockEntity<FungalTransmuterBlockEntity> {
  private static final StateSchema<FungalTransmuterBlockEntity> STATE_SCHEMA = StateSchema.<FungalTransmuterBlockEntity>builder()
      .add(StateCategories.INVENTORY, be -> InventoryState.of(be.inventory))
      .add(StateCategories.RECIPE, be -> RecipeState.of(be.recipeCache.hasCurrentRecipe() || be.recipeCache.hasCachedRecipe()))
      .add(StateCategories.LOCK, be -> LockState.of(be.isCrafting() || be.recipeCache.hasCurrentRecipe()))
      .add(StateCategories.PROGRESS, be -> {
        if (be.isCrafting()) {
          return ProgressState.CRAFTING;
        }
        if (be.recipeCache.hasCurrentRecipe()) {
          return ProgressState.CONSUMING_POWER;
        }
        return ProgressState.NONE;
      })
      .add(StateCategories.ANIMATION, be -> {
        if (be.isCrafting()) {
          return AnimationState.CRAFTING;
        }
        if (be.recipeCache.hasCurrentRecipe()) {
          return AnimationState.CONSUMING_POWER;
        }
        return AnimationState.NONE;
      })
      .build();
  private final StateHolder<FungalTransmuterBlockEntity> stateHolder = STATE_SCHEMA.createHolder();

  private final TransmutationInventory inventory = new TransmutationInventory() {
    @Override
    protected void onContentsChanged(int slot) {
      if (FungalTransmuterBlockEntity.this.hasLevel() && !FungalTransmuterBlockEntity.this.getLevel().isClientSide()) {
        FungalTransmuterBlockEntity.this.setChanged();
        FungalTransmuterBlockEntity.this.revalidateRecipe();
        FungalTransmuterBlockEntity.this.requestUpdateThisTick();
      }
    }
  };

  private final TransmutationCrafting playerlessCrafting = new TransmutationCrafting(inventory, this, null);
  private final List<ItemStack> storedOutputs = new ArrayList<>();
  private final List<ItemStack> storedInputs = new ArrayList<>();

  private final TriRecipeCache<Void, TransmutationCrafting, TransmutationRecipe> recipeCache = new TriRecipeCache<>(ResolvedRecipes.TRANSMUTATION, this::getPlayerlessCrafting);

  private int ticksConsumingPower = -1;
  private int lifetime = -1;

  private PowerTicket ticket = null;
  private PowerRecord record = null;

  private boolean revalidatedRecipes = false;
  private Player lastPlayer;
  private UUID lastUuid;

  public float dissolveProgress = 0f;
  public float oDissolveProgress = 0f;

  private BlockCapabilityCache<IItemHandler, Direction> capabilityCache;

  private static final int CRAFTING_TIME = 100;
  private int ticksWithoutPower = 0;

  public FungalTransmuterBlockEntity(BlockPos pWorldPosition, BlockState pBlockState) {
    super(ModBlockEntities.FUNGAL_TRANSMUTER.get(), pWorldPosition, pBlockState);
    recipeCache.getCurrentRecipeCache().setCallback(() -> {
      this.record = null;
      this.ticket = null;
      this.ticksConsumingPower = -1;
    });
  }

  @Override
  public StateHolder<FungalTransmuterBlockEntity> getStateHolder() {
    return stateHolder;
  }

  @Override
  protected boolean recomputeState() {
    return stateHolder.recompute(this);
  }

  // TODO: "Delete" for emergency eject?
  // TODO: Hud overlay should display sneak-use to cancel craft
  public void emergencyEject() {
    this.record = null;
    this.ticket = null;

    List<ItemStack> removed = inventory.getItemsAndClear();
    for (ItemStack popped : removed) {
      ItemUtil.Spawn.spawnItem(level, getBlockPos(), popped);
    }

    outputStoredItems(null);

    this.recipeCache.clearCurrentRecipe();

    revalidateRecipe();
  }

  @Override
  public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult ray, InteractionHand hand, ItemStack stack) {
    if (level.isClientSide()) {
      return InteractionResult.CONSUME;
    }

    updateStateHolder();

    if (stateHolder.is(LockState.LOCKED)) {
      if (!stateHolder.is(ProgressState.CRAFTING) && player.isShiftKeyDown()) {
        // try to unlock
        emergencyEject();
      }
      return InteractionResult.SUCCESS_NO_ITEM_USED;
    }

    if (stack.isEmpty() && !player.isCrouching()) {
      // Extract
      if (!stateHolder.is(InventoryState.EMPTY)) {
        ItemStack popped = inventory.pop();
        if (!popped.isEmpty()) {
          ItemUtil.Spawn.spawnItem(level, getBlockPos(), popped);
        }
      }
    } else if (stack.isEmpty() && player.isCrouching()) {
      if (recipeCache.hasLastRecipe() && stateHolder.is(InventoryState.EMPTY)) {
        RecipeUtil.refillRecipeFromPlayer((ServerPlayer) player, getLastRecipe().value(), inventory);
      }
    } else if (stack.is(RootsTags.Items.FUNGAL_TRANSMUTER_ACTIVATION)) {
      InteractionResult result = startConsuming(player);
      if (result.indicateItemUse() && stack.isDamageableItem() && !player.isCreative()) {
        stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
      }
      updateStateHolder();
      return result;
    } else {
      if (stateHolder.is(InventoryState.FULL)) {
        return InteractionResult.PASS;
      }
      ItemStack result = inventory.insert(stack);
      if (stack.equals(result)) {
        return InteractionResult.PASS;
      }
      if (!player.isCreative()) {
        player.setItemInHand(hand, result);
      }
    }

    updateStateHolder();
    return InteractionResult.SUCCESS;
  }

  public InteractionResult startConsuming(Player player) {
    if (stateHolder.anyOf(ProgressState.CONSUMING_POWER, ProgressState.CRAFTING)) {
      return InteractionResult.FAIL;
    }
    if (!stateHolder.is(RecipeState.MATCHING)) {
      return InteractionResult.SUCCESS_NO_ITEM_USED;
    }

    RecipeHolder<TransmutationRecipe> recipe = recipeCache.getCachedRecipeHolder();
    if (recipe == null) {
      throw new IllegalStateException("Recipe cache has no cached recipe despite saying it does!");
    }
    ConditionResult result = recipe.value()
        .checkConditions(level, player, PyreBlockEntity.getPyreBoundingBox(), getBlockPos());
    if (result.anyFailed()) {
      result.report(player);
      return InteractionResult.SUCCESS_NO_ITEM_USED;
    }
    UnlockResult failedGrants = recipe.value().checkUnlocks(level, (ServerPlayer) player);
    if (failedGrants.anyFailed() && !recipe.value().hasOutput(level.registryAccess())) {
      RootsAPI.LOG.info("Grants failed and recipe has no output");
      failedGrants.failedUnlocks().forEach(o -> RootsAPI.LOG.info("Failed unlock {}", o));
      failedGrants.report();
      return InteractionResult.SUCCESS_NO_ITEM_USED;
    }

    lastPlayer = player;
    lastUuid = null;
    recipeCache.setCurrentRecipe(recipe);
    lifetime = -1;
    ticksConsumingPower = 0;
    ticksWithoutPower = 0;
    setChanged();
    requestUpdateThisTick();

    return InteractionResult.SUCCESS;
  }

  public InteractionResult startCrafting(@Nullable Player player) {
    if (getCurrentRecipe() == null) {
      throw new IllegalStateException("Tried to start crafting when the recipe was invalid!");
    }

    if (!powerRequirementsMet()) {
      throw new IllegalStateException("Tried to start crafting when the power requirements weren't met!");
    }

    RecipeHolder<TransmutationRecipe> recipe = getCurrentRecipe();
    TransmutationCrafting crafting = new TransmutationCrafting(inventory, this, player);
    storedOutputs.clear();
    storedOutputs.addAll(recipe.value()
        .assembleOutputs(crafting, level.getRandom(), level.registryAccess(), null));
    storedOutputs.removeIf(ItemStack::isEmpty);

    List<ItemStack> items = inventory.getItemsAndClear();
    storedInputs.clear();
    items.forEach(o -> storedInputs.add(o.copy()));

    List<ItemStack> processed = recipe.value().process(items);
    processed = outputAdjacent(processed);
    BlockPos spawnPos = player != null ? player.blockPosition() : getBlockPos().above();
    for (ItemStack stack : processed) {
      ItemUtil.Spawn.spawnItem(level, spawnPos, stack);
    }
    recipeCache.setLastRecipe(recipe);
    recipeCache.clearCachedRecipe();
    lifetime = 100;
    record = null;
    ticket = null;
    ticksConsumingPower = -1;

    setChanged();
    requestUpdateThisTick();
    return InteractionResult.SUCCESS;
  }

  // The recipe currently being crafted
  public RecipeHolder<TransmutationRecipe> getCurrentRecipe() {
    return recipeCache.getCurrentRecipeHolder();
  }

  // The recipe currently in the block
  public RecipeHolder<TransmutationRecipe> getCachedRecipe() {
    return recipeCache.getCachedRecipeHolder();
  }

  // The last recipe that was successfully crafted
  public RecipeHolder<TransmutationRecipe> getLastRecipe() {
    return recipeCache.getLastRecipeHolder();
  }

  @Override
  public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt, HolderLookup.Provider lookupProvider) {
    super.onDataPacket(net, pkt, lookupProvider);
    CompoundTag tag = pkt.getTag();
    if (tag != null) {
      loadAdditional(tag, lookupProvider);
      revalidateRecipe();
    }
  }

  private TransmutationCrafting getPlayerlessCrafting() {
    return playerlessCrafting;
  }

  @Override
  public List<ItemStack> getNonEmptyItems() {
    if (!storedInputs.isEmpty()) {
      return storedInputs;
    }
    return InventoryBlockEntity.super.getNonEmptyItems();
  }

  @Override
  protected void saveAdditional(CompoundTag pTag, HolderLookup.Provider lookup) {
    super.saveAdditional(pTag, lookup);
    ListTag storedItems = new ListTag();
    for (ItemStack stack : this.storedOutputs) {
      if (!stack.isEmpty()) {
        storedItems.add(stack.save(lookup, new CompoundTag()));
      }
    }
    ListTag animatedItems = new ListTag();
    for (ItemStack stack : this.storedInputs) {
      if (!stack.isEmpty()) {
        animatedItems.add(stack.save(lookup, new CompoundTag()));
      }
    }
    if (!storedItems.isEmpty()) {
      pTag.put("stored_outputs", storedItems);
    }
    if (!animatedItems.isEmpty()) {
      pTag.put("animated_items", animatedItems);
    }
    pTag.put("inventory", inventory.serializeNBT(lookup));

    if (lastPlayer != null) {
      pTag.putUUID("last_player", lastPlayer.getUUID());
    } else if (lastUuid != null) {
      pTag.putUUID("last_player", lastUuid);
    }

    if (record != null) {
      pTag.put("power_record", PowerRecord.CODEC.encodeStart(lookup.createSerializationContext(NbtOps.INSTANCE), record)
          .getOrThrow());
    }

    pTag.putInt("ticks_consuming_power", ticksConsumingPower);
    pTag.putInt("ticksWithoutPower", ticksWithoutPower);
    pTag.putInt("lifetime", lifetime);
  }

  @Override
  protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
    super.loadAdditional(tag, registries);
    if (tag.contains("inventory", CompoundTag.TAG_COMPOUND)) {
      inventory.deserializeNBT(registries, tag.getCompound("inventory"));
    }
    if (!storedOutputs.isEmpty()) {
      outputStoredItems(getLastPlayer());
    }
    storedOutputs.clear();
    String storedKey = tag.contains("stored_outputs", CompoundTag.TAG_LIST) ? "stored_outputs" : "stored_items";
    if (tag.contains(storedKey, CompoundTag.TAG_LIST)) {
      ListTag storedItemsList = tag.getList(storedKey, CompoundTag.TAG_COMPOUND);
      for (int i = 0; i < storedItemsList.size(); i++) {
        ItemStack.parse(registries, storedItemsList.getCompound(i))
            .ifPresent(storedOutputs::add);
      }
    }
    storedInputs.clear();
    if (tag.contains("animated_items", CompoundTag.TAG_LIST)) {
      ListTag animatedItemsList = tag.getList("animated_items", CompoundTag.TAG_COMPOUND);
      for (int i = 0; i < animatedItemsList.size(); i++) {
        ItemStack.parse(registries, animatedItemsList.getCompound(i))
            .ifPresent(storedInputs::add);
      }
    }
    lastUuid = null;
    lastPlayer = null;
    if (tag.hasUUID("last_player")) {
      lastUuid = tag.getUUID("last_player");
      if (getLevel() != null) {
        lastPlayer = getLevel().getPlayerByUUID(lastUuid);
      }
    }
    this.lifetime = tag.contains("crafting_ticks", CompoundTag.TAG_INT) ? tag.getInt("crafting_ticks") : tag.contains("lifetime", CompoundTag.TAG_INT) ? tag.getInt("lifetime") : -1;
    this.revalidatedRecipes = false;
    this.ticksConsumingPower = tag.getInt("ticks_consuming_power");

    if (tag.contains("power_record")) {
      PowerRecord.CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE), tag.get("power_record"))
          .resultOrPartial(Util.prefix("Failed to load power record: ", RootsAPI.LOG::warn))
          .ifPresent(o -> this.record = o);
    }

    if (tag.contains("ticksWithoutPower")) {
      this.ticksWithoutPower = tag.getInt("ticksWithoutPower");
    } else {
      this.ticksWithoutPower = 0;
    }
    revalidateRecipe();
  }

  @Override
  public void clientTick(Level pLevel, BlockPos pPos, BlockState pState) {
    if (!revalidatedRecipes) {
      revalidateRecipe();
      recomputeState();
      revalidatedRecipes = true;
    }
    if (stateHolder.is(AnimationState.CRAFTING)) {
      oDissolveProgress = dissolveProgress;
      dissolveProgress += 1.0f / CRAFTING_TIME;
    } else {
      dissolveProgress = 0f;
      oDissolveProgress = 0f;
    }
  }

  public boolean isCrafting() {
    return lifetime != -1;
  }

  public boolean isConsuming() {
    return lifetime == -1 && canConsumePower();
  }

  public boolean canConsumePower() {
    if (getCurrentRecipe() == null) {
      return false;
    }

    if (powerRequirementsMet()) {
      return false;
    }

    return true;
  }

  protected boolean powerRequirementsMet() {
    PowerCollection collection = getPowerCollection();
    if (collection == null) {
      return false;
    }

    PowerRecord record = getOrCreateRecord();
    if (record == null) {
      throw new IllegalStateException("Can't calculate the record on the client as we got a power collection but no record");
    }

    if (record.isFulfilled(collection)) {
      return true;
    }

    return false;
  }

  @Nullable
  protected PowerCollection getPowerCollection() {
    RecipeHolder<TransmutationRecipe> currentRecipe = getCurrentRecipe();
    if (currentRecipe == null) {
      return null;
    }

    return currentRecipe.value().getPowerRequirements();
  }

  @Nullable
  protected PowerRecord getOrCreateRecord() {
    PowerCollection power = getPowerCollection();
    if (power == null) {
      return null;
    }

    if (this.record != null && this.record.isFor(power)) {
      return this.record;
    }

    this.record = new PowerRecord(power);

    return this.record;
  }

  @Nullable
  public PowerRecord getRecord() {
    PowerCollection power = getPowerCollection();
    if (power == null) {
      return null;
    }

    if (this.record == null || !this.record.isFor(power)) {
      return null;
    }

    return this.record;
  }

  @Nullable
  public PowerRecord.Typed getTypedRecord() {
    PowerCollection power = getPowerCollection();
    if (power == null) {
      return null;
    }

    if (this.record == null) {
      return null;
    }

    return this.record.typedFor(power);
  }

  public boolean isActive() {
    return isCrafting() || isConsuming();
  }

  @Override
  public void serverTick(ServerLevel pLevel, BlockPos pPos, BlockState pState) {
    revalidateRecipe();
    boolean changed = recomputeState();

    maybeRebuildTicket(pLevel);

    if (stateHolder.is(ProgressState.CONSUMING_POWER)) {
      ticksConsumingPower++;

      if (powerRequirementsMet()) {
        startCrafting(getLastPlayer());
      }

      changed = true;
    }

    if (lifetime > 0) {
      lifetime--;
      if (lifetime == 0) {
        outputStoredItems(getLastPlayer());
      }
      changed = true;
    }

    if (!stateHolder.is(LockState.LOCKED) && tryRefill(pLevel, pPos.below())) {
      changed = true;
    }

    if (recomputeState() || changed) {
      requestUpdateThisTick();
    }
  }

  protected void outputStoredItems(@Nullable Player player) {
    if (getLevel() == null || getLevel().isClientSide()) {
      return;
    }
    if (!storedOutputs.isEmpty()) {
      if (player != null && ModActions.CRAFT_ITEM.get().shouldTest()) {
        for (ItemStack item : storedOutputs) {
          CraftItemAction.Context context = new CraftItemAction.Context(
              (ServerLevel) level,
              (ServerPlayer) player,
              item
          );
          ModActions.CRAFT_ITEM.get().accept(context);
        }
      }
      for (ItemStack stack : this.outputAdjacent(storedOutputs)) {
        ItemUtil.Spawn.spawnItem(level, /*player == null ? */this.getBlockPos()
            .above()/* : player.blockPosition()*/, stack);
      }
    }
    storedOutputs.clear();
    if (recipeCache.hasLastRecipe() && player != null && ModActions.CRAFT_RECIPE.get().shouldTest()) {
      CraftRecipeAction.Context context = new CraftRecipeAction.Context(
          (ServerLevel) level,
          (ServerPlayer) player,
          recipeCache.getLastRecipeHolder().id(),
          recipeCache.getLastRecipe(),
          this
      );
      ModActions.CRAFT_RECIPE.get().accept(context);
    }
    storedInputs.clear();
    ticksConsumingPower = -1;
    record = null;
    ticket = null;
    recipeCache.clearCachedRecipe();
    recipeCache.clearCurrentRecipe();
    lastPlayer = null;
    lastUuid = null;
    lifetime = -1;
    setChanged();
    requestUpdateThisTick();
  }

  @Override
  public void onLoad() {
    super.onLoad();
    this.revalidateRecipe();
    if (getLevel() == null) {
      RootsAPI.LOG.error("I feel like this is a broken contract: onLoad called without a level for {}", this);
      return;
    }

    getLevel().getData(ModAttachments.GROVE_CONSUMERS).add(getBlockPos());
  }

  @javax.annotation.Nullable
  public Player getLastPlayer() {
    if (lastPlayer != null) {
      return lastPlayer;
    }

    if (getLevel() == null) {
      return null;
    }

    if (lastUuid != null) {
      lastPlayer = getLevel().getPlayerByUUID(lastUuid);
      return lastPlayer;
    }

    return null;
  }

  @Override
  public PowerTicket getTicket() {
    return ticket;
  }

  @Override
  public PowerTicket createTicket(long tick) {
    if (getCurrentRecipe() == null) {
      return null;
    }

    return getCurrentRecipe().value().getPowerRequirements().create(tick);
  }

  @Override
  public void setPowerTicket(PowerTicket ticket) {
    this.ticket = ticket;
  }

  @Override
  public boolean wasPoweredLastTick() {
    return false; // TODO:
  }

  @Override
  public int ticksWithoutPower() {
    return ticksWithoutPower;
  }

  @Override
  public void finalizeTicket(PowerTicket ticket) {
    PowerCollection collection = getPowerCollection();
    if (collection == null) {
      RootsAPI.LOG.error("Unable to find a power record for the current ticket, discarding ticket");
      return;
    }

    PowerRecord record = getOrCreateRecord();
    if (record == null) {
      throw new IllegalStateException("WE had a valid pwoer collection but getOrCreateRecord failed");
    }
    ticket.updateRecord(record);

    if (!ticket.anyPower()) {
      this.ticksWithoutPower++;
    } else {
      this.ticksWithoutPower = 0;
    }
  }

  @Override
  public TransmutationInventory getInventory() {
    return inventory;
  }

  @Override
  public RecipeInventory getRefillInventory() {
    return getInventory();
  }

  @Override
  public @Nullable Recipe<?> getRefillRecipe() {
    return recipeCache.getLastRecipe();
  }

  @Override
  public @Nullable BlockCapabilityCache<IItemHandler, Direction> getBlockCapabilityCache() {
    return capabilityCache;
  }

  @Override
  public void setBlockCapabilityCache(BlockCapabilityCache<IItemHandler, Direction> blockCapabilityCache) {
    this.capabilityCache = blockCapabilityCache;
  }

  @Override
  public void clearContents() {
    for (ItemStack item : inventory.getItemsAndClear()) {
      ItemUtil.Spawn.spawnItem(level, getBlockPos(), item);
    }
  }

  @Override
  protected @Nullable IRecipeValidator<Void, TransmutationCrafting, TransmutationRecipe> getRecipeValidator() {
    return recipeCache;
  }

  @Override
  public boolean canClear() {
    return !stateHolder.is(InventoryState.EMPTY) && !stateHolder.is(LockState.LOCKED);
  }

  @Override
  public boolean shouldShowInsert() {
    return stateHolder.is(RecipeState.NONE) && !stateHolder.is(LockState.LOCKED);
  }

  @Override
  public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
    return new TransmuterContainer(containerId, playerInventory, inventory, ContainerLevelAccess.create(getLevel(), getBlockPos()));
  }

  @Override
  public void writeClientSideData(AbstractContainerMenu menu, RegistryFriendlyByteBuf buffer) {
    buffer.writeBlockPos(getBlockPos());
  }

  @Override
  public boolean canBePowered() {
    return stateHolder.is(ProgressState.CONSUMING_POWER);
  }
}
