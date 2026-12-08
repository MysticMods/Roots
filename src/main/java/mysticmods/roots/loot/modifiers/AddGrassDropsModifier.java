package mysticmods.roots.loot.modifiers;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import org.jetbrains.annotations.NotNull;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class AddGrassDropsModifier extends LootModifier {
  private static final Set<ResourceLocation> LOADED_GRASS_MODIFIERS = new HashSet<>();

  public static Set<ResourceLocation> getLoadedGrassModifiers () {
    return LOADED_GRASS_MODIFIERS;
  }

  private final Holder<Item> dropItem;
  private final ResourceLocation id;

  public AddGrassDropsModifier(ResourceLocation id, LootItemCondition[] conditionsIn, Holder<Item> item) {
    super(conditionsIn);
    this.dropItem = item;
    this.id = id;
    LOADED_GRASS_MODIFIERS.add(id);
  }

  @NotNull
  @Override
  protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
    if (generatedLoot.isEmpty()) {
      generatedLoot.add(new ItemStack(dropItem));
    }
    return generatedLoot;
  }

  public Holder<Item> getDropItem() {
    return dropItem;
  }

  public ResourceLocation getId() {
    return id;
  }

  @Override
  public MapCodec<? extends IGlobalLootModifier> codec() {
    return CODEC;
  }

  public static final MapCodec<AddGrassDropsModifier> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(ResourceLocation.CODEC.fieldOf("id")
              .forGetter(AddGrassDropsModifier::getId),
          IGlobalLootModifier.LOOT_CONDITIONS_CODEC.fieldOf("conditions").forGetter(glm -> glm.conditions),
          ItemStack.ITEM_NON_AIR_CODEC.fieldOf("item").forGetter(AddGrassDropsModifier::getDropItem))
      .apply(instance, AddGrassDropsModifier::new));

  public static class Clearer extends SimpleJsonResourceReloadListener {
    protected static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    public static final Clearer INSTANCE = new Clearer();

    public static Clearer getInstance() {
      return INSTANCE;
    }

    public Clearer() {
      super(GSON, "recipes");
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> object, ResourceManager resourceManager, ProfilerFiller profiler) {
      LOADED_GRASS_MODIFIERS.clear();
    }
  }
}

