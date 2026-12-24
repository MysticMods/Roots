package mysticmods.roots.blockentity;

import mysticmods.roots.action.StartRitualAction;
import mysticmods.roots.api.RootsAPI;
import mysticmods.roots.api.RootsTags;
import mysticmods.roots.api.blockentity.*;
import mysticmods.roots.api.datacomponent.RitualInstance;
import mysticmods.roots.api.recipe.ConditionResult;
import mysticmods.roots.api.recipe.RecipeUtil;
import mysticmods.roots.api.recipe.UnlockResult;
import mysticmods.roots.api.recipe.cache.BiRecipeCache;
import mysticmods.roots.api.recipe.cache.IRecipeValidator;
import mysticmods.roots.api.recipe.inventory.RecipeInventory;
import mysticmods.roots.api.registry.RootsRegistries;
import mysticmods.roots.api.ritual.IRitualInstance;
import mysticmods.roots.api.ritual.Ritual;
import mysticmods.roots.api.state.*;
import mysticmods.roots.block.PyreBlock;
import mysticmods.roots.blockentity.template.UseDelegatedBlockEntity;
import mysticmods.roots.config.ConfigManager;
import mysticmods.roots.init.*;
import mysticmods.roots.inventory.fake.PyreContainer;
import mysticmods.roots.recipe.pyre.PyreCrafting;
import mysticmods.roots.recipe.pyre.PyreInventory;
import mysticmods.roots.recipe.pyre.PyrePedestalCrafting;
import mysticmods.roots.recipe.pyre.PyreRecipe;
import mysticmods.roots.util.ItemUtil;
import mysticmods.roots.util.PositionCache;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.*;
import net.minecraft.network.Connection;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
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
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.neoforged.neoforge.items.IItemHandler;

import javax.annotation.Nullable;
import java.util.*;
import java.util.function.Function;
import java.util.function.IntSupplier;

public class PyreBlockEntity extends UseDelegatedBlockEntity implements ClientTickBlockEntity, ServerTickBlockEntity, InventoryBlockEntity, RefillProvider, BindableBlockEntity, FakeMenuBlockEntity, ClearableBlockEntity {
  private static final StateSchema<PyreBlockEntity> STATE_SCHEMA = StateSchema.<PyreBlockEntity>builder()
      .add(StateCategories.INVENTORY, be -> InventoryState.of(be.inventory))
      .add(StateCategories.LOCK, be -> LockState.NONE)
      .add(StateCategories.PROGRESS, be -> be.getLifetime() > 0 ? ProgressState.CRAFTING : ProgressState.NONE)
      .add(StateCategories.RECIPE, be -> RecipeState.of(be.recipeCache.hasCachedRecipe()))
      .add(StateCategories.ANIMATION, be -> be.getLifetime() > 0 ? AnimationState.CRAFTING : AnimationState.NONE)
      .add(StateCategories.RITUAL, be -> {
        if (be.ritualInstance == null) {
          return RitualState.NONE;
        }
        return be.ritualInstance.is(ModRituals.CRAFTING) ? RitualState.CRAFTING : RitualState.RITUAL;
      })
      .build();

  private final StateHolder<PyreBlockEntity> stateHolder = STATE_SCHEMA.createHolder();

  // Static bounding box (unrelated to recipe)
  private static BoundingBox PYRE_BOUNDS;

  // Client-side visuals
  private double spin;
  private double oSpin;

  @Override
  protected IRecipeValidator<Ritual, PyreCrafting, PyreRecipe> getRecipeValidator() {
    return recipeCache;
  }

  public static BoundingBox getPyreBoundingBox() {
    if (PYRE_BOUNDS == null) {
      PYRE_BOUNDS = new BoundingBox(-ConfigManager.PYRE_BOUNDS_X.get(), -ConfigManager.PYRE_BOUNDS_Y.get(), -ConfigManager.PYRE_BOUNDS_Z.get(), ConfigManager.PYRE_BOUNDS_X.get() + 1, ConfigManager.PYRE_BOUNDS_Y.get() + 1, ConfigManager.PYRE_BOUNDS_Z.get() + 1);
    }

    return PYRE_BOUNDS;
  }

  private final PyreInventory inventory = new PyreInventory() {
    @Override
    protected void onContentsChanged(int slot) {
      //noinspection DataFlowIssue
      if (PyreBlockEntity.this.hasLevel() && !PyreBlockEntity.this.getLevel().isClientSide()) {
        PyreBlockEntity.this.getLevel().invalidateCapabilities(PyreBlockEntity.this.getBlockPos());
        PyreBlockEntity.this.requestValidateThisTick();
        PyreBlockEntity.this.requestUpdateThisTick();
      }
    }
  };
  private final PyreCrafting playerlessCrafting = new PyreCrafting(inventory, this, null);
  private PyrePedestalCrafting playerlessPedestalCrafting;
  private final List<ItemStack> storedItems = new ArrayList<>();

  private final BiRecipeCache<Ritual, PyreCrafting, PyreRecipe> recipeCache = new BiRecipeCache<>(ResolvedRecipes.PYRE, this::getPlayerlessCrafting);

  private RitualInstance ritualInstance = null;

  private Player lastPlayer;
  private UUID lastPlayerUuid;

  private BlockPos boundPosition = BlockPos.ZERO;

  private BlockCapabilityCache<IItemHandler, @org.jetbrains.annotations.Nullable Direction> capabilityCache;

  // Split this into PositionCache and BoxCache
  private PositionCache cache;

  public PyreBlockEntity(BlockEntityType<?> pType, BlockPos pWorldPosition, BlockState pBlockState) {
    super(pType, pWorldPosition, pBlockState);
  }

  public PyreBlockEntity(BlockPos pWorldPosition, BlockState pBlockState) {
    super(ModBlockEntities.PYRE.get(), pWorldPosition, pBlockState);
  }

  public StateHolder<PyreBlockEntity> getStateHolder() {
    return stateHolder;
  }

  @Override
  protected boolean recomputeState() {
    return stateHolder.recompute(this);
  }

  private void clearCurrentRitual() {
    this.ritualInstance = null;
    this.refreshRitualCache();
  }

  private void setCurrentRitual(RecipeHolder<PyreRecipe> pyreRecipe) {
    Ritual ritual = pyreRecipe.value().getRitual();
    if (ritual != null) {
      setCurrentRitual(ritual);
    }
  }

  private void setCurrentRitual(Ritual ritual) {
    this.ritualInstance = new RitualInstance(ritual);
    this.refreshRitualCache();
  }

  private void setCurrentRitual(RitualInstance instance) {
    this.ritualInstance = instance;
    this.refreshRitualCache();
  }

  @Override
  public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult ray, InteractionHand hand, ItemStack inHand) {
    // This is a very specific hack.
    if (inHand.is(ModItems.FIRE_STARTER.get())) {
      if (ConfigManager.DEBUG_PYRE.getAsBoolean()) {
        RootsAPI.LOG.info("Deferring `use` iteraction on PyreBlockEntity at {} in {} by {} as item is a fire starter.", pos, level.dimension()
            .location(), player);
      }
      return InteractionResult.PASS;
    }
    if (level.isClientSide()) {
      return InteractionResult.CONSUME;
    }

    updateStateHolder();

    if (stateHolder.is(RitualState.RITUAL) && (stateHolder.is(ProgressState.CRAFTING) || state.getValue(PyreBlock.ACTIVE))) {
      Optional<IFluidHandlerItem> optFluid = FluidUtil.getFluidHandler(inHand);
      if (optFluid.isPresent()) {
        IFluidHandlerItem fluidHandler = optFluid.get();
        // TODO: Make configurable (Hello, SeriousCreature!)
        FluidStack toDrain = new FluidStack(Fluids.WATER, FluidType.BUCKET_VOLUME);
        if (FluidStack.isSameFluidSameComponents(fluidHandler.drain(toDrain, IFluidHandler.FluidAction.SIMULATE), toDrain)) {
          if (ConfigManager.DEBUG_PYRE.getAsBoolean()) {
            RootsAPI.LOG.info("Stopping ritual on PyreBlockEntity at {} in {} as player {} used an item with a suitable water fluid ({})", pos, level.dimension()
                .location(), player, inHand);
          }
          stopRitual(EnumSet.of(PyreFlags.SET_INACTIVE, PyreFlags.SET_UNLIT, PyreFlags.PYRE_EXTINGUISHED));
          if (!player.isCreative()) {
            fluidHandler.drain(toDrain, IFluidHandler.FluidAction.EXECUTE);
            player.setItemInHand(hand, fluidHandler.getContainer());
          }
          updateStateHolder();
          return InteractionResult.SUCCESS;
        }
      }
    }

    // Once the ritual has started it doesn't matter what's happening
    if (inHand.isEmpty() && !player.isCrouching()) {
      // extract
      if (!stateHolder.is(InventoryState.EMPTY)) {
        ItemStack popped = inventory.pop();
        if (!popped.isEmpty()) {
          ItemUtil.Spawn.spawnItem(level, getBlockPos(), popped);
        }
      }
    } else if (inHand.isEmpty() && player.isCrouching()) {
      // Try to refill
      if (recipeCache.hasLastRecipe() && stateHolder.is(InventoryState.EMPTY)) {
        RecipeUtil.refillRecipeFromPlayer((ServerPlayer) player, recipeCache.getLastRecipe(), inventory);
      }
    } else if (inHand.is(RootsTags.Items.PYRE_ACTIVATION)) {
      if (!state.getValue(PyreBlock.ACTIVE)) {
        InteractionResult result = light(player);
        if (result.indicateItemUse() && inHand.isDamageableItem() && !player.isCreative()) {
          inHand.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
        }
        updateStateHolder();
        return result;
      }

      return InteractionResult.SUCCESS;
    } else {
      // insert
      if (stateHolder.is(InventoryState.FULL)) {
        return InteractionResult.PASS;
      }
      ItemStack result = inventory.insert(inHand);
      // ??? TODO
      // it was result, false
      if (inHand.equals(result)) {
        return InteractionResult.PASS;
      }
      if (!player.isCreative()) {
        player.setItemInHand(hand, result);
      }
    }

    updateStateHolder();
    return InteractionResult.SUCCESS;
  }

  public InteractionResult light(Player player) {
    if (getBlockState().hasProperty(PyreBlock.ACTIVE) && getBlockState().getValue(PyreBlock.ACTIVE)) {
      // Already lit
      // TODO: Validate if it should remain lit
      return InteractionResult.SUCCESS_NO_ITEM_USED;
    }
    if (level == null) {
      // TODO: handle error
      return InteractionResult.SUCCESS_NO_ITEM_USED;
    }

    if (stateHolder.is(RecipeState.NONE)) {
      revalidateRecipe();
    }
    if (!stateHolder.is(RecipeState.MATCHING)) {
      return InteractionResult.SUCCESS_NO_ITEM_USED;
    }

    RecipeHolder<PyreRecipe> recipe = recipeCache.getCachedRecipeHolder();

    if (recipe == null) {
      throw new IllegalStateException("state holder says matching recipe but no matching recipe!");
    }

    // TODO: Provider better feedback to the player
    ConditionResult result = recipe.value().checkConditions(level, player, getPyreBoundingBox(), getBlockPos());
    if (result.anyFailed()) {
      result.report(player);
      // Needs to be a success or it sets things on fire
      return InteractionResult.SUCCESS_NO_ITEM_USED;
    }
    UnlockResult failedGrants = recipe.value().checkUnlocks(level, (ServerPlayer) player);
    if (failedGrants.anyFailed() && !recipe.value().hasOutput(level.registryAccess())) {
      RootsAPI.LOG.info("Grants failed and recipe has no output");
      failedGrants.failedUnlocks().forEach(o -> RootsAPI.LOG.info("Failed unlock {}", o));
      failedGrants.report();
      return InteractionResult.SUCCESS_NO_ITEM_USED;
    }

    setCurrentRitual(recipe);
    recomputeState();

    PyreCrafting playerCrafting = new PyreCrafting(inventory, this, player);
    recipeCache.setLastRecipe(recipe);
    lastPlayer = player; // This is where the grove crafter does it.
    lastPlayerUuid = null; // TODO: Is it handled elsewhere?
    storedItems.clear(); // TODO: Is this correct?
    if (stateHolder.is(RitualState.CRAFTING)) {
      storedItems.addAll(recipe.value()
          .assembleOutputs(playerCrafting, level.getRandom(), level.registryAccess(), null));
    }
    storedItems.removeIf(ItemStack::isEmpty);
    // process
    List<ItemStack> processed = recipe.value().process(inventory.getItemsAndClear());
    processed = outputAdjacent(processed);
    for (ItemStack stack : processed) {
      ItemUtil.Spawn.spawnItem(level, player.blockPosition(), stack);
    }
    recipeCache.clearCachedRecipe();
    startRitual(player);
    recomputeState();
    setChanged();

    return InteractionResult.SUCCESS;
  }

  public void startRitual(Player player) {
    this.lastPlayer = player;
    this.lastPlayerUuid = null;
    if (ritualInstance != null) {
      ritualInstance.resetLifetime();
      this.refreshRitualCache();
      this.ritualInstance.starts(getLevel(), getBlockPos(), getBlockState(), this, getRandom());
      if (ModActions.START_RITUAL.get().shouldTest()) {
        StartRitualAction.Context context = new StartRitualAction.Context((ServerLevel) getLevel(), (ServerPlayer) player, ritualInstance, this);
        ModActions.START_RITUAL.get().accept(context);
      }
    } else {
      RootsAPI.LOG.error("tried to start a ritual but the ritual is null");
    }
  }

  private void refreshRitualCache() {
    if (this.ritualInstance == null) {
      this.cache = null;
      return;
    }

    if (!this.ritualInstance.requiresCache()) {
      this.cache = null;
      return;
    }

    BlockPos p = getBlockPos();

    if (cache == null || !this.cache.getPosition().equals(p)) {
      // TODO:
      //noinspection DataFlowIssue
      BoundingBox bb = ritualInstance.getBoundingBox().moved(p.getX(), p.getY(), p.getZ());
      this.cache = new PositionCache(p, bb, new ArrayList<>(BlockPos.betweenClosedStream(bb)
          .map(BlockPos::immutable).toList()));
    }
  }

  @Nullable
  public PositionCache getCache() {
    return cache;
  }

  public RecipeHolder<PyreRecipe> getCachedRecipe() {
    return recipeCache.getCachedRecipeHolder();
  }

  public RecipeHolder<PyreRecipe> getLastRecipe() {
    return recipeCache.getLastRecipeHolder();
  }

  @Override
  public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt, HolderLookup.Provider provider) {
    super.onDataPacket(net, pkt, provider);
    CompoundTag tag = pkt.getTag();
    //noinspection ConstantValue
    if (tag != null) {
      loadAdditional(tag, provider);
      revalidateRecipe();
    }
  }

  @Override
  protected void saveAdditional(CompoundTag pTag, HolderLookup.Provider provider) {
    super.saveAdditional(pTag, provider);
    // this is handled in the super
    //recipeCache.saveAdditional(pTag, provider);

    if (ritualInstance != null) {
      pTag.put("ritual_instance", RitualInstance.CODEC.encodeStart(provider
          .createSerializationContext(NbtOps.INSTANCE), ritualInstance).getOrThrow()
      );
    }

    ListTag storedItems = new ListTag();
    for (ItemStack stack : this.storedItems) {
      if (!stack.isEmpty()) {
        storedItems.add(stack.save(provider, new CompoundTag()));
      }
    }
    if (!storedItems.isEmpty()) {
      pTag.put("stored_items", storedItems);
    }

    pTag.put("inventory", inventory.serializeNBT(provider));
    if (lastPlayer != null) {
      pTag.putUUID("last_player", lastPlayer.getUUID());
    } else if (lastPlayerUuid != null) {
      pTag.putUUID("last_player", lastPlayerUuid);
    }
    pTag.put("bound_position", NbtUtils.writeBlockPos(boundPosition));
  }

  @Override
  public void loadAdditional(CompoundTag pTag, HolderLookup.Provider provider) {
    super.loadAdditional(pTag, provider);
    // This is handled in the super
    //recipeCache.loadAdditional(pTag, provider);
    if (pTag.contains("inventory", Tag.TAG_COMPOUND)) {
      inventory.deserializeNBT(provider, pTag.getCompound("inventory"));
    }
    if (pTag.contains("current_ritual", Tag.TAG_STRING)) {
      ResourceLocation ritualId = ResourceLocation.parse(pTag.getString("current_ritual"));
      if (pTag.contains("lifetime", Tag.TAG_INT)) {
        setCurrentRitual(new RitualInstance(RootsRegistries.RITUALS.get(ritualId), pTag.getInt("lifetime")));
      } else {
        setCurrentRitual(RootsRegistries.RITUALS.get(ritualId));
      }
    } else if (pTag.contains("ritual_instance")) {
      RitualInstance.CODEC
          .parse(provider.createSerializationContext(NbtOps.INSTANCE), pTag.get("ritual_instance"))
          .resultOrPartial(Util.prefix("Failed to load ritual instance: ", RootsAPI.LOG::warn))
          .ifPresent(this::setCurrentRitual);
    } else {
      clearCurrentRitual();
    }

    storedItems.clear();
    if (pTag.contains("stored_items", Tag.TAG_LIST)) {
      ListTag incomingStoredItems = pTag.getList("stored_items", Tag.TAG_COMPOUND);
      for (int i = 0; i < incomingStoredItems.size(); i++) {
        ItemStack.parse(provider, incomingStoredItems.getCompound(i)).ifPresent(storedItems::add);
      }
    }
    lastPlayerUuid = null;
    lastPlayer = null;
    if (pTag.hasUUID("last_player")) {
      lastPlayerUuid = pTag.getUUID("last_player");
      if (getLevel() != null) {
        lastPlayer = getLevel().getPlayerByUUID(lastPlayerUuid);
      }
    }
    if (pTag.contains("bound_position")) {
      boundPosition = NbtUtils.readBlockPos(pTag, "bound_position").orElse(BlockPos.ZERO);
    } else {
      boundPosition = BlockPos.ZERO;
    }
    revalidateRecipe();
  }

  @Override
  public PyreInventory getInventory() {
    return inventory;
  }

  @Override
  public RandomSource getRandom() {
    //noinspection DataFlowIssue
    return getLevel().getRandom();
  }

  public List<ItemStack> popStoredItems() {
    List<ItemStack> result = new ArrayList<>(storedItems);
    storedItems.clear();
    return result;
  }

  public int getLifetime() {
    return applyOrDefault(IRitualInstance::getLifetime, -1);
  }

  @SuppressWarnings("SameParameterValue")
  private int applyOrDefault(Function<IRitualInstance, Integer> function, int defaultValue) {
    var ritual = getCurrentRitual();
    if (ritual == null) {
      return defaultValue;
    }

    return function.apply(ritual);
  }

  private int applyOrDefault(Function<IRitualInstance, Integer> function, IntSupplier defaultValue) {
    var ritual = getCurrentRitual();
    if (ritual == null) {
      return defaultValue.getAsInt();
    }

    return function.apply(ritual);
  }

  @Nullable
  public IRitualInstance getCurrentRitual() {
    return ritualInstance;
  }

  @Override
  public int getRadiusX() {
    return applyOrDefault(IRitualInstance::getRadiusXZ, super::getRadiusX);
  }

  @Override
  public int getRadiusY() {
    return applyOrDefault(IRitualInstance::getRadiusY, super::getRadiusY);
  }

  @Override
  public int getRadiusZ() {
    return applyOrDefault(IRitualInstance::getRadiusXZ, super::getRadiusZ);
  }

  @Override
  protected BoundingBox getPedestalBoundingBox() {
    return getPyreBoundingBox();
  }

  public PyreCrafting getPlayerlessCrafting() {
    return playerlessCrafting;
  }

  public PyrePedestalCrafting getPedestalCrafting() {
    if (playerlessPedestalCrafting == null) {
      playerlessPedestalCrafting = new PyrePedestalCrafting(this, null);
    }
    return playerlessPedestalCrafting;
  }

  public void clearPedestalCrafting() {
    this.playerlessPedestalCrafting = null;
  }

  @Override
  public void clientTick(Level pLevel, BlockPos pPos, BlockState pState) {
    this.oSpin = this.spin;
    this.spin += Math.toRadians(25);
  }

  @Override
  public void onLoad() {
    super.onLoad();
    this.requestValidateThisTick();
  }

  public void stopRitual (EnumSet<PyreFlags> flags) {
    resetBounds();

    var level = getLevel();

    if (level == null) {
      RootsAPI.LOG.error("Level was somehow null when trying to stop a ritual for {} at {}", this, getBlockPos());
      return;
    }

    var pos = getBlockPos();
    var random = getRandom();
    BlockState state = getBlockState();

    if (ritualInstance != null) {
      // The ritual didn't end naturally if the pyre was broken or extinguished
      if (!flags.contains(PyreFlags.PYRE_BROKEN) && !flags.contains(PyreFlags.PYRE_EXTINGUISHED)) {
        ritualInstance.finishes(level, pos, state, this, random);
      }

      // This one is always called
      ritualInstance.ends(level, pos, state, this, random);

      // This one is only called if the pyre has been broken
      if (flags.contains(PyreFlags.PYRE_BROKEN)) {
        ritualInstance.removed(level, pos, state, this, random);
      }

      // We always clear the current ritual
      clearCurrentRitual();
    }

    var newState = state;

    // Only set inactive if requested (default: true)
    if (flags.contains(PyreFlags.SET_INACTIVE) && newState.hasProperty(PyreBlock.ACTIVE) && newState.getValue(PyreBlock.ACTIVE)) {
      newState = newState.setValue(PyreBlock.ACTIVE, false);
    }

    // Only unlight if requested (if we're going to relight etc etc)
    if (flags.contains(PyreFlags.SET_UNLIT) && newState.hasProperty(PyreBlock.LIT) && newState.getValue(PyreBlock.LIT)) {
      newState = newState.setValue(PyreBlock.LIT, false);
    }

    if (!flags.contains(PyreFlags.PYRE_BROKEN)) {
      setChanged();

      if (state != newState) {
        level.setBlock(getBlockPos(), newState, 3);
      }
    }
  }

  @Nullable
  public Player getLastPlayer() {
    if (lastPlayer != null) {
      return lastPlayer;
    }

    if (getLevel() == null) {
      return null;
    }

    if (lastPlayerUuid != null) {
      lastPlayer = getLevel().getPlayerByUUID(lastPlayerUuid);
      return lastPlayer;
    }

    return null;
  }

  @Override
  public void serverTick(ServerLevel pLevel, BlockPos pPos, BlockState pState) {
    boolean changed = recomputeState();
    if (stateHolder.is(ProgressState.CRAFTING)) {
      ritualInstance.tickLifetime();
      changed = true;
      setChanged();
      if (ritualInstance.getLifetime() <= 0) {
        revalidateRecipe();
        if (stateHolder.is(RecipeState.MATCHING) && !stateHolder.is(InventoryState.EMPTY)
            && recipeCache.areSameRecipe() && getLastPlayer() != null) {
          stopRitual(EnumSet.of(PyreFlags.SET_INACTIVE));
          // TODO: light also needs to accept PyreFlags
          if (light(getLastPlayer()) != InteractionResult.SUCCESS) {
            stopRitual(EnumSet.of(PyreFlags.SET_UNLIT));
          }
        } else {
          stopRitual(EnumSet.of(PyreFlags.SET_INACTIVE, PyreFlags.SET_UNLIT));
        }
      } else {
        // TODO: Only init the cache if we're actually going to be using it this tick
        if (cache != null && ritualInstance.usesCacheThisTick(pLevel, pPos, pState, this)) {
          cache.initCache(pLevel, ritualInstance.getPredicates());
        }
        ritualInstance.tick(pLevel, pPos, pState, this, cache, this.getRandom());
        BlockState newState = pState;
        if (pState.is(RootsTags.Blocks.PYRES)) {
          if (ritualInstance.providesLight() && pState.hasProperty(PyreBlock.LIT) && !pState.getValue(PyreBlock.LIT)) {
            newState = newState.setValue(PyreBlock.LIT, true);
          }
          if (pState.hasProperty(PyreBlock.ACTIVE) && !pState.getValue(PyreBlock.ACTIVE)) {
            newState = newState.setValue(PyreBlock.ACTIVE, true);
          }

          if (newState != pState) {
            // This set block will force an update
            changed = false;
            pLevel.setBlock(pPos, newState, 3);
          }
        }
      }
    }

    if (tryRefill(pLevel, getBlockPos().below())) {
      // TODO: This might conflict with ::634
      revalidateRecipe();
      changed = true;
    }

    if (recomputeState() || changed) {
      requestUpdateThisTick();
    }
  }

  @Override
  public RecipeInventory getRefillInventory() {
    return getInventory();
  }

  @Override
  @Nullable
  public Recipe<?> getRefillRecipe() {
    return recipeCache.getLastRecipe();
  }

  @Override
  public @org.jetbrains.annotations.Nullable BlockCapabilityCache<IItemHandler, Direction> getBlockCapabilityCache() {
    return capabilityCache;
  }

  @Override
  public void setBlockCapabilityCache(BlockCapabilityCache<IItemHandler, Direction> blockCapabilityCache) {
    this.capabilityCache = blockCapabilityCache;
  }

  @Override
  public BlockPos getBoundPosition() {
    return boundPosition;
  }

  @Override
  public void setBoundPosition(BlockPos position) {
    this.boundPosition = position;
    if (getLevel() != null && !getLevel().isClientSide()) {
      setChanged();
      requestUpdateThisTick();
    }
  }

  @Override
  public CompoundTag getUpdateTag(HolderLookup.Provider lookup) {
    var result = super.getUpdateTag(lookup);
    return result;
  }

  @Override
  public void clearContents() {
    ItemUtil.Spawn.spawnItems(level, getBlockPos(), inventory.getItemsAndClear());
  }

  @Override
  public boolean canClear() {
    return !stateHolder.is(InventoryState.EMPTY);
  }

  @Override
  public boolean shouldShowInsert() {
    return stateHolder.is(RecipeState.NONE);
  }

  @Override
  public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
    //noinspection DataFlowIssue
    return new PyreContainer(containerId, playerInventory, inventory, ContainerLevelAccess.create(getLevel(), getBlockPos()));
  }

  @Override
  public void writeClientSideData(AbstractContainerMenu menu, RegistryFriendlyByteBuf buffer) {
    buffer.writeBlockPos(getBlockPos());
  }

  public double getSpin() {
    return this.spin;
  }

  public double getOSpin() {
    return this.oSpin;
  }
}