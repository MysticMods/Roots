package mysticmods.roots.blockentity;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import mysticmods.roots.api.RootsTags;
import mysticmods.roots.api.block.StateProperties;
import mysticmods.roots.api.blockentity.ServerTickBlockEntity;
import mysticmods.roots.api.datamap.DataMaps;
import mysticmods.roots.api.grove.Grove;
import mysticmods.roots.api.grove.IGroveInstance;
import mysticmods.roots.api.grove.Rank;
import mysticmods.roots.api.grove.Symmetry;
import mysticmods.roots.api.grove.power.consumer.IGrovePowerConsumer;
import mysticmods.roots.api.grove.power.consumer.PowerTicket;
import mysticmods.roots.api.grove.power.distributor.IGrovePowerDistributor;
import mysticmods.roots.api.grove.power.generator.BlockGenerationInfo;
import mysticmods.roots.api.grove.power.generator.EntityGenerationInfo;
import mysticmods.roots.api.grove.power.generator.SimpleBlockGenerator;
import mysticmods.roots.api.grove.power.generator.SimpleEntityGenerator;
import mysticmods.roots.api.util.Tracker;
import mysticmods.roots.block.GroveStoneBlock;
import mysticmods.roots.blockentity.template.BaseBoundedBlockEntity;
import mysticmods.roots.config.ConfigManager;
import mysticmods.roots.init.ModAttachments;
import mysticmods.roots.init.ModBlockEntities;
import mysticmods.roots.init.ModEffects;
import mysticmods.roots.network.client.fx.GrovePowerFXPacket;
import mysticmods.roots.ritual.GroveSupplicationRitual;
import mysticmods.roots.util.ReputationHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

// TODO: Handle rank changes
public class GroveStoneBlockEntity extends BaseBoundedBlockEntity implements ServerTickBlockEntity, IGrovePowerDistributor, IGroveInstance {
  private int generatedLastTick = 0;
  private int consumedLastTick = 0;
  private int generatedThisTick = 0;
  private int consumedThisTick = 0;

  private static BoundingBox groveStoneBoundingBox = null;
  private static int groveStoneSearchRadius = -1;

  public static BoundingBox getGroveStoneBoundingBox() {
    if (groveStoneBoundingBox == null) {
      groveStoneBoundingBox = new BoundingBox(-ConfigManager.GROVE_STONE_POWER_RANGE_X.getAsInt(),
          -ConfigManager.GROVE_STONE_POWER_RANGE_Y.getAsInt(),
          -ConfigManager.GROVE_STONE_POWER_RANGE_Z.getAsInt(),
          ConfigManager.GROVE_STONE_POWER_RANGE_X.getAsInt(),
          ConfigManager.GROVE_STONE_POWER_RANGE_Y.getAsInt(),
          ConfigManager.GROVE_STONE_POWER_RANGE_Z.getAsInt());
    }
    return groveStoneBoundingBox;
  }

  // TODO: All of these searches should be using POIs, etc, instead
  public static int getGroveStoneSearchRadius() {
    if (groveStoneSearchRadius == -1) {
      groveStoneSearchRadius = (int) Math.ceil(Math.pow(ConfigManager.GROVE_STONE_POWER_RANGE_X.getAsInt(), 2) +
          Math.pow(ConfigManager.GROVE_STONE_POWER_RANGE_Y.getAsInt(), 2) +
          Math.pow(ConfigManager.GROVE_STONE_POWER_RANGE_Z.getAsInt(), 2));
    }
    return groveStoneSearchRadius;
  }

  public GroveStoneBlockEntity(BlockEntityType<?> pType, BlockPos pWorldPosition, BlockState pBlockState) {
    super(pType, pWorldPosition, pBlockState);
  }

  public GroveStoneBlockEntity(BlockPos pWorldPosition, BlockState pBlockState) {
    this(ModBlockEntities.GROVE_STONE.get(), pWorldPosition, pBlockState);
  }

  @Override
  public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt, HolderLookup.Provider lookupProvider) {
    if (pkt.getTag() != null) {
      this.loadAdditional(pkt.getTag(), lookupProvider);
    }
    super.onDataPacket(net, pkt, lookupProvider);
  }

  @Override
  public void onLoad() {
    super.onLoad();
    if (!getLevel().isClientSide()) {
      var state = getBlockState();
      if (state.is(RootsTags.Blocks.GROVE_STONE_WILD) && !state.getValue(GroveStoneBlock.ACTIVE)) {
        tryActivating(null, null, null);
      }
    }
  }

  @Override
  public void serverTick(ServerLevel pLevel, BlockPos pPos, BlockState pState) {
    if (!pState.getValue(GroveStoneBlock.ACTIVE) || getBoundingBox() == null) {
      return;
    }

    generateTick(pLevel, pPos, pState);
    consumeTick(pLevel, pPos, pState);

    // Temporarily disabled for #1194
    /*    if (generatedThisTick != generatedLastTick || consumedThisTick != consumedLastTick) {*/
    setChanged();
    requestUpdateThisTick();
    /*    }*/
  }

  public void setRank(int rank) {
    this.resetBounds();
  }

  @Override
  public BlockPos getGrovePosition() {
    return getBlockPos();
  }

  private Holder<Grove> getGrove() {
    if (!(getBlockState().getBlock() instanceof GroveStoneBlock groveBlock)) {
      throw new IllegalStateException("GroveStoneBlockEntity must be attached to a GroveStoneBlock");
    }

    return groveBlock.getGrove();
  }

  // TODO: Resetting the bounds
  @Override
  public int getRadiusX() {
    return switch (getBlockState().getValue(GroveStoneBlock.OLD_RANK)) {
      case 0 -> getGrove().is(RootsTags.Groves.WILD) ? ConfigManager.RANK_1_GROVE_BOUNDS_ZX.getAsInt() : 0;
      case 1 -> ConfigManager.RANK_1_GROVE_BOUNDS_ZX.getAsInt();
      case 2 -> ConfigManager.RANK_2_GROVE_BOUNDS_ZX.getAsInt();
      case 3 -> ConfigManager.RANK_3_GROVE_BOUNDS_ZX.getAsInt();
      case 4 -> ConfigManager.RANK_4_GROVE_BOUNDS_ZX.getAsInt();
      default -> 0;
    };
  }

  @Override
  public int getRadiusY() {
    return switch (getBlockState().getValue(GroveStoneBlock.OLD_RANK)) {
      case 0 -> getGrove().is(RootsTags.Groves.WILD) ? ConfigManager.RANK_1_GROVE_BOUNDS_Y.getAsInt() : 0;
      case 1 -> ConfigManager.RANK_1_GROVE_BOUNDS_Y.getAsInt();
      case 2 -> ConfigManager.RANK_2_GROVE_BOUNDS_Y.getAsInt();
      case 3 -> ConfigManager.RANK_3_GROVE_BOUNDS_Y.getAsInt();
      case 4 -> ConfigManager.RANK_4_GROVE_BOUNDS_Y.getAsInt();
      default -> 0;
    };
  }

  @Override
  public int getRadiusZ() {
    return switch (getBlockState().getValue(GroveStoneBlock.OLD_RANK)) {
      case 0 -> getGrove().is(RootsTags.Groves.WILD) ? ConfigManager.RANK_1_GROVE_BOUNDS_ZX.getAsInt() : 0;
      case 1 -> ConfigManager.RANK_1_GROVE_BOUNDS_ZX.getAsInt();
      case 2 -> ConfigManager.RANK_2_GROVE_BOUNDS_ZX.getAsInt();
      case 3 -> ConfigManager.RANK_3_GROVE_BOUNDS_ZX.getAsInt();
      case 4 -> ConfigManager.RANK_4_GROVE_BOUNDS_ZX.getAsInt();
      default -> 0;
    };
  }

  @Override
  public int getMaxPower() {
    return generatedThisTick;
  }

  @Override
  public int getUsedPower() {
    return consumedThisTick;
  }

  private BoundingBox movedBox = null;
  private AABB movedAABB = null;
  private List<BlockPos> positions = null;

  @Nullable
  public AABB getMovedAABB(BlockPos pos) {
    if (movedAABB == null) {
      AABB aabb = getAABB();
      if (aabb == null) {
        return null;
      }
      movedAABB = aabb.move(pos);
    }
    return movedAABB;
  }

  public List<BlockPos> getValidPositions(BlockPos pPos) {
    if (positions == null) {
      if (movedBox == null) {
        BoundingBox box = getBoundingBox();
        if (box == null) {
          return Collections.emptyList();
        }
        movedBox = box.moved(pPos.getX(), pPos.getY(), pPos.getZ());
      }
      positions = new ArrayList<>(BlockPos.betweenClosedStream(movedBox).map(BlockPos::immutable).toList());
    }
    return positions;
  }

  public List<BlockGenerationInfo> getBlockGenerationEntries() {
    List<BlockGenerationInfo> entries = getGrove().getData(DataMaps.GROVE_BLOCK_GENERATION_ENTRIES);
    if (entries == null) {
      return Collections.emptyList();
    }
    return entries;
  }

  public List<EntityGenerationInfo> getEntityGenerationEntries() {
    List<EntityGenerationInfo> entries = getGrove().getData(DataMaps.GROVE_ENTITY_GENERATION_ENTRIES);
    if (entries == null) {
      return Collections.emptyList();
    }
    return entries;
  }

  public Map<BlockGenerationInfo, Tracker.BlockTracker> buildBlockTrackers() {
    List<BlockGenerationInfo> entries = getBlockGenerationEntries();
    if (entries.isEmpty()) {
      return Collections.emptyMap();
    }
    Map<BlockGenerationInfo, Tracker.BlockTracker> trackers = new Object2ObjectOpenHashMap<>();
    for (BlockGenerationInfo entry : entries) {
      trackers.put(entry, Tracker.createBlockTracker(entry.maxCount()));
    }
    return trackers;
  }

  public Map<EntityGenerationInfo, Tracker.EntityTracker> buildEntityTrackers() {
    List<EntityGenerationInfo> entries = getEntityGenerationEntries();
    if (entries.isEmpty()) {
      return Collections.emptyMap();
    }

    Map<EntityGenerationInfo, Tracker.EntityTracker> trackers = new Object2ObjectOpenHashMap<>();
    for (EntityGenerationInfo entry : entries) {
      trackers.put(entry, Tracker.createEntityTracker(entry.maxCount()));
    }
    return trackers;
  }

  @Override
  public void generateTick(ServerLevel pLevel, BlockPos pPos, BlockState pState) {
    generatedLastTick = generatedThisTick;
    generatedThisTick = 0;

    List<BlockGenerationInfo> blockEntries = getBlockGenerationEntries();
    List<EntityGenerationInfo> entityEntries = getEntityGenerationEntries();
    if (blockEntries.isEmpty() && entityEntries.isEmpty()) {
      return;
    }

    List<BlockPos> generatorPositions = getValidPositions(pPos);
    if (!generatorPositions.isEmpty()) {
      Map<BlockGenerationInfo, Tracker.BlockTracker> trackers = buildBlockTrackers();
      if (!trackers.isEmpty()) {
        for (BlockPos pos : generatorPositions) {
          BlockState stateAt = pLevel.getBlockState(pos);
          if (stateAt.isAir()) {
            continue;
          }
          if (stateAt.is(RootsTags.Blocks.GROVE_CONSUMERS)) {
            continue;
          }
          List<SimpleBlockGenerator> generators = stateAt.getBlockHolder()
              .getData(DataMaps.GROVE_BLOCK_POWER_GENERATORS);
          if (generators == null || generators.isEmpty()) {
            continue;
          }
          for (BlockGenerationInfo entry : blockEntries) {
            Symmetry sym = entry.symmetry();
            if (sym.matches(pLevel, entry.tag(), pos, pPos)) {
              for (SimpleBlockGenerator generator : generators) {
                int willGenerate = generator.generate(this, pos);
                if (willGenerate != 0) {
                  Tracker.BlockTracker tracker = trackers.get(entry);
                  if (tracker.count(stateAt.getBlock())) {
                    generatedThisTick += willGenerate;
                  }
                }
              }
            }
          }
        }
      }
    }

    if (!entityEntries.isEmpty()) {
      AABB moved = getMovedAABB(pPos);
      if (moved != null) {
        Set<TagKey<EntityType<?>>> tags = entityEntries.stream().map(EntityGenerationInfo::tag)
            .collect(Collectors.toSet());
        Predicate<Entity> test = entity -> {
          for (TagKey<EntityType<?>> tag : tags) {
            if (entity.getType().is(tag)) {
              return true;
            }
          }
          return false;
        };

        List<Entity> potentialEntities = pLevel.getEntities((Entity) null, moved, test);
        if (potentialEntities.isEmpty()) {
          return;
        }

        Map<EntityGenerationInfo, Tracker.EntityTracker> trackers = buildEntityTrackers();

        for (Entity entity : potentialEntities) {
          LivingEntity livingVariant = entity instanceof LivingEntity ? (LivingEntity) entity : null;
          boolean hasLiving = livingVariant != null;

          // TODO: Move this to attachments instead
          if (hasLiving) {
            // If only `removeEffect` accepted `TagKey<MobEffect>`
            livingVariant.removeEffect(ModEffects.POWER_ELIGIBLE_POWERED);
            livingVariant.removeEffect(ModEffects.POWER_ELIGIBLE);
            livingVariant.removeEffect(ModEffects.POWER_INELIGIBLE);
          }

          List<SimpleEntityGenerator> generators = entity.getType().builtInRegistryHolder()
              .getData(DataMaps.GROVE_ENTITY_POWER_GENERATORS);
          if (generators == null || generators.isEmpty()) {
            if (hasLiving) {
              livingVariant.addEffect(new MobEffectInstance(ModEffects.POWER_INELIGIBLE, 60));
            }
            continue;
          }

          for (EntityGenerationInfo entry : entityEntries) {
            if (entity.getType().is(entry.tag())) {
              for (SimpleEntityGenerator generator : generators) {
                int willGenerate = generator.generate(this, entity);
                if (willGenerate != 0) {
                  Tracker.EntityTracker tracker = trackers.get(entry);
                  if (tracker.count(entity)) {
                    generatedThisTick += willGenerate;
                    if (hasLiving) {
                      livingVariant.addEffect(new MobEffectInstance(ModEffects.POWER_ELIGIBLE_POWERED));
                    }
                  } else {
                    if (hasLiving) {
                      livingVariant.addEffect(new MobEffectInstance(ModEffects.POWER_ELIGIBLE));
                    }
                  }
                } else {
                  if (hasLiving) {
                    livingVariant.addEffect(new MobEffectInstance(ModEffects.POWER_ELIGIBLE, 60));
                  }
                }
              }
            }
          }
        }
      }
    }
  }


  @Override
  public void consumeTick(ServerLevel level, BlockPos pPos, BlockState state) {
    consumedLastTick = consumedThisTick;
    consumedThisTick = 0;

    if (generatedThisTick == 0) {
      return;
    }

    int available = generatedThisTick;

    long tick = level.getGameTime();

    BoundingBox box = getGroveStoneBoundingBox().moved(pPos.getX(), pPos.getY(), pPos.getZ());

    List<BlockPos> consumerPositions = level.getData(ModAttachments.GROVE_CONSUMERS)
        .query(pPos, getGroveStoneSearchRadius());
    consumerPositions.removeIf(pos -> !level.isLoaded(pos) || !box.isInside(pos));

    Object2IntMap<BlockPos> powerCount = new Object2IntOpenHashMap<>();

    for (BlockPos pos : consumerPositions) {
      if (available <= 0) {
        break;
      }
      BlockState stateAt = level.getBlockState(pos);
      if (stateAt.isAir()) {
        continue;
      }
      if (stateAt.is(RootsTags.Blocks.GROVE_CONSUMERS)) {
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof IGrovePowerConsumer consumer) {
          PowerTicket ticket = consumer.getTicketForTick(tick);
          if (ticket != null && consumer.canBePowered()) {
            int used = ticket.supplyTick(this, available);
            if (used > 0) {
              powerCount.mergeInt(pos, used, Integer::sum);
              available -= used;
            }
          }
        }
      }
    }

    if (!powerCount.isEmpty()) {
      if (level.getGameTime() % 2 == 0) {
        PacketDistributor.sendToPlayersTrackingChunk(level, new ChunkPos(getBlockPos()), new GrovePowerFXPacket(pPos, getGrove().value(), powerCount));
      }
    }

    consumedThisTick = generatedThisTick - available;
  }

  @Override
  public Grove asGrove() {
    return getGrove().value();
  }

  @Override
  public Rank getRank() {
    BlockState state = getBlockState();
    int oldRank = state.getValue(GroveStoneBlock.OLD_RANK);
    Rank rank = state.getValue(GroveStoneBlock.RANK);

    if (oldRank > rank.ordinal()) {
      rank = Rank.fromOrdinal(oldRank);

      if (getLevel() != null && !getLevel().isClientSide()) {
        getLevel().setBlock(getBlockPos(), state.setValue(GroveStoneBlock.RANK, rank), 3);
      }
    }

    return rank;
  }

  @Override
  public IGrovePowerDistributor getCollector() {
    return this;
  }

  @Override
  protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
    super.loadAdditional(tag, registries);
    this.generatedLastTick = tag.getInt("generatedLastTick");
    this.consumedLastTick = tag.getInt("consumedLastTick");
    this.generatedThisTick = tag.getInt("generatedThisTick");
    this.consumedThisTick = tag.getInt("consumedThisTick");
  }

  @Override
  protected void saveAdditional(CompoundTag pTag, HolderLookup.Provider lookup) {
    super.saveAdditional(pTag, lookup);
    pTag.putInt("generatedLastTick", generatedLastTick);
    pTag.putInt("consumedLastTick", consumedLastTick);
    pTag.putInt("generatedThisTick", generatedThisTick);
    pTag.putInt("consumedThisTick", consumedThisTick);
  }

  public boolean tryActivating(@Nullable GroveSupplicationRitual groveSupplicationRitual, @Nullable PyreBlockEntity blockEntity, @Nullable Player player) {
    Level level = getLevel();
    if (level == null || level.isClientSide()) {
      return false;
    }

    BlockPos pos = getBlockPos();
    Grove grove = getGrove().value();
    BlockState state = getBlockState();
    if (player == null) {
      if (grove.is(RootsTags.Groves.WILD)) {
        if (state.getValue(StateProperties.ACTIVE)) {
          return false;
        }
        activate(level, pos, state, 0);

        return true;
        // TODO: Animation
      }

      return false;
    }
    var rank = ReputationHelper.getRank(player, grove);
    if (rank.compareTo(getRank()) < 0) {
      // TODO: Don't pass ordinal
      activate(level, pos, state, rank.ordinal());
      return true;

      // TODO: Animation
    }

    return false;
  }

  public static void activate(Level level, BlockPos pos, BlockState state, int rank) {
    if (state.getValue(StateProperties.GroveStone.PART) != StateProperties.Part.TOP) {
      throw new IllegalStateException("GroveStoneBlockEntity::activate can only be called on the block entity of a grove stone, called on " + pos + " which is " + state.getValue(StateProperties.GroveStone.PART));
    }
    level.setBlockAndUpdate(pos, state.setValue(StateProperties.ACTIVE, true)
        .setValue(StateProperties.GroveStone.OLD_RANK, rank));
    BlockState below = level.getBlockState(pos.below());
    level.setBlockAndUpdate(pos.below(), below.setValue(StateProperties.ACTIVE, true)
        .setValue(StateProperties.GroveStone.OLD_RANK, rank));
    below = level.getBlockState(pos.below().below());
    level.setBlockAndUpdate(pos.below().below(), below.setValue(StateProperties.ACTIVE, true)
        .setValue(StateProperties.GroveStone.OLD_RANK, rank));
  }
}
