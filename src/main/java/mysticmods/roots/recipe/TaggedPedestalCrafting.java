package mysticmods.roots.recipe;

import com.mojang.datafixers.util.Pair;
import mysticmods.roots.api.recipe.crafting.RootsTileCrafting;
import mysticmods.roots.blockentity.PedestalBlockEntity;
import mysticmods.roots.blockentity.template.BaseBoundedBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class TaggedPedestalCrafting<T extends BaseBoundedBlockEntity> extends RootsTileCrafting<PedestalInventoryWrapper, T> {
  private final TagKey<Block> includeTag;
  private final TagKey<Block> excludeTag;
  private final boolean allowEmpty;
  private final boolean allowAnimating;

  public TaggedPedestalCrafting(TagKey<Block> includeTag, TagKey<Block> excludeTag, T blockEntity, @Nullable Player player, boolean allowEmpty, boolean allowAnimating) {
    super(new PedestalInventoryWrapper(blockEntity.pedestals(includeTag, excludeTag, allowEmpty, allowAnimating)), blockEntity, player);
    this.includeTag = includeTag;
    this.excludeTag = excludeTag;
    this.allowEmpty = allowEmpty;
    this.allowAnimating = allowAnimating;
  }

  public TagKey<Block> getIncludeTag() {
    return includeTag;
  }

  public TagKey<Block> getExcludeTag() {
    return excludeTag;
  }

  public record ItemPosition(BlockPos position, ItemStack item) {
    public static final StreamCodec<RegistryFriendlyByteBuf, ItemPosition> STREAM_CODEC = StreamCodec.composite(
        BlockPos.STREAM_CODEC, ItemPosition::position,
        ItemStack.STREAM_CODEC, ItemPosition::item,
        ItemPosition::new);
  }

  public List<ItemPosition> getItemsAndPositions() {
    List<ItemPosition> itemsAndPositions = new ArrayList<>();
    if (getBlockEntity() == null) {
      return Collections.emptyList();
    }
    for (Pair<BlockPos, PedestalBlockEntity> entry : getBlockEntity().pedestals(getIncludeTag(), getExcludeTag(), allowEmpty, allowAnimating)) {
      itemsAndPositions.add(new ItemPosition(entry.getFirst(), entry.getSecond().getOne()));
    }
    return itemsAndPositions;
  }

  public List<ItemStack> popItems() {
    List<ItemStack> result = new ArrayList<>();
    if (getBlockEntity() == null) {
      return result;
    }
    for (Pair<BlockPos, PedestalBlockEntity> entry : getBlockEntity().pedestals(getIncludeTag(), getExcludeTag(), allowEmpty, allowAnimating)) {
      result.add(entry.getSecond().popOne());
    }
    return result;
  }

  public List<ItemStack> popAndAnimateItems() {
    List<ItemStack> result = new ArrayList<>();
    if (getBlockEntity() == null) {
      return result;
    }
    for (Pair<BlockPos, PedestalBlockEntity> entry : getBlockEntity().pedestals(getIncludeTag(), getExcludeTag(), allowEmpty, allowAnimating)) {
      entry.getSecond().animate();
      result.add(entry.getSecond().popOne());
    }
    return result;
  }
}
