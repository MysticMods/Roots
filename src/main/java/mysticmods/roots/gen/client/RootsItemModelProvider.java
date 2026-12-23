package mysticmods.roots.gen.client;

import mysticmods.roots.api.RootsAPI;
import mysticmods.roots.client.ClientSetup;
import mysticmods.roots.init.ModBlocks;
import mysticmods.roots.init.ModItems;
import mysticmods.roots.init.ModSpells;
import mysticmods.roots.item.TokenItem;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.model.generators.ItemModelBuilder;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.client.model.generators.loaders.ObjModelBuilder;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.joml.Vector3f;

import java.util.List;

@SuppressWarnings("DataFlowIssue")
public final class RootsItemModelProvider extends ItemModelProvider {
  public RootsItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
    super(output, RootsAPI.MODID, existingFileHelper);
  }

  @SuppressWarnings("deprecation")
  @Override
  protected void registerModels() {
    // BLOCKS

    simpleBlockItem(ModBlocks.RUNESTONE_TICKER.get());
    simpleBlockItem(ModBlocks.THATCH.get());
    simpleBlockItem(ModBlocks.RUNESTONE.get());
    simpleBlockItem(ModBlocks.MOSSY_RUNESTONE.get());
    simpleBlockItem(ModBlocks.CHISELED_RUNESTONE.get());
    simpleBlockItem(ModBlocks.RUNESTONE_BRICK.get());
    simpleBlockItem(ModBlocks.RUNESTONE_TILE.get());
    simpleBlockItem(ModBlocks.WARDSTONE.get());
    simpleBlockItem(ModBlocks.WARDSTONE_BRICK.get());
    simpleBlockItem(ModBlocks.WARDSTONE_TILE.get());
    simpleBlockItem(ModBlocks.CHISELED_WARDSTONE.get());
    simpleBlockItem(ModBlocks.SILVER_ORE.get());
    simpleBlockItem(ModBlocks.DEEPSLATE_SILVER_ORE.get());
    simpleBlockItem(ModBlocks.GRANITE_QUARTZ_ORE.get());
    simpleBlockItem(ModBlocks.RAW_SILVER_BLOCK.get());
    simpleBlockItem(ModBlocks.SILVER_BLOCK.get());
    simpleBlockItem(ModBlocks.WILDWOOD_LOG.get());
    simpleBlockItem(ModBlocks.STRIPPED_WILDWOOD_LOG.get());
    simpleBlockItem(ModBlocks.WILDWOOD_WOOD.get());
    simpleBlockItem(ModBlocks.STRIPPED_WILDWOOD_WOOD.get());
    simpleBlockItem(ModBlocks.WILDWOOD_PLANKS.get());
    basicItem(ModItems.WILDWOOD_SAPLING.get());
    basicItem(ModItems.STONEPETAL.get());
    simpleBlockItem(ModBlocks.WILDWOOD_LEAVES.get());
    simpleBlockItem(ModBlocks.RUNESTONE_STAIRS.get());
    simpleBlockItem(ModBlocks.RUNESTONE_BRICK_STAIRS.get());
    simpleBlockItem(ModBlocks.RUNESTONE_TILE_STAIRS.get());
    simpleBlockItem(ModBlocks.MOSSY_RUNESTONE_STAIRS.get());
    simpleBlockItem(ModBlocks.WARDSTONE_STAIRS.get());
    simpleBlockItem(ModBlocks.WARDSTONE_BRICK_STAIRS.get());
    simpleBlockItem(ModBlocks.WARDSTONE_TILE_STAIRS.get());
    simpleBlockItem(ModBlocks.WILDWOOD_STAIRS.get());
    simpleBlockItem(ModBlocks.RUNESTONE_SLAB.get());
    simpleBlockItem(ModBlocks.RUNESTONE_BRICK_SLAB.get());
    simpleBlockItem(ModBlocks.RUNESTONE_TILE_SLAB.get());
    simpleBlockItem(ModBlocks.MOSSY_RUNESTONE_SLAB.get());
    simpleBlockItem(ModBlocks.WARDSTONE_SLAB.get());
    simpleBlockItem(ModBlocks.WARDSTONE_BRICK_SLAB.get());
    simpleBlockItem(ModBlocks.WARDSTONE_TILE_SLAB.get());
    simpleBlockItem(ModBlocks.WILDWOOD_SLAB.get());
    simpleBlockItem(ModBlocks.FURNACE_AMPLIFIER.get());
    fenceInventory(ModBlocks.WILDWOOD_FENCE.getKey().location()
        .getPath(), modLoc("block/" + ModBlocks.WILDWOOD_PLANKS.getKey().location().getPath()));
    simpleBlockItem(ModBlocks.WILDWOOD_GATE.get());

    buttonInventory(ModBlocks.RUNESTONE_BUTTON.getKey().location()
        .getPath(), modLoc("block/" + ModBlocks.RUNESTONE.getKey().location().getPath()));
    buttonInventory(ModBlocks.RUNESTONE_BRICK_BUTTON.getKey().location()
        .getPath(), modLoc("block/" + ModBlocks.RUNESTONE_BRICK.getKey().location().getPath()));
    buttonInventory(ModBlocks.MOSSY_RUNESTONE_BUTTON.getKey().location()
        .getPath(), modLoc("block/" + ModBlocks.MOSSY_RUNESTONE.getKey().location().getPath()));
    buttonInventory(ModBlocks.RUNESTONE_TILE_BUTTON.getKey().location()
        .getPath(), modLoc("block/" + ModBlocks.RUNESTONE_TILE.getKey().location().getPath()));
    buttonInventory(ModBlocks.WARDSTONE_BUTTON.getKey().location()
        .getPath(), modLoc("block/" + ModBlocks.WARDSTONE.getKey().location().getPath()));
    buttonInventory(ModBlocks.WARDSTONE_BRICK_BUTTON.getKey().location()
        .getPath(), modLoc("block/" + ModBlocks.WARDSTONE_BRICK.getKey().location().getPath()));
    buttonInventory(ModBlocks.WARDSTONE_TILE_BUTTON.getKey().location()
        .getPath(), modLoc("block/" + ModBlocks.WARDSTONE_TILE.getKey().location().getPath()));
    buttonInventory(ModBlocks.WILDWOOD_BUTTON.getKey().location()
        .getPath(), modLoc("block/" + ModBlocks.WILDWOOD_PLANKS.getKey().location().getPath()));
    simpleBlockItem(ModBlocks.RUNESTONE_PRESSURE_PLATE.get());
    simpleBlockItem(ModBlocks.RUNESTONE_BRICK_PRESSURE_PLATE.get());
    simpleBlockItem(ModBlocks.MOSSY_RUNESTONE_PRESSURE_PLATE.get());
    simpleBlockItem(ModBlocks.RUNESTONE_TILE_PRESSURE_PLATE.get());
    simpleBlockItem(ModBlocks.WARDSTONE_PRESSURE_PLATE.get());
    simpleBlockItem(ModBlocks.WARDSTONE_BRICK_PRESSURE_PLATE.get());
    simpleBlockItem(ModBlocks.WARDSTONE_TILE_PRESSURE_PLATE.get());
    simpleBlockItem(ModBlocks.WILDWOOD_PRESSURE_PLATE.get());
    basicItem(ModItems.WILDWOOD_DOOR.get());
    withExistingParent(ModBlocks.WILDWOOD_TRAPDOOR.getKey().location()
        .toString(), modLoc("block/wildwood_trapdoor_bottom"));
    basicItem(ModItems.WILDWOOD_LADDER.get());
    wallInventory(ModBlocks.RUNESTONE_WALL.getKey().location().getPath(), modLoc("block/" + ModBlocks.RUNESTONE.getKey()
        .location().getPath()));
    wallInventory(ModBlocks.RUNESTONE_BRICK_WALL.getKey().location()
        .getPath(), modLoc("block/" + ModBlocks.RUNESTONE_BRICK.getKey().location().getPath()));
    wallInventory(ModBlocks.MOSSY_RUNESTONE_WALL.getKey().location()
        .getPath(), modLoc("block/" + ModBlocks.MOSSY_RUNESTONE.getKey().location().getPath()));
    wallInventory(ModBlocks.RUNESTONE_TILE_WALL.getKey().location()
        .getPath(), modLoc("block/" + ModBlocks.RUNESTONE_TILE.getKey().location().getPath()));
    wallInventory(ModBlocks.WARDSTONE_WALL.getKey().location()
        .getPath(), modLoc("block/" + ModBlocks.WARDSTONE.getKey().location().getPath()));
    wallInventory(ModBlocks.WARDSTONE_BRICK_WALL.getKey().location()
        .getPath(), modLoc("block/" + ModBlocks.WARDSTONE_BRICK.getKey().location().getPath()));
    wallInventory(ModBlocks.WARDSTONE_TILE_WALL.getKey().location()
        .getPath(), modLoc("block/" + ModBlocks.WARDSTONE_TILE.getKey().location().getPath()));
    simpleBlockItem(ModBlocks.ELEMENTAL_SOIL.get());
    simpleBlockItem(ModBlocks.AQUEOUS_SOIL.get());
    simpleBlockItem(ModBlocks.CAELIC_SOIL.get());
    simpleBlockItem(ModBlocks.MAGMATIC_SOIL.get());
    simpleBlockItem(ModBlocks.TERRAN_SOIL.get());
    simpleBlockItem(ModBlocks.ENCHANTED_TURF.get());
    withExistingParent(ModBlocks.RITUAL_PEDESTAL.getKey().location()
        .getPath(), modLoc("block/complex/ritual_pedestal"));
    withExistingParent(ModBlocks.REINFORCED_RITUAL_PEDESTAL.getKey().location()
        .getPath(), modLoc("block/complex/reinforced_ritual_pedestal"));
    withExistingParent(ModBlocks.CREEPING_GROVE_MOSS.getKey().location().getPath(), modLoc("block/moss"));
    withExistingParent(ModBlocks.HANGING_GROVE_MOSS.getKey().location()
        .getPath(), modLoc("block/complex/hanging_grove_moss"));
    withExistingParent(ModBlocks.WILD_ROOTS.getKey().location().getPath(), modLoc("block/complex/wild_roots"));
    withExistingParent(ModBlocks.GROVE_CRAFTER.getKey().location()
        .getPath(), modLoc("block/complex/grove_crafter_active"));
    withExistingParent(ModBlocks.GROVE_PEDESTAL.getKey().location().getPath(), modLoc("block/complex/grove_pedestal"));
    withExistingParent(ModBlocks.WILDWOOD_PEDESTAL.getKey().location()
        .getPath(), modLoc("block/complex/wildwood_pedestal"));
    withExistingParent(ModBlocks.DISPLAY_PEDESTAL.getKey().location()
        .getPath(), modLoc("block/complex/grove_pedestal"));
/*    withExistingParent(ModBlocks.GROWTH_AMPLIFIER.getKey().location()
        .getPath(), modLoc("block/complex/grove_amplifier"));*/
    // Wild roots are existing
    simpleBlockItem(ModBlocks.CREEPING_GROVE_MOSS.get());

    ResourceLocation inactive = ModItems.INACTIVE_GROVE_STONE.getId();
    withExistingParent(inactive.getPath(), inactive.withPrefix("block/").withSuffix("_inventory"));

    inventoryModel(ModBlocks.BAFFLECAP_BLOCK);
    inventoryModel(ModBlocks.ANIMATE_GROVE_STONE);
    inventoryModel(ModBlocks.TALL_WARDSTONE_PILLAR);
    inventoryModel(ModBlocks.SHORT_WARDSTONE_PILLAR);
    inventoryModel(ModBlocks.TALL_RUNESTONE_PILLAR);
    inventoryModel(ModBlocks.SHORT_RUNESTONE_PILLAR);
    inventoryModel(ModBlocks.WILD_GROVE_STONE);
    inventoryModel(ModBlocks.CULTIVATION_GROVE_STONE);
    inventoryModel(ModBlocks.UNITY_GROVE_STONE);
    inventoryModel(ModBlocks.ELEMENTAL_GROVE_STONE);
    inventoryModel(ModBlocks.TWILIGHT_GROVE_STONE);
    inventoryModel(ModBlocks.FUNGAL_GROVE_STONE);
    inventoryModel(ModBlocks.RED_FAIRY_HUT);
    inventoryModel(ModBlocks.BROWN_FAIRY_HUT);
    inventoryModel(ModBlocks.BAFFLECAP_FAIRY_HUT);
    inventoryModel(ModBlocks.CRIMSON_FAIRY_HUT);
    inventoryModel(ModBlocks.WARPED_FAIRY_HUT);

    simpleBlockItem(ModBlocks.INCENSE_BURNER.get());

    simpleBlockItem(ModBlocks.MORTAR.get());

/*    withExistingParent(ModBlocks.MORTAR.getKey().location().toString(),  RootsAPI.rl("block/complex/mortar_pestle"));*/
    simpleBlockItem(ModBlocks.PYRE.get());
    simpleBlockItem(ModBlocks.SOUL_PYRE.get());
    simpleBlockItem(ModBlocks.REINFORCED_PYRE.get());
    simpleBlockItem(ModBlocks.REINFORCED_SOUL_PYRE.get());
    simpleBlockItem(ModBlocks.DECORATIVE_PYRE.get());
    simpleBlockItem(ModBlocks.DECORATIVE_SOUL_PYRE.get());
    simpleBlockItem(ModBlocks.REINFORCED_DECORATIVE_PYRE.get());
    simpleBlockItem(ModBlocks.REINFORCED_DECORATIVE_SOUL_PYRE.get());
    simpleBlockItem(ModBlocks.UNENDING_BOWL.get());
    simpleBlockItem(ModBlocks.FUNGAL_TRANSMUTER.get());

    // Crops have no item models
    // Potted plants have no item models

    // ITEMS
    subfolder(ModItems.WILDROOT, "herbs");
    subfolder(ModItems.GROVE_MOSS, "herbs");
    subfolder(ModItems.CLOUD_BERRY, "herbs");
    subfolder(ModItems.DEWGONIA, "herbs");
    subfolder(ModItems.INFERNO_BULB, "herbs");
    subfolder(ModItems.STALICRIPE, "herbs");
    subfolder(ModItems.BAFFLECAP, "herbs");
    subfolder(ModItems.MOONGLOW, "herbs");
    subfolder(ModItems.PERESKIA, "herbs");
    subfolder(ModItems.SPIRITLEAF, "herbs");
    subfolder(ModItems.WILDEWHEET, "herbs");
    subfolder(ModItems.MOONGLOW_SEEDS, "herbs");
    subfolder(ModItems.PERESKIA_BULB, "herbs");
    subfolder(ModItems.SPIRITLEAF_SEEDS, "herbs");
    subfolder(ModItems.WILDEWHEET_SEEDS, "herbs");
    subfolder(ModItems.GROVE_SPORES, "herbs");
    basicItem(ModItems.AUBERGINE_SEEDS.get());

    basicItem(ModItems.CARAPACE.get());
    basicItem(ModItems.PELT.get());
    basicItem(ModItems.ANTLERS.get());
    basicItem(ModItems.VENISON.get());
    basicItem(ModItems.COOKED_VENISON.get());
    basicItem(ModItems.RAW_SQUID.get());
    basicItem(ModItems.COOKED_SQUID.get());
    basicItem(ModItems.ASSORTED_SEEDS.get());
    basicItem(ModItems.COOKED_SEEDS.get());
    basicItem(ModItems.COOKED_BEETROOT.get());
    basicItem(ModItems.COOKED_CARROT.get());
    basicItem(ModItems.AUBERGINE.get());
    basicItem(ModItems.COOKED_AUBERGINE.get());
    basicItem(ModItems.STUFFED_AUBERGINE.get());
    basicItem(ModItems.AUBERGINE_SALAD.get());
    basicItem(ModItems.BEETROOT_SALAD.get());
    basicItem(ModItems.STEWED_EGGPLANT.get());
    basicItem(ModItems.APPLE_CORDIAL.get());
    basicItem(ModItems.CACTUS_SYRUP.get());
    basicItem(ModItems.DANDELION_CORDIAL.get());
    basicItem(ModItems.LILAC_CORDIAL.get());
    basicItem(ModItems.PEONY_CORDIAL.get());
    basicItem(ModItems.ROSE_CORDIAL.get());
    basicItem(ModItems.VINEGAR.get());
    basicItem(ModItems.VEGETABLE_JUICE.get());
    basicItem(ModItems.INK_BOTTLE.get());
    basicItem(ModItems.COOLDOWN.get());

    subfolder(ModItems.SYLVAN_POUCH, "pouches");
    subfolder(ModItems.CREATIVE_POUCH, "pouches");

    ModelFile generated = new ModelFile.UncheckedModelFile(mcLoc("item/generated"));
    ModelFile coloured = getBuilder("roots:herb_pouch_coloured")
        .parent(new ModelFile.UncheckedModelFile("item/generated"))
        .texture("layer0", modLoc("item/pouches/herb_pouch_main_layer"))
        .texture("layer1", modLoc("item/pouches/herb_pouch_clasp_layer"));
    getBuilder("roots:herb_pouch").parent(generated)
        .texture("layer0", modLoc("item/pouches/herb_pouch")).override().predicate(ClientSetup.UNDYED, 1)
        .model(coloured).end();
    coloured = getBuilder("roots:apothecary_pouch_coloured")
        .parent(new ModelFile.UncheckedModelFile("item/generated"))
        .texture("layer0", modLoc("item/pouches/apothecary_pouch_main_layer"))
        .texture("layer1", modLoc("item/pouches/apothecary_pouch_clasp_layer"));
    getBuilder("roots:apothecary_pouch").parent(generated)
        .texture("layer0", modLoc("item/pouches/apothecary_pouch")).override().predicate(ClientSetup.UNDYED, 1)
        .model(coloured).end();
    coloured = getBuilder("roots:component_pouch_coloured")
        .parent(new ModelFile.UncheckedModelFile("item/generated"))
        .texture("layer0", modLoc("item/pouches/component_pouch_main_layer"))
        .texture("layer1", modLoc("item/pouches/component_pouch_clasp_layer"));
    getBuilder("roots:component_pouch").parent(generated)
        .texture("layer0", modLoc("item/pouches/component_pouch")).override().predicate(ClientSetup.UNDYED, 1)
        .model(coloured).end();

    ModelFile undyed = getBuilder("roots:sylvan_pouch_undyed")
        .parent(generated)
        .texture("layer0", modLoc("item/pouches/sylvan_pouch_main_layer"));

    ItemModelBuilder.OverrideBuilder base = getBuilder("roots:sylvan_pouch")
        .parent(generated)
        .texture("layer0", modLoc("item/pouches/sylvan_pouch")).override();

    // Generate one override + model per DyeColor
    for (DyeColor color : DyeColor.values()) {
      String colorName = color.getName(); // e.g., "red", "light_blue"
      String modelName = "roots:sylvan_pouch_" + colorName;

      ModelFile colored = getBuilder(modelName)
          .parent(generated)
          .texture("layer0", modLoc("item/pouches/sylvan_pouch_main_layer"))
          .texture("layer1", modLoc("item/pouches/strings/" + colorName));

      base = base
          .predicate(ClientSetup.STRING_COLOR, color.getId() / 16f)
          .model(colored)
          .end().override();
    }

    base.predicate(ClientSetup.UNDYED, 1)
        .model(undyed)
        .end();


    subfolder(ModItems.COOKED_PERESKIA, "food");
    subfolder(ModItems.FLOUR, "food");
    subfolder(ModItems.WILDEWHEET_BREAD, "food");
    subfolder(ModItems.WILDROOT_STEW, "food");

    handheld(ModItems.FIRE_STARTER, "tools");
    handheld(ModItems.GRAMARY, "tools");
    subfolder(ModItems.LIVING_ARROW, "tools");
    handheld(ModItems.LIVING_AXE, "tools");
    handheld(ModItems.LIVING_HOE, "tools");
    handheld(ModItems.LIVING_PICKAXE, "tools");
    handheld(ModItems.LIVING_SHOVEL, "tools");
    handheld(ModItems.LIVING_SWORD, "tools");

    handheld(ModItems.PESTLE, "tools");
    handheld(ModItems.WARDED_AXE, "tools");
    handheld(ModItems.WARDED_PICKAXE, "tools");
    handheld(ModItems.WARDED_DAGGER, "tools");
    handheld(ModItems.WARDED_HOE, "tools");
    handheld(ModItems.WARDED_PICKAXE, "tools");
    handheld(ModItems.WARDED_SHOVEL, "tools");
    handheld(ModItems.WARDED_SWORD, "tools");
    handheld(ModItems.RUNIC_SHEARS, "tools");

    ModelFile handheld = new ModelFile.UncheckedModelFile(mcLoc("item/handheld"));
    getBuilder(ModItems.STAFF.getKey().location().toString()).parent(handheld)
        .texture("layer0", modLoc("item/tools/staff")).texture("layer1", modLoc("item/tools/staff_petal_1"))
        .texture("layer2", modLoc("item/tools/staff_petal_2"));
    getBuilder(ModItems.CREATIVE_STAFF.getKey().location().toString()).parent(handheld)
        .texture("layer0", modLoc("item/tools/staff")).texture("layer1", modLoc("item/tools/staff_petal_1"))
        .texture("layer2", modLoc("item/tools/staff_petal_2"));

    subfolder(ModItems.WILDWOOD_BOW, "tools");
    subfolder(ModItems.WILDWOOD_QUIVER, "tools");
    handheld(ModItems.WOODEN_SHEARS, "tools");

    subfolder(ModItems.ALERTNESS_CHARM, "charms");
    subfolder(ModItems.HOMESICKNESS_CHARM, "charms");

    handheldItem(ModItems.WOODEN_KNIFE.get());
    handheldItem(ModItems.STONE_KNIFE.get());
    handheldItem(ModItems.COPPER_KNIFE.get());
    handheldItem(ModItems.IRON_KNIFE.get());
    handheldItem(ModItems.GOLDEN_KNIFE.get());
    handheldItem(ModItems.SILVER_KNIFE.get());
    handheldItem(ModItems.DIAMOND_KNIFE.get());
    handheldItem(ModItems.NETHERITE_KNIFE.get());

    subfolder(ModItems.RELIQUARY, "containers");
    subfolder(ModItems.SPIRIT_BAG, "containers");

    subfolder(ModItems.SYLVAN_LEATHER, "resources");
    subfolder(ModItems.GLASS_EYE, "resources");
    subfolder(ModItems.LIFE_ESSENCE, "resources");
    subfolder(ModItems.MYSTIC_FEATHER, "resources");
    subfolder(ModItems.RUNIC_DUST, "resources");
    subfolder(ModItems.STRANGE_OOZE, "resources");

    basicItem(ModItems.ANTLER_HAT.get());
    basicItem(ModItems.BEETLE_HELMET.get());
    basicItem(ModItems.BEETLE_CHESTPLATE.get());
    basicItem(ModItems.BEETLE_LEGGINGS.get());
    basicItem(ModItems.BEETLE_BOOTS.get());

    basicItem(ModItems.RAW_SILVER.get());
    basicItem(ModItems.SILVER_INGOT.get());
    basicItem(ModItems.SILVER_NUGGET.get());
    basicItem(ModItems.SILVER_STATER.get());
    basicItem(ModItems.COPPER_NUGGET.get());

    handheldItem(ModItems.COPPER_AXE.get());
    handheldItem(ModItems.COPPER_HOE.get());
    handheldItem(ModItems.COPPER_PICKAXE.get());
    handheldItem(ModItems.COPPER_SHOVEL.get());
    handheldItem(ModItems.COPPER_SWORD.get());
    basicItem(ModItems.COPPER_HELMET.get());
    basicItem(ModItems.COPPER_CHESTPLATE.get());
    basicItem(ModItems.COPPER_LEGGINGS.get());
    basicItem(ModItems.COPPER_BOOTS.get());

    spawnEggItem(ModItems.BEETLE_SPAWN_EGG.get());
    spawnEggItem(ModItems.JERBOA_SPAWN_EGG.get());
    spawnEggItem(ModItems.DEER_SPAWN_EGG.get());
    spawnEggItem(ModItems.FENNEC_SPAWN_EGG.get());
    spawnEggItem(ModItems.GREEN_SPROUT_SPAWN_EGG.get());
    spawnEggItem(ModItems.TAN_SPROUT_SPAWN_EGG.get());
    spawnEggItem(ModItems.RED_SPROUT_SPAWN_EGG.get());
    spawnEggItem(ModItems.PURPLE_SPROUT_SPAWN_EGG.get());
    spawnEggItem(ModItems.SNOW_SPROUT_SPAWN_EGG.get());
    spawnEggItem(ModItems.MELODY_SPROUT_SPAWN_EGG.get());
    spawnEggItem(ModItems.OWL_SPAWN_EGG.get());
    spawnEggItem(ModItems.DUCK_SPAWN_EGG.get());

    BuiltInRegistries.ITEM.entrySet().forEach(entry -> {
      Item item = entry.getValue();
      if (entry.getKey().location().getNamespace().equals(RootsAPI.MODID)) {
        if (item instanceof TokenItem.SpellTokenItem) {
          if (!item.builtInRegistryHolder().is(ModItems.SPELL_GROWTH_INFUSION)) {
            spell(item.builtInRegistryHolder());
          }
        } else if (item instanceof TokenItem.RitualTokenItem) {
          ritual(item.builtInRegistryHolder());
        } else if (item instanceof TokenItem.GroveTokenItem) {
          grove(item.builtInRegistryHolder());
        }
      }
    });

    var growth_infusion = ModSpells.GROWTH_INFUSION.getKey().location();
    var growth_infusion_builder = getBuilder(growth_infusion.toString())
        .parent(new ModelFile.UncheckedModelFile("item/generated"))
        .texture("layer0", growth_infusion.withPrefix("item/spells/"));

    // TODO: 0.5f is a magic number
    growth_infusion_builder.override().predicate(ClientSetup.SPELL_PREDICATE, 0.5f)
        .model(getBuilder(growth_infusion.withSuffix("/rampant_growth").withPrefix("item/")
            .toString()).parent(new ModelFile.UncheckedModelFile("item/generated"))
            .texture("layer0", RootsAPI.rl("item/spells/rampant_growth"))).end();

    getBuilder("roots:gift_box").parent(new ModelFile.UncheckedModelFile("item/generated"))
        .texture("layer0", modLoc("item/gift_box"));

    getBuilder("roots:geas").parent(new ModelFile.UncheckedModelFile("item/generated"))
        .texture("layer0", modLoc("item/geas"));

    getBuilder("roots:no_grove_stone").parent(new ModelFile.UncheckedModelFile("item/generated"))
        .texture("layer0", modLoc("item/no_grove_stone"));

    for (Holder<Block> headBlock : List.of(ModBlocks.HUSK_HEAD, ModBlocks.DROWNED_HEAD, ModBlocks.ZOMBIE_VILLAGER_HEAD, ModBlocks.ZOMBIFIED_PIGLIN_HEAD, ModBlocks.BOGGED_SKULL, ModBlocks.STRAY_SKULL, ModBlocks.ENDERMAN_HEAD, ModBlocks.WITCH_HEAD, ModBlocks.PILLAGER_HEAD, ModBlocks.ILLUSIONER_HEAD, ModBlocks.PIGLIN_BRUTE_HEAD, ModBlocks.VILLAGER_HEAD, ModBlocks.WANDERING_TRADER_HEAD, ModBlocks.IRON_GOLEM_HEAD)) {
      withExistingParent(headBlock.getKey().location().toString(), modLoc("item/template_skull"));
    }

    getBuilder(ModItems.OVERGROWTH_CONDITION.getId().toString()).parent(getExistingFile(modLoc("block/overgrowth_condition")));
    getBuilder(ModItems.WILDROOT_GROWTH_CONDITION.getId().toString()).parent(getExistingFile(modLoc("block/wildroot_growth_condition")));
    getBuilder(ModBlocks.DECORATIVE_ANTLERS.getId().getPath())
        .parent(getExistingFile(mcLoc("block/block")))
        .customLoader(ObjModelBuilder::begin)
        .modelLocation(modLoc("models/block/antlers.obj"))
        .flipV(true)
        .end()
        .guiLight(BlockModel.GuiLight.FRONT)
        .texture("antlers", modLoc("block/antlers"))
        .texture("particle", modLoc("block/antlers")).rootTransforms()
        .translation(new Vector3f(-0.45875f, -0.03125f, 0f)).end()
        .transforms()
        .transform(ItemDisplayContext.GUI)
        .rotation(0, 90, 0).scale(1.0f).end()
        .transform(ItemDisplayContext.GROUND)
        .rotation(0, 90, 0).translation(0, 3, 0).scale(0.5f).end()
        .transform(ItemDisplayContext.FIXED)
        .rotation(0, -90, 0).scale(0.75f).end()
        .transform(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND)
        .rotation(0, 70, 0).scale(0.6f).end()
        .transform(ItemDisplayContext.FIRST_PERSON_LEFT_HAND)
        .rotation(0, 70, 0).scale(0.6f).end()
        .transform(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND)
        .rotation(75, 90, 0).translation(0, 2.5f, 0).scale(0.5f).end()
        .transform(ItemDisplayContext.THIRD_PERSON_LEFT_HAND)
        .rotation(75, 90, 0).translation(0, 2.5f, 0).scale(0.5f).end()
        .end();
  }

  @SuppressWarnings("UnusedReturnValue")
  public ItemModelBuilder inventoryModel(Holder<Block> parent) {
    ResourceLocation item = parent.getKey().location();
    return withExistingParent(item.getPath(), item.withPrefix("block/").withSuffix("_inventory"));
  }

  @SuppressWarnings("UnusedReturnValue")
  public ItemModelBuilder subfolder(Holder<Item> itemHolder, String subfolder) {
    ResourceLocation item = itemHolder.getKey().location();
    return getBuilder(item.toString())
        .parent(new ModelFile.UncheckedModelFile("item/generated"))
        .texture("layer0", ResourceLocation.fromNamespaceAndPath(item.getNamespace(), "item/" + subfolder + "/" + item.getPath()));
  }

  public ItemModelBuilder handheld(Holder<Item> itemHolder, String subfolder) {
    ResourceLocation item = itemHolder.getKey().location();
    return getBuilder(item.toString())
        .parent(new ModelFile.UncheckedModelFile("item/handheld"))
        .texture("layer0", ResourceLocation.fromNamespaceAndPath(item.getNamespace(), "item/" + subfolder + "/" + item.getPath()));
  }

  public ItemModelBuilder spell(Holder<Item> itemHolder) {
    ResourceLocation item = itemHolder.getKey().location();
    String spellLocation = "item/spells/" + item.getPath(); //.replace("spell_", "");
    return getBuilder(item.toString())
        .parent(new ModelFile.UncheckedModelFile("item/generated"))
        .texture("layer0", ResourceLocation.fromNamespaceAndPath(item.getNamespace(), spellLocation));
  }

  public ItemModelBuilder ritual(Holder<Item> itemHolder) {
    ResourceLocation item = itemHolder.getKey().location();
    String spellLocation = "item/rituals/" + item.getPath(); //.replace("ritual_", "");
    return getBuilder(item.toString())
        .parent(new ModelFile.UncheckedModelFile("item/generated"))
        .texture("layer0", ResourceLocation.fromNamespaceAndPath(item.getNamespace(), spellLocation));
  }

  public ItemModelBuilder grove(Holder<Item> itemHolder) {
    ResourceLocation item = itemHolder.getKey().location();
    String groveLocation = "item/groves/" + item.getPath(); //.replace("grove_", "");
    return getBuilder(item.toString())
        .parent(new ModelFile.UncheckedModelFile("item/generated"))
        .texture("layer0", ResourceLocation.fromNamespaceAndPath(item.getNamespace(), groveLocation));
  }
}
