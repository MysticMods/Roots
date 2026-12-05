package mysticmods.roots.condition;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import mysticmods.roots.api.block.StateProperties;
import mysticmods.roots.api.condition.ConditionIngredient;
import mysticmods.roots.api.condition.GroveType;
import mysticmods.roots.api.condition.ICondition;
import mysticmods.roots.api.condition.ILevelCondition;
import mysticmods.roots.api.grove.Rank;
import mysticmods.roots.api.grove.RankRange;
import mysticmods.roots.init.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public record GroveStoneCondition(TagKey<Block> tag, GroveStoneState state, TagKey<Item>
itemTag, Optional<RankRange> rankRange)
    implements ILevelCondition {
  public static final MapCodec<GroveStoneCondition> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(TagKey.codec(Registries.BLOCK)
              .fieldOf("tag").forGetter(GroveStoneCondition::tag),
          GroveStoneState.CODEC.fieldOf("state").forGetter(GroveStoneCondition::state),
          TagKey.codec(Registries.ITEM).fieldOf("itemTag").forGetter(GroveStoneCondition::itemTag),
          RankRange.CODEC.optionalFieldOf("rankRange").forGetter(GroveStoneCondition::rankRange))
      .apply(instance, GroveStoneCondition::new));

  private static final StateProperties.Part[] PARTS_TOP_DOWN = {StateProperties.Part.TOP, StateProperties.Part.MIDDLE, StateProperties.Part.BOTTOM};

  public GroveStoneCondition(GroveType grove, GroveStoneState state) {
    this(grove.tag(), state, grove.itemTag(), Optional.empty());
  }

  public GroveStoneCondition(GroveType grove, GroveStoneState state, Rank minimumRank) {
    this(grove.tag(), state, grove.itemTag(), Optional.of(RankRange.minimum(minimumRank)));
  }

  public GroveStoneCondition(GroveType grove, GroveStoneState state, RankRange maximum) {
    this(grove.tag(), state, grove.itemTag(), Optional.of(maximum));
  }

  @Override
  public MapCodec<? extends ICondition> codec() {
    return MAP_CODEC;
  }

  @Override
  public boolean place(Level level, BlockPos position) {
    RandomSource random = level.getRandom();
    Block block = BuiltInRegistries.BLOCK.getTag(tag)
        .map(o -> o.getRandomElement(random).map(Holder::value).orElse(Blocks.AIR)).orElse(Blocks.AIR);
    if (block == Blocks.AIR) {
      throw new IllegalStateException("Couldn't resolve any block from the tag '" + tag.location() + "'!");
    }
    BlockState base = block.defaultBlockState();
    if (!base.hasProperty(StateProperties.GroveStone.PART)) {
      throw new IllegalStateException("The resolved block for the tag '" + tag.location() + "' (" + block.builtInRegistryHolder()
          .getKey().location() + ") doesn't have the PART property!");
    }
    if (rankRange.isPresent() && !base.hasProperty(StateProperties.GroveStone.RANK)) {
      throw new IllegalStateException("The resolved block for the tag '" + tag.location() + "' (" + block.builtInRegistryHolder()
          .getKey().location() + ") doesn't have the RANK property while the condition specifies a minumum rank!");
    } else if (rankRange.isPresent()) {
      final BlockState original = base;
      base = rankRange.map(o -> original.setValue(StateProperties.GroveStone.RANK, o.minimum())).orElse(base);
    }
    if (state == GroveStoneState.ACTIVE) {
      base = base.setValue(StateProperties.ACTIVE, true);
    }
    level.setBlock(position, base.setValue(StateProperties.GroveStone.PART, StateProperties.Part.BOTTOM), 3);
    level.setBlock(position.above(), base.setValue(StateProperties.GroveStone.PART, StateProperties.Part.MIDDLE), 3);
    level.setBlock(position.above()
        .above(), base.setValue(StateProperties.GroveStone.PART, StateProperties.Part.TOP), 3);
    return true;
  }

  @Override
  public List<ConditionIngredient> getIngredient(Holder<ICondition> condition) {
    List<ConditionIngredient> ingredientList = new ArrayList<>();
    if (state != GroveStoneState.ACTIVE) {
      ingredientList.add(new ConditionIngredient(condition, new ItemStack(ModItems.INACTIVE_GROVE_STONE)));
    }
    if (rankRange().isPresent()) {
      List<Rank> range = rankRange.get().range();
      for (Rank rank : range) {
        if (rank == Rank.UNRANKED && state == GroveStoneState.ACTIVE) {
          continue;
        }
        ingredientList.addAll(ConditionIngredient.fromTag(itemTag, rank.getAsNumber(), condition));
      }
    } else {
      if (state == GroveStoneState.ACTIVE) {
        ingredientList.addAll(ConditionIngredient.fromTag(itemTag, condition));
      }
    }
    return ingredientList;
  }

  @Nullable
  private static StateProperties.Part getPart(BlockState state) {
    return state.hasProperty(StateProperties.GroveStone.PART) ? state.getValue(StateProperties.GroveStone.PART) : null;
  }

  private static boolean isActive(BlockState state) {
    return state.hasProperty(StateProperties.ACTIVE) && state.getValue(StateProperties.ACTIVE);
  }

  @Override
  public Set<BlockPos> test(BlockPos pos, Level level, @Nullable Player player) {
    Set<BlockPos> result = new HashSet<>();
    int active = 0;
    BlockPos cursor = pos.immutable();
    for (StateProperties.Part part : PARTS_TOP_DOWN) {
      BlockState blockState = level.getBlockState(cursor);
      if (rankRange().map(o -> !o.valid(blockState.getValue(StateProperties.GroveStone.RANK))).orElse(false)) {
        return Collections.emptySet();
      }
      if (!blockState.is(tag) || getPart(blockState) != part) {
        return Collections.emptySet();
      }
      if (isActive(blockState)) {
        active++;
      }
      result.add(cursor);
      cursor = cursor.below();
    }

    return switch (state) {
      case ANY -> result;
      case ACTIVE -> active == PARTS_TOP_DOWN.length ? result : Collections.emptySet();
      case INACTIVE -> active == 0 ? result : Collections.emptySet();
    };
  }

  public enum GroveStoneState implements StringRepresentable {
    ANY("any"),
    ACTIVE("active"),
    INACTIVE("inactive");

    public static final Codec<GroveStoneState> CODEC = StringRepresentable.fromEnum(GroveStoneState::values);

    private final String name;

    GroveStoneState(String name) {
      this.name = name;
    }

    @Override
    public String getSerializedName() {
      return name;
    }
  }
}
