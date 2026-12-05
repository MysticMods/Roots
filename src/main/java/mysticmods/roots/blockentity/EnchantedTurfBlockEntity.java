package mysticmods.roots.blockentity;

import mysticmods.roots.api.RootsAPI;
import mysticmods.roots.api.RootsTags;
import mysticmods.roots.api.blockentity.ClientTickBlockEntity;
import mysticmods.roots.api.blockentity.ServerTickBlockEntity;
import mysticmods.roots.api.grove.Grove;
import mysticmods.roots.api.grove.power.consumer.ISimpleGrovePowerConsumer;
import mysticmods.roots.api.grove.power.consumer.PowerCollection;
import mysticmods.roots.api.grove.power.consumer.PowerTicket;
import mysticmods.roots.blockentity.template.BaseBoundedBlockEntity;
import mysticmods.roots.config.ConfigManager;
import mysticmods.roots.init.ModAttachments;
import mysticmods.roots.init.ModBlockEntities;
import mysticmods.roots.network.client.fx.GrowthFXPacket;
import mysticmods.roots.util.TagUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

public class EnchantedTurfBlockEntity extends BaseBoundedBlockEntity implements ServerTickBlockEntity, ClientTickBlockEntity, ISimpleGrovePowerConsumer {
  // TODO: Extrapolate all of this out into a "PowerHandler"
  private static final int POWER_REQUIRED = 35;
  private static final TagKey<Grove> GROVE_REQUIRED = RootsTags.Groves.ANY;

  private static final PowerCollection TICKET_DEFINITION = new PowerCollection(RootsTags.Groves.ANY, 35);

  private PowerTicket ticket;
  private boolean poweredLastTick = false;
  private int poweredTicks;
  private int ticksWithoutPower;

  public EnchantedTurfBlockEntity(BlockPos pWorldPosition, BlockState pBlockState) {
    super(ModBlockEntities.ENCHANTED_TURF.get(), pWorldPosition, pBlockState);
  }

  @Override
  public CompoundTag getUpdateTag(HolderLookup.Provider lookup) {
    return super.getUpdateTag(lookup);
  }

  @Override
  protected void saveAdditional(CompoundTag pTag, HolderLookup.Provider pProvider) {
    super.saveAdditional(pTag, pProvider);
    pTag.putBoolean("powered", this.poweredLastTick);
    pTag.putInt("poweredTicks", this.poweredTicks);
    pTag.putInt("ticksWithoutPower", this.ticksWithoutPower);
  }

  @Override
  public void loadAdditional(CompoundTag pTag, HolderLookup.Provider provider) {
    super.loadAdditional(pTag, provider);
    if (pTag.contains("powered")) {
      this.poweredLastTick = pTag.getBoolean("powered");
    }
    if (pTag.contains("poweredTicks")) {
      this.poweredTicks = pTag.getInt("poweredTicks");
    } else {
      this.poweredTicks = 0;
    }
    if (pTag.contains("ticksWithoutPower")) {
      this.ticksWithoutPower = pTag.getInt("ticksWithoutPower");
    } else {
      this.ticksWithoutPower = 0;
    }
  }

  @Override
  public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt, HolderLookup.Provider provider) {
    super.onDataPacket(net, pkt, provider);
    CompoundTag tag = pkt.getTag();
    if (tag != null) {
      loadAdditional(tag, provider);
    }
  }

  @Override
  public void onLoad() {
    super.onLoad();
    if (getLevel() == null) {
      RootsAPI.LOG.error("I feel like this is a broken contract: onLoad called without a level for {}", this);
      return;
    }

    getLevel().getData(ModAttachments.GROVE_CONSUMERS).add(getBlockPos());
  }

  @Override
  public void serverTick(ServerLevel pLevel, BlockPos pPos, BlockState pState) {
    maybeRebuildTicket(pLevel);

    if (wasPoweredLastTick()) {
      ticksWithoutPower = 0;

      Item item = TagUtil.getRandomElement(pLevel, RootsTags.Items.GROWTH_AMPLIFIER_GRASSES);
      if (!(item instanceof BlockItem flowerToPlace)) {
        return;
      }

      BlockPos above = pPos.above();
      if (!pLevel.isEmptyBlock(above)) {
        return;
      }
      if (!pLevel.isEmptyBlock(above.above())) {
        return;
      }

      if (poweredTicks < ConfigManager.ENCHANTED_TURF_TICKS.get()) {
        poweredTicks++;
        return;
      }

      Vec3 center = Vec3.atCenterOf(above);

      BlockPlaceContext context = new BlockPlaceContext(pLevel, null, InteractionHand.MAIN_HAND, new ItemStack(flowerToPlace), new BlockHitResult(center, Direction.UP, above, false));
      if (flowerToPlace.place(context).consumesAction()) {
        PacketDistributor.sendToPlayersTrackingChunk(pLevel, new ChunkPos(pPos), new GrowthFXPacket(getBlockPos()));
        poweredTicks = 0;
      }
    }
  }

  @Override
  public void clientTick(Level pLevel, BlockPos pPos, BlockState pState) {
  }

  @Override
  public PowerTicket getTicket() {
    return ticket;
  }

  @Override
  public PowerTicket createTicket(long tick) {
    return TICKET_DEFINITION.create(tick);
  }

  @Override
  public void setPowerTicket(PowerTicket ticket) {
    this.ticket = ticket;
  }

  @Override
  public boolean wasPoweredLastTick() {
    return poweredLastTick;
  }

  @Override
  public int ticksWithoutPower() {
    return ticksWithoutPower;
  }

  @Override
  public void finalizeTicket(PowerTicket ticket) {
    this.poweredLastTick = ticket.wasFulfilled();
    if (!ticket.wasFulfilled()) {
      this.ticksWithoutPower++;
    }
    setChanged();
    requestUpdateThisTick();
  }

  @Override
  public TagKey<Grove> grovePowerTag() {
    return GROVE_REQUIRED;
  }

  @Override
  public int grovePowerRequired() {
    return POWER_REQUIRED;
  }
}
