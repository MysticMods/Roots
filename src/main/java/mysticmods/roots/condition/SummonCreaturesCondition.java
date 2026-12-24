package mysticmods.roots.condition;

import com.mojang.serialization.MapCodec;
import mysticmods.roots.api.RootsAPI;
import mysticmods.roots.api.RootsTags;
import mysticmods.roots.api.condition.ConditionIngredient;
import mysticmods.roots.api.condition.ICondition;
import mysticmods.roots.api.condition.ILevelCondition;
import mysticmods.roots.block.RitualPedestalBlock;
import mysticmods.roots.blockentity.PedestalBlockEntity;
import mysticmods.roots.blockentity.PyreBlockEntity;
import mysticmods.roots.init.ModBlocks;
import mysticmods.roots.init.ModItems;
import mysticmods.roots.init.ResolvedRecipes;
import mysticmods.roots.recipe.pyre.SummonCreaturesRecipe;
import mysticmods.roots.ritual.SummonCreaturesRitual;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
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
    var state = ModBlocks.RITUAL_PEDESTAL.get().defaultBlockState();
    RecipeHolder<SummonCreaturesRecipe> recipe = ResolvedRecipes.SUMMON_CREATURES.getRandomRecipe(level, level.getRandom());
    if (recipe == null) {
      RootsAPI.LOG.error("Unable to find a Summon Creatures recipe.");
      return true;
    }

    var ingredients = recipe.value().getIngredients();

    var half = ingredients.size() / 2;

    for (int i = 0; i < ingredients.size(); i++) {
      int offset = i - half;
      var pos = position.relative(Direction.EAST, offset);
      level.setBlock(pos, state, 3);
      var items = ingredients.get(i).getItems();
      if (items.length == 0) {
        RootsAPI.LOG.error("Ingredient {} failed for recipe {}: {} was empty", i, recipe.id(), ingredients.get(i));
        continue;
      }
      if (level.getBlockEntity(pos) instanceof PedestalBlockEntity pbe) {
        pbe.setHeldItem(items[0].copy());
      }
    }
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
