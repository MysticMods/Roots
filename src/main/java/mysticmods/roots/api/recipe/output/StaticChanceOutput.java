package mysticmods.roots.api.recipe.output;

import net.minecraft.world.item.ItemStack;

public record StaticChanceOutput(ItemStack output, float chance) implements VariableOutput {
  public StaticChanceOutput(ItemStack output, float chance) {
    this.output = output;
    this.chance = chance;
    if (this.chance > 1) {
      throw new IllegalArgumentException("Invalid chance for a chance output: " + this.chance);
    }
  }

  @Override
  public StaticChanceOutput copy() {
    return new StaticChanceOutput(output.copy(), chance);
  }

  @Override
  public StaticChanceOutput multiply(int value) {
    ItemStack newStack = output.copy();
    newStack.setCount(newStack.getCount() * value);
    return new StaticChanceOutput(newStack, chance);
  }


}
