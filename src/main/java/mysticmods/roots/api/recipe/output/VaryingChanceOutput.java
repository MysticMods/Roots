package mysticmods.roots.api.recipe.output;

import net.minecraft.world.item.ItemStack;

public record VaryingChanceOutput (ItemStack output) implements VariableOutput {
  @Override
  public boolean varies() {
    return true;
  }

  @Override
  public VaryingChanceOutput copy() {
    return new VaryingChanceOutput(output.copy());
  }

  @Override
  public VaryingChanceOutput multiply(int amount) {
    var copy = output.copy();
    copy.setCount(output.getCount() * amount);
    return new VaryingChanceOutput(copy);
  }
}
