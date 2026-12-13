package mysticmods.roots.condition;

import com.mojang.serialization.MapCodec;
import mysticmods.roots.api.RootsTags;
import mysticmods.roots.api.condition.ConditionIngredient;
import mysticmods.roots.api.condition.ICondition;
import mysticmods.roots.api.condition.ILevelCondition;
import mysticmods.roots.blockentity.PyreBlockEntity;
import mysticmods.roots.init.ModItems;
import mysticmods.roots.ritual.SummonCreaturesRitual;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public record SummonCreaturesCondition() implements ILevelCondition {

  private static final SummonCreaturesCondition INSTANCE = new SummonCreaturesCondition();
  public static final MapCodec<SummonCreaturesCondition> MAP_CODEC = MapCodec.unit(INSTANCE);

  public static SummonCreaturesCondition getInstance() {
    return INSTANCE;
  }

  @Override
  public boolean place(Level level, BlockPos position) {
    // It's technically not possible for it to be true
    return true;
  }

  @Override
  public Set<BlockPos> test(BlockPos pos, Level level, @Nullable Player player) {
    if (level.getBlockState(pos)
        .is(RootsTags.Blocks.PYRES) && level.getBlockEntity(pos) instanceof PyreBlockEntity be && SummonCreaturesRitual.checkSummonCreaturesRecipeCache(level, be) != null) {
      return Set.of(pos);
    } else {
      return Set.of();
    }
  }

  @Override
  public MapCodec<? extends ICondition> codec() {
    return MAP_CODEC;
  }

  @Override
  public List<ConditionIngredient> getIngredient(Holder<ICondition> condition) {
    List<ConditionIngredient> ingredients = new ArrayList<>();
    ingredients.add(new ConditionIngredient(condition, new ItemStack(ModItems.RITUAL_PEDESTAL)));
    ingredients.add(new ConditionIngredient(condition, new ItemStack(ModItems.REINFORCED_RITUAL_PEDESTAL)));
    return ingredients;
  }
}
