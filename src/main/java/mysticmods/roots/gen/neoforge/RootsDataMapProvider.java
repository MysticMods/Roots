package mysticmods.roots.gen.neoforge;

import mysticmods.roots.api.RootsAPI;
import mysticmods.roots.api.RootsTags;
import mysticmods.roots.api.action.GroveReputation;
import mysticmods.roots.api.action.GroveReputationEntry;
import mysticmods.roots.api.datamap.*;
import mysticmods.roots.api.grove.Symmetry;
import mysticmods.roots.api.grove.power.generator.BlockGenerationInfo;
import mysticmods.roots.api.grove.power.generator.EntityGenerationInfo;
import mysticmods.roots.api.grove.power.generator.SimpleBlockGenerator;
import mysticmods.roots.api.grove.power.generator.SimpleEntityGenerator;
import mysticmods.roots.api.herb.CostInstance;
import mysticmods.roots.api.herb.Herb;
import mysticmods.roots.api.modifier.SpellModifier;
import mysticmods.roots.api.registry.RootsRegistries;
import mysticmods.roots.api.ritual.Ritual;
import mysticmods.roots.api.spell.Spell;
import mysticmods.roots.block.crop.FourStageCropBlock;
import mysticmods.roots.block.crop.ThreeStageCropBlock;
import mysticmods.roots.growth.GrowthRecord;
import mysticmods.roots.growth.HarvestRecord;
import mysticmods.roots.init.*;
import mysticmods.roots.mixin.accessor.AccessorMixinCropBlock;
import mysticmods.roots.test.entity.EntityTagTest;
import mysticmods.roots.test.entity.TamedEntityTest;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.DataMapProvider;
import net.neoforged.neoforge.registries.datamaps.builtin.Compostable;
import net.neoforged.neoforge.registries.datamaps.builtin.FurnaceFuel;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

@SuppressWarnings("deprecation")
public final class RootsDataMapProvider extends DataMapProvider {
  public RootsDataMapProvider(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> lookupProvider) {
    super(packOutput, lookupProvider);
  }

  @Override
  protected void gather(HolderLookup.Provider provider) {
    Builder<CostInstance, Spell> builder = builder(DataMaps.SPELL_COST_DATA)
        .replace(false);

    RootsRegistries.SPELLS.stream().forEach(spell -> {
      if (!spell.is(RootsTags.Spells.INVALID)) {
        builder.add(spell.builtInRegistryHolder(), spell.getDefaultCosts(), false);
      }
    });

    Builder<Herb, Item> builder2 = builder(DataMaps.HERB_ITEM_DATA)
        .replace(false);

    RootsRegistries.HERBS.stream().forEach(herb -> {
      builder2.add(herb.getItem(), herb, false);
    });

    Builder<CostInstance, SpellModifier> builder3 = builder(DataMaps.SPELL_MODIFIER_COST_DATA)
        .replace(false);

    RootsRegistries.SPELL_MODIFIERS.stream().forEach(modifier -> {
      builder3.add(modifier.builtInRegistryHolder(), modifier.getDefaultCosts(), false);
    });

    Builder<PropertyDataMap, Spell> builder4 = builder(DataMaps.SPELL_PROPERTY_DATA)
        .replace(false);
    RootsRegistries.SPELLS.stream().forEach(spell -> {
      if (!spell.is(RootsTags.Spells.INVALID)) {
        builder4.add(spell.builtInRegistryHolder(), new PropertyDataMap(spell.getProperties()), false);
      }
    });

    Builder<PropertyDataMap, Ritual> builder5 = builder(DataMaps.RITUAL_PROPERTY_DATA)
        .replace(false);

    RootsRegistries.RITUALS.stream().forEach(ritual -> {
      builder5.add(ritual.builtInRegistryHolder(), new PropertyDataMap(ritual.getProperties()), false);
    });

    Builder<Compostable, Item> builder9 = builder(NeoForgeDataMaps.COMPOSTABLES).replace(false);
    builder9.add(ModItems.WILDWOOD_LEAVES, new Compostable(0.3f), false);
    builder9.add(ModItems.WILDWOOD_SAPLING, new Compostable(0.6f), false);
    builder9.add(ModItems.AUBERGINE_SEEDS, new Compostable(0.3f, true), false);
    builder9.add(ModItems.PERESKIA_BULB, new Compostable(0.3f, true), false);
    builder9.add(ModItems.SPIRITLEAF_SEEDS, new Compostable(0.3f, true), false);
    builder9.add(ModItems.MOONGLOW_SEEDS, new Compostable(0.3f, true), false);
    builder9.add(ModItems.WILDEWHEET_SEEDS, new Compostable(0.3f, true), false);
    builder9.add(ModItems.GROVE_SPORES, new Compostable(0.3f, true), false);

    builder9.add(ModItems.COOKED_PERESKIA, new Compostable(0.3f, false), false);
    builder9.add(ModItems.ASSORTED_SEEDS, new Compostable(0.3f, false), false);
    builder9.add(ModItems.COOKED_SEEDS, new Compostable(0.3f, false), false);
    builder9.add(ModItems.AUBERGINE, new Compostable(0.65f, true), false);
    builder9.add(ModItems.STUFFED_AUBERGINE, new Compostable(1f, false), false);
    builder9.add(ModItems.COOKED_AUBERGINE, new Compostable(0.95f, true), false);
    builder9.add(ModItems.COOKED_BEETROOT, new Compostable(0.65f, true), false);
    builder9.add(ModItems.COOKED_CARROT, new Compostable(0.65f, true), false);
    builder9.add(ModItems.FLOUR, new Compostable(0.65f, true), false);
    builder9.add(ModItems.WILDEWHEET_BREAD, new Compostable(1f, true), false);

    builder9.add(ModItems.WILDROOT, new Compostable(0.4f, true), false);
    builder9.add(ModItems.CLOUD_BERRY, new Compostable(0.9f, true), false);
    builder9.add(ModItems.INFERNO_BULB, new Compostable(0.9f, true), false);
    builder9.add(ModItems.STALICRIPE, new Compostable(0.9f, true), false);
    builder9.add(ModItems.DEWGONIA, new Compostable(0.9f, true), false);
    builder9.add(ModItems.GROVE_MOSS, new Compostable(0.4f, true), false);
    builder9.add(ModItems.BAFFLECAP, new Compostable(0.9f, true), false);
    builder9.add(ModItems.BAFFLECAP_BLOCK, new Compostable(0.5f, true), false);
    builder9.add(ModItems.SPIRITLEAF, new Compostable(0.9f, true), false);
    builder9.add(ModItems.MOONGLOW, new Compostable(0.9f, true), false);
    builder9.add(ModItems.WILDEWHEET, new Compostable(0.9f, true), false);
    builder9.add(ModItems.PERESKIA, new Compostable(0.9f, true), false);

    builder9.add(ModItems.STONEPETAL, new Compostable(0.65f, false), false);

    // TODO: Recalculate all of these
    Builder<FurnaceFuel, Item> builder10 = builder(NeoForgeDataMaps.FURNACE_FUELS).replace(false);
    builder10.add(ModItems.THATCH, new FurnaceFuel(300), false);
    builder10.add(ModItems.WILDWOOD_PEDESTAL, new FurnaceFuel(300), false);
    builder10.add(ModItems.GROVE_PEDESTAL, new FurnaceFuel(300), false);
    builder10.add(ModItems.DISPLAY_PEDESTAL, new FurnaceFuel(300), false);
    /*    builder10.add(ModItems.GROWTH_AMPLIFIER, new FurnaceFuel(300), false);*/
    builder10.add(ModItems.INFERNO_BULB, new FurnaceFuel(600), false);
    builder10.add(ModItems.MAGMATIC_SOIL, new FurnaceFuel(900), false);
    builder10.add(ModItems.WILDWOOD_PLANKS, new FurnaceFuel(300), false);
    builder10.add(ModItems.WILDWOOD_LOG, new FurnaceFuel(300), false);
    builder10.add(ModItems.WILDWOOD_WOOD, new FurnaceFuel(300), false);
    builder10.add(ModItems.STRIPPED_WILDWOOD_LOG, new FurnaceFuel(300), false);
    builder10.add(ModItems.STRIPPED_WILDWOOD_WOOD, new FurnaceFuel(300), false);
    builder10.add(ModItems.WILDWOOD_FENCE, new FurnaceFuel(300), false);
    builder10.add(ModItems.WILDWOOD_GATE, new FurnaceFuel(300), false);
    builder10.add(ModItems.WILDWOOD_PEDESTAL, new FurnaceFuel(100), false);
    builder10.add(ModItems.WILDWOOD_DOOR, new FurnaceFuel(200), false);
    builder10.add(ModItems.WILDWOOD_TRAPDOOR, new FurnaceFuel(300), false);
    builder10.add(ModItems.WILDWOOD_BUTTON, new FurnaceFuel(100), false);
    builder10.add(ModItems.WILDWOOD_STAIRS, new FurnaceFuel(300), false);
    builder10.add(ModItems.WILDWOOD_SLAB, new FurnaceFuel(150), false);
    builder10.add(ModItems.GROVE_PEDESTAL, new FurnaceFuel(100), false);
    builder10.add(ModItems.THATCH, new FurnaceFuel(100), false);
    builder10.add(ModItems.STAFF, new FurnaceFuel(900), false);
    builder10.add(ModItems.WOODEN_SHEARS, new FurnaceFuel(1500), false);
    builder10.add(ModItems.WILDWOOD_LADDER, new FurnaceFuel(300), false);
    builder10.add(ModItems.FIRE_STARTER, new FurnaceFuel(90), false);

    var builder14 = builder(DataMaps.SPROUT_BREEDING_ITEM_CHANCE);
    // Requires finding a world-generated crop
    builder14.add(Items.BEETROOT_SEEDS.builtInRegistryHolder(), List.of(
        new SproutGift(RootsTags.Entities.NORMAL_SPROUTS, 40)
    ), false);
    // Super-easy to find
    builder14.add(Items.WHEAT_SEEDS.builtInRegistryHolder(), List.of(
        new SproutGift(RootsTags.Entities.NORMAL_SPROUTS, 5)
    ), false);
    // Craftable from melons, requires finding a jungle
    builder14.add(Items.MELON_SEEDS.builtInRegistryHolder(), List.of(
        new SproutGift(RootsTags.Entities.NORMAL_SPROUTS, 20)
    ), false);
    // Requires finding a jungle
    builder14.add(Items.COCOA_BEANS.builtInRegistryHolder(), List.of(
        new SproutGift(RootsTags.Entities.NORMAL_SPROUTS, 40)
    ), false);
    // Craftable from pumpkins, easily found
    builder14.add(Items.PUMPKIN_SEEDS.builtInRegistryHolder(), List.of(
        new SproutGift(RootsTags.Entities.NORMAL_SPROUTS, 10)
    ), false);
    // Requires finding a potato crop or potato in a whatever
    builder14.add(Items.POTATO.builtInRegistryHolder(), List.of(
        new SproutGift(RootsTags.Entities.NORMAL_SPROUTS, 50)
    ), false);
    // Requires finding a carrot crop or a carrot in a whatever
    builder14.add(Items.CARROT.builtInRegistryHolder(), List.of(
        new SproutGift(RootsTags.Entities.NORMAL_SPROUTS, 40)
    ), false);

    // Requires specific crafting recipes
    SproutGift rootsHerbs = new SproutGift(RootsTags.Entities.SPROUTS, 40);

    builder14.add(ModItems.MOONGLOW_SEEDS, List.of(rootsHerbs), false);
    builder14.add(ModItems.SPIRITLEAF_SEEDS, List.of(rootsHerbs), false);
    builder14.add(ModItems.WILDEWHEET_SEEDS, List.of(rootsHerbs), false);
    builder14.add(ModItems.BAFFLECAP, List.of(rootsHerbs), false);

    // These should be exceptionally rare
    builder14.add(Items.TORCHFLOWER_SEEDS.builtInRegistryHolder(), List.of(
        new SproutGift(RootsTags.Entities.SPROUTS, 8)
    ), false);
    builder14.add(Items.PITCHER_POD.builtInRegistryHolder(), List.of(
        new SproutGift(RootsTags.Entities.SPROUTS, 8)
    ), false);

    // Nether-based plants
    List<SproutGift> nether = List.of(
        new SproutGift(RootsTags.Entities.NORMAL_SPROUTS, 10),
        new SproutGift(RootsTags.Entities.SPECIAL_SPROUTS, 30)
    );
    builder14.add(Items.CRIMSON_FUNGUS.builtInRegistryHolder(), nether, false);
    builder14.add(Items.WARPED_FUNGUS.builtInRegistryHolder(), nether, false);
    builder14.add(Items.NETHER_WART.builtInRegistryHolder(), nether, false);

    // Rarer plants
    builder14.add(Items.KELP.builtInRegistryHolder(), List.of(
        new SproutGift(RootsTags.Entities.NORMAL_SPROUTS, 20)
    ), false);

    // Super rare plants
    builder14.add(Items.CHORUS_FLOWER.builtInRegistryHolder(), List.of(
        new SproutGift(RootsTags.Entities.NORMAL_SPROUTS, 5),
        new SproutGift(RootsTags.Entities.SPECIAL_SPROUTS, 15)
    ), false);

    // Growth records!
    var builder15 = builder(DataMaps.GROWTH_RECORDS);
    var builder16 = builder(DataMaps.HARVEST_RECORDS);
    var builder17 = builder(DataMaps.STEM_BLOCKS);

    int AGE_SEVEN_TICKS = 2;
    int AGE_THREE_TICKS = 4;
    int SAPLING_TICKS = 4;

    // TODO: It does actually need to care about height
    builder15.add(Blocks.BAMBOO_SAPLING.builtInRegistryHolder(), new GrowthRecord(Blocks.BAMBOO_SAPLING, Optional.empty(), -1, SAPLING_TICKS, ModTests.ALWAYS_CAN_GROW_UP.get(), ModTests.LIGHT_ABOVE_EIGHT.get()), false);
    builder15.add(Blocks.BAMBOO.builtInRegistryHolder(), new GrowthRecord(Blocks.BAMBOO, Optional.empty(), 1, AGE_THREE_TICKS, ModTests.ALWAYS_CAN_GROW_UP.get(), ModTests.LIGHT_ABOVE_EIGHT.get()), false);
    builder16.add(Blocks.BAMBOO.builtInRegistryHolder(), new HarvestRecord(Blocks.BAMBOO, Optional.empty(), Optional.empty(), -1, ModTests.CAN_HARVEST_LOWEST.get(), ModTests.HARVEST_ALL_ABOVE_SAME_BLOCK.get()), false);

    builder15.add(Blocks.BEETROOTS.builtInRegistryHolder(), new GrowthRecord(Blocks.BEETROOTS, Optional.of(BeetrootBlock.AGE), BeetrootBlock.MAX_AGE, AGE_THREE_TICKS, ModTests.AGE_CAN_GROW.get(), ModTests.LIGHT_ABOVE_EIGHT.get()), false);
    builder16.add(Blocks.BEETROOTS.builtInRegistryHolder(), HarvestRecord.of((CropBlock) Blocks.BEETROOTS, ModTests.HARVEST_SINGLE_CROP_BLOCK.get()), false);

    builder15.add(Blocks.CARROTS.builtInRegistryHolder(), new GrowthRecord(Blocks.CARROTS, Optional.of(CarrotBlock.AGE), CarrotBlock.MAX_AGE, AGE_SEVEN_TICKS, ModTests.AGE_CAN_GROW.get(), ModTests.LIGHT_ABOVE_EIGHT.get()), false);
    builder16.add(Blocks.CARROTS.builtInRegistryHolder(), HarvestRecord.of((CropBlock) Blocks.CARROTS, ModTests.HARVEST_SINGLE_CROP_BLOCK.get()), false);

    builder15.add(Blocks.COCOA.builtInRegistryHolder(), new GrowthRecord(Blocks.COCOA, Optional.of(CocoaBlock.AGE), CocoaBlock.MAX_AGE, AGE_THREE_TICKS, ModTests.AGE_CAN_GROW.get(), ModTests.ANY_LIGHT.get()), false);
    builder16.add(Blocks.COCOA.builtInRegistryHolder(), new HarvestRecord(Blocks.COCOA, Optional.of(Items.COCOA_BEANS), Optional.of(CocoaBlock.AGE), CocoaBlock.MAX_AGE, ModTests.SINGLE_CROP_AGE.get(), ModTests.HARVEST_SINGLE_CROP_BLOCK.get()), false);

    // TODO: Only if there's spreadable locations
    builder15.add(RootsTags.Blocks.SPREADING_MUSHROOMS, new GrowthRecord(null, Optional.empty(), -1, 2, ModTests.ALWAYS_CAN_GROW.get(), ModTests.ANY_LIGHT.get()), false);

    builder15.add(Blocks.KELP.builtInRegistryHolder(), new GrowthRecord(Blocks.KELP, Optional.of(KelpBlock.AGE), KelpBlock.MAX_AGE, 1, ModTests.KELP_CAN_GROW.get(), ModTests.ANY_LIGHT.get()), false);
    builder16.add(Blocks.KELP_PLANT.builtInRegistryHolder(), new HarvestRecord(Blocks.KELP_PLANT, Optional.empty(), Optional.of(KelpBlock.AGE), KelpBlock.MAX_AGE, ModTests.CAN_HARVEST_GROWING_PLANT_BLOCK.get(), ModTests.HARVEST_GROWING_PLANT_BLOCK.get()), false);

    builder15.add(Blocks.PITCHER_CROP.builtInRegistryHolder(), new GrowthRecord(Blocks.PITCHER_CROP, Optional.of(PitcherCropBlock.AGE), PitcherCropBlock.MAX_AGE, AGE_THREE_TICKS, ModTests.AGE_CAN_GROW.get(), ModTests.LIGHT_ABOVE_EIGHT.get()), false);
    builder16.add(Blocks.PITCHER_CROP.builtInRegistryHolder(), new HarvestRecord(Blocks.PITCHER_CROP, Optional.empty(), Optional.of(PitcherCropBlock.AGE), PitcherCropBlock.MAX_AGE, ModTests.CAN_HARVEST_TWO_BLOCK_PLANT_AGE.get(), ModTests.HARVEST_CROP_AND_ABOVE.get()), false);

    // TorchflowerCropBlock.MAX_AGE is 2 but the property if AGE_1. Yay!
    builder15.add(Blocks.TORCHFLOWER_CROP.builtInRegistryHolder(), new GrowthRecord(Blocks.TORCHFLOWER_CROP, Optional.of(TorchflowerCropBlock.AGE), 1, AGE_THREE_TICKS, ModTests.AGE_CAN_GROW.get(), ModTests.LIGHT_ABOVE_EIGHT.get()), false);
    builder16.add(Blocks.TORCHFLOWER.builtInRegistryHolder(), new HarvestRecord(Blocks.TORCHFLOWER, Optional.empty(), Optional.of(TorchflowerCropBlock.AGE), TorchflowerCropBlock.MAX_AGE, ModTests.CAN_SAFE_HARVEST_FARMLAND.get(), ModTests.HARVEST_SINGLE_CROP_BLOCK.get()), false);

    builder15.add(Blocks.POTATOES.builtInRegistryHolder(), new GrowthRecord(Blocks.POTATOES, Optional.of(PotatoBlock.AGE), PotatoBlock.MAX_AGE, AGE_SEVEN_TICKS, ModTests.AGE_CAN_GROW.get(), ModTests.LIGHT_ABOVE_EIGHT.get()), false);

    builder16.add(Blocks.POTATOES.builtInRegistryHolder(), HarvestRecord.of((CropBlock) Blocks.POTATOES, ModTests.HARVEST_SINGLE_CROP_BLOCK.get()), false);

    // TODO: Mangrove stuff
    builder15.add(BlockTags.SAPLINGS, new GrowthRecord(null, Optional.empty(), -1, SAPLING_TICKS, ModTests.ALWAYS_CAN_GROW.get(), ModTests.LIGHT_ABOVE_EIGHT.get()), false);

    builder17.add(Blocks.MELON.builtInRegistryHolder(), Blocks.ATTACHED_MELON_STEM, false);
    builder15.add(Blocks.MELON_STEM.builtInRegistryHolder(), new GrowthRecord(Blocks.MELON_STEM, Optional.of(StemBlock.AGE), StemBlock.MAX_AGE, AGE_SEVEN_TICKS, ModTests.STEM_BLOCK_CAN_GROW.get(), ModTests.LIGHT_ABOVE_EIGHT.get()), false);
    builder16.add(Blocks.MELON.builtInRegistryHolder(), new HarvestRecord(Blocks.MELON, Optional.empty(), Optional.empty(), -1, ModTests.CAN_HARVEST_STEM_BLOCK.get(), ModTests.HARVEST_BREAK_SINGLE_BLOCK.get()), false);

    builder15.add(Blocks.NETHER_WART.builtInRegistryHolder(), new GrowthRecord(Blocks.NETHER_WART, Optional.of(NetherWartBlock.AGE), NetherWartBlock.MAX_AGE, AGE_THREE_TICKS, ModTests.AGE_CAN_GROW.get(), ModTests.ANY_LIGHT.get()), false);
    builder16.add(Blocks.NETHER_WART.builtInRegistryHolder(), new HarvestRecord(Blocks.NETHER_WART, Optional.of(Items.NETHER_WART), Optional.of(NetherWartBlock.AGE), NetherWartBlock.MAX_AGE, ModTests.SINGLE_CROP_AGE.get(), ModTests.HARVEST_SINGLE_CROP_BLOCK.get()), false);

    builder17.add(Blocks.PUMPKIN.builtInRegistryHolder(), Blocks.ATTACHED_PUMPKIN_STEM, false);
    builder16.add(Blocks.PUMPKIN.builtInRegistryHolder(), new HarvestRecord(Blocks.PUMPKIN, Optional.empty(), Optional.empty(), -1, ModTests.CAN_HARVEST_STEM_BLOCK.get(), ModTests.HARVEST_BREAK_SINGLE_BLOCK.get()), false);
    builder15.add(Blocks.PUMPKIN_STEM.builtInRegistryHolder(), new GrowthRecord(Blocks.PUMPKIN_STEM, Optional.of(StemBlock.AGE), StemBlock.MAX_AGE, AGE_SEVEN_TICKS, ModTests.STEM_BLOCK_CAN_GROW.get(), ModTests.LIGHT_ABOVE_EIGHT.get()), false);

    builder15.add(Blocks.SWEET_BERRY_BUSH.builtInRegistryHolder(), new GrowthRecord(Blocks.SWEET_BERRY_BUSH, Optional.of(SweetBerryBushBlock.AGE), SweetBerryBushBlock.MAX_AGE, AGE_THREE_TICKS, ModTests.ALWAYS_CAN_GROW.get(), ModTests.LIGHT_ABOVE_EIGHT.get()), false);
    builder16.add(Blocks.SWEET_BERRY_BUSH.builtInRegistryHolder(), new HarvestRecord(Blocks.SWEET_BERRY_BUSH, Optional.of(Items.SWEET_BERRIES), Optional.of(SweetBerryBushBlock.AGE), SweetBerryBushBlock.MAX_AGE, ModTests.SINGLE_CROP_AGE.get(), ModTests.HARVEST_SWEET_BERRIES.get()), false);

    builder15.add(Blocks.TWISTING_VINES.builtInRegistryHolder(), new GrowthRecord(Blocks.TWISTING_VINES, Optional.of(TwistingVinesBlock.AGE), TwistingVinesBlock.MAX_AGE, 2, ModTests.AGE_CAN_GROW_UP.get(), ModTests.LIGHT_ABOVE_EIGHT.get()), false); // Harvest: all above but base
    builder16.add(Blocks.TWISTING_VINES_PLANT.builtInRegistryHolder(), new HarvestRecord(Blocks.TWISTING_VINES_PLANT, Optional.empty(), Optional.of(TwistingVinesBlock.AGE), TwistingVinesBlock.MAX_AGE, ModTests.CAN_HARVEST_GROWING_PLANT_BLOCK.get(), ModTests.HARVEST_GROWING_PLANT_BLOCK.get()), false);

    builder15.add(Blocks.WEEPING_VINES.builtInRegistryHolder(), new GrowthRecord(Blocks.WEEPING_VINES, Optional.of(WeepingVinesBlock.AGE), WeepingVinesBlock.MAX_AGE, 2, ModTests.AGE_CAN_GROW_DOWN.get(), ModTests.LIGHT_ABOVE_EIGHT.get()), false);
    builder16.add(Blocks.WEEPING_VINES_PLANT.builtInRegistryHolder(), new HarvestRecord(Blocks.WEEPING_VINES_PLANT, Optional.empty(), Optional.of(WeepingVinesBlock.AGE), WeepingVinesBlock.MAX_AGE, ModTests.CAN_HARVEST_GROWING_PLANT_BLOCK.get(), ModTests.HARVEST_GROWING_PLANT_BLOCK.get()), false);

    // TODO: Improve this spread check
    builder15.add(Blocks.VINE.builtInRegistryHolder(), new GrowthRecord(Blocks.VINE, Optional.empty(), -1, 2, ModTests.VINES_CAN_SPREAD.get(), ModTests.ANY_LIGHT.get()), false);

    builder15.add(Blocks.WHEAT.builtInRegistryHolder(), new GrowthRecord(Blocks.WHEAT, Optional.of(CropBlock.AGE), CropBlock.MAX_AGE, AGE_SEVEN_TICKS, ModTests.AGE_CAN_GROW.get(), ModTests.LIGHT_ABOVE_EIGHT.get()), false);
    builder16.add(Blocks.WHEAT.builtInRegistryHolder(), HarvestRecord.of((CropBlock) Blocks.WHEAT, ModTests.HARVEST_SINGLE_CROP_BLOCK.get()), false);

    builder15.add(Blocks.CACTUS.builtInRegistryHolder(), new GrowthRecord(Blocks.CACTUS, Optional.of(CactusBlock.AGE), CactusBlock.MAX_AGE, 2, ModTests.CACTUS_CANE_CAN_GROW.get(), ModTests.ANY_LIGHT.get()), false);
    builder16.add(Blocks.CACTUS.builtInRegistryHolder(), new HarvestRecord(Blocks.CACTUS, Optional.empty(), Optional.empty(), -1, ModTests.CAN_HARVEST_LOWEST.get(), ModTests.HARVEST_ALL_ABOVE_SAME_BLOCK.get()), false);

    builder15.add(Blocks.SUGAR_CANE.builtInRegistryHolder(), new GrowthRecord(Blocks.SUGAR_CANE, Optional.of(SugarCaneBlock.AGE), 15, 2, ModTests.CACTUS_CANE_CAN_GROW.get(), ModTests.ANY_LIGHT.get()), false);
    builder16.add(Blocks.SUGAR_CANE.builtInRegistryHolder(), new HarvestRecord(Blocks.SUGAR_CANE, Optional.empty(), Optional.empty(), -1, ModTests.CAN_HARVEST_LOWEST.get(), ModTests.HARVEST_ALL_ABOVE_SAME_BLOCK.get()), false);

    builder15.add(Blocks.CHORUS_FLOWER.builtInRegistryHolder(), new GrowthRecord(Blocks.CHORUS_FLOWER, Optional.of(ChorusFlowerBlock.AGE), ChorusFlowerBlock.DEAD_AGE, 2, ModTests.ALWAYS_CAN_GROW_UP.get(), ModTests.ANY_LIGHT.get()), false);

    builder15.add(Blocks.CAVE_VINES.builtInRegistryHolder(), new GrowthRecord(Blocks.CAVE_VINES, Optional.of(CaveVinesBlock.AGE), CaveVinesBlock.MAX_AGE, 2, ModTests.AGE_CAN_GROW_DOWN.get(), ModTests.LIGHT_ABOVE_EIGHT.get()), false);
    builder16.add(Blocks.CAVE_VINES_PLANT.builtInRegistryHolder(), new HarvestRecord(Blocks.CAVE_VINES_PLANT, Optional.empty(), Optional.empty(), -1, ModTests.CAN_HARVEST_GLOW_BERRIES.get(), ModTests.HARVEST_GLOW_BERRIES.get()), false);
    builder16.add(Blocks.CAVE_VINES.builtInRegistryHolder(), new HarvestRecord(Blocks.CAVE_VINES, Optional.empty(), Optional.empty(), -1, ModTests.CAN_HARVEST_GLOW_BERRIES.get(), ModTests.HARVEST_GLOW_BERRIES.get()), false);

    builder15.add(ModBlocks.WILDROOT_CROP, new GrowthRecord(ModBlocks.WILDROOT_CROP.get(), Optional.of(ThreeStageCropBlock.AGE), ThreeStageCropBlock.MAX_AGE, AGE_THREE_TICKS, ModTests.AGE_CAN_GROW.get(), ModTests.LIGHT_ABOVE_EIGHT.get()), false);
    builder16.add(ModBlocks.WILDROOT_CROP, HarvestRecord.of(ModBlocks.WILDROOT_CROP.get(), ModTests.HARVEST_SINGLE_CROP_BLOCK.get()), false);

    builder15.add(ModBlocks.CLOUD_BERRY_CROP, new GrowthRecord(ModBlocks.CLOUD_BERRY_CROP.get(), Optional.of(ThreeStageCropBlock.AGE), ThreeStageCropBlock.MAX_AGE, AGE_THREE_TICKS, ModTests.AGE_CAN_GROW.get(), ModTests.ANY_LIGHT.get()), false);
    builder16.add(ModBlocks.CLOUD_BERRY_CROP, HarvestRecord.of(ModBlocks.CLOUD_BERRY_CROP.get(), ModTests.HARVEST_SINGLE_CROP_BLOCK.get()), false);

    builder15.add(ModBlocks.INFERNO_BULB_CROP, new GrowthRecord(ModBlocks.INFERNO_BULB_CROP.get(), Optional.of(ThreeStageCropBlock.AGE), ThreeStageCropBlock.MAX_AGE, AGE_THREE_TICKS, ModTests.AGE_CAN_GROW.get(), ModTests.ANY_LIGHT.get()), false);
    builder16.add(ModBlocks.INFERNO_BULB_CROP, HarvestRecord.of(ModBlocks.INFERNO_BULB_CROP.get(), ModTests.HARVEST_SINGLE_CROP_BLOCK.get()), false);

    builder15.add(ModBlocks.STALICRIPE_CROP, new GrowthRecord(ModBlocks.STALICRIPE_CROP.get(), Optional.of(ThreeStageCropBlock.AGE), ThreeStageCropBlock.MAX_AGE, AGE_THREE_TICKS, ModTests.AGE_CAN_GROW.get(), ModTests.ANY_LIGHT.get()), false);
    builder16.add(ModBlocks.STALICRIPE_CROP, HarvestRecord.of(ModBlocks.STALICRIPE_CROP.get(), ModTests.HARVEST_SINGLE_CROP_BLOCK.get()), false);

    builder15.add(ModBlocks.DEWGONIA_CROP, new GrowthRecord(ModBlocks.DEWGONIA_CROP.get(), Optional.of(ThreeStageCropBlock.AGE), ThreeStageCropBlock.MAX_AGE, AGE_THREE_TICKS, ModTests.AGE_CAN_GROW.get(), ModTests.ANY_LIGHT.get()), false);
    builder16.add(ModBlocks.DEWGONIA_CROP, HarvestRecord.of(ModBlocks.DEWGONIA_CROP.get(), ModTests.HARVEST_SINGLE_CROP_BLOCK.get()), false);

    builder15.add(ModBlocks.MOONGLOW_CROP, new GrowthRecord(ModBlocks.MOONGLOW_CROP.get(), Optional.of(CropBlock.AGE), CropBlock.MAX_AGE, AGE_SEVEN_TICKS, ModTests.AGE_CAN_GROW.get(), ModTests.LIGHT_ABOVE_EIGHT.get()), false);
    builder16.add(ModBlocks.MOONGLOW_CROP, HarvestRecord.of(ModBlocks.MOONGLOW_CROP.get(), ModTests.HARVEST_SINGLE_CROP_BLOCK.get()), false);

    builder15.add(ModBlocks.PERESKIA_CROP, new GrowthRecord(ModBlocks.PERESKIA_CROP.get(), Optional.of(CropBlock.AGE), CropBlock.MAX_AGE, AGE_SEVEN_TICKS, ModTests.AGE_CAN_GROW.get(), ModTests.LIGHT_ABOVE_EIGHT.get()), false);
    builder16.add(ModBlocks.PERESKIA_CROP, HarvestRecord.of(ModBlocks.PERESKIA_CROP.get(), ModTests.HARVEST_SINGLE_CROP_BLOCK.get()), false);

    builder15.add(ModBlocks.SPIRITLEAF_CROP, new GrowthRecord(ModBlocks.SPIRITLEAF_CROP.get(), Optional.of(FourStageCropBlock.AGE), FourStageCropBlock.MAX_AGE, AGE_SEVEN_TICKS, ModTests.AGE_CAN_GROW.get(), ModTests.LIGHT_ABOVE_EIGHT.get()), false);
    builder16.add(ModBlocks.SPIRITLEAF_CROP, HarvestRecord.of(ModBlocks.SPIRITLEAF_CROP.get(), ModTests.HARVEST_SINGLE_CROP_BLOCK.get()), false);

    builder15.add(ModBlocks.WILDEWHEET_CROP, new GrowthRecord(ModBlocks.WILDEWHEET_CROP.get(), Optional.of(CropBlock.AGE), CropBlock.MAX_AGE, AGE_SEVEN_TICKS, ModTests.AGE_CAN_GROW.get(), ModTests.LIGHT_ABOVE_EIGHT.get()), false);
    builder16.add(ModBlocks.WILDEWHEET_CROP, HarvestRecord.of(ModBlocks.WILDEWHEET_CROP.get(), ModTests.HARVEST_SINGLE_CROP_BLOCK.get()), false);

    builder15.add(ModBlocks.AUBERGINE_CROP, new GrowthRecord(ModBlocks.AUBERGINE_CROP.get(), Optional.of(CropBlock.AGE), CropBlock.MAX_AGE, AGE_SEVEN_TICKS, ModTests.AGE_CAN_GROW.get(), ModTests.LIGHT_ABOVE_EIGHT.get()), false);
    builder16.add(ModBlocks.AUBERGINE_CROP, HarvestRecord.of(ModBlocks.AUBERGINE_CROP.get(), ModTests.HARVEST_SINGLE_CROP_BLOCK.get()), false);

    var builder20 = builder(DataMaps.GROVE_ACTION_REPUTATIONS);
    builder20.add(ModActions.CROP_GROWTH, List.of(
        new GroveReputationEntry(ModGroves.CULTIVATION.value(), RootsAPI.rl("sprout_crop_growth"), new GroveReputation(2, 2, 1, 0, 0), GroveReputationEntry.SubEntryType.BLOCK, RootsTags.Blocks.CULTIVATION_REPUTATION_CROPS),
        new GroveReputationEntry(ModGroves.ELEMENTAL.value(), RootsAPI.rl("elemental_crop_growth"), new GroveReputation(4, 3, 1, 0, 0), GroveReputationEntry.SubEntryType.BLOCK, RootsTags.Blocks.ELEMENTAL_REPUTATION_CROPS),
        new GroveReputationEntry(ModGroves.TWILIGHT.value(), RootsAPI.rl("twilight_crop_growth"), new GroveReputation(4, 3, 1, 0, 0), GroveReputationEntry.SubEntryType.BLOCK, RootsTags.Blocks.TWILIGHT_REPUTATION_CROPS),
        new GroveReputationEntry(ModGroves.UNITY.value(), RootsAPI.rl("unity_crop_growth"), new GroveReputation(4, 3, 1, 0, 0), GroveReputationEntry.SubEntryType.BLOCK, RootsTags.Blocks.UNITY_REPUTATION_CROPS),
        new GroveReputationEntry(ModGroves.ANIMATE.value(), RootsAPI.rl("animate_crop_growth"), new GroveReputation(4, 3, 1, 0, 0), GroveReputationEntry.SubEntryType.BLOCK, RootsTags.Blocks.ANIMATE_REPUTATION_CROPS)
    ), false);

    int first_spell_reward = 125;
    int first_elemental_spell_reward = 500 / 7;
    int first_animate_spell = 500;

    // Fairy: Sylvan Light, Petal Shell, Rose Thorns, Sanctuary     = 4
    // Fungal: Acid Cloud, Disarm, Geas, Summon Undead              = 4
    // Elemental: Aqua Bubble, Dandelion Winds, Radiance, Shatter, Storm Cloud, Sky Soarer, Wildfire
    // Cultivation: Desaturate, Saturate, Growth Infusion, Rampant Growth  = 4
    // Twilight: Light Drifter, Life Drain, Jaunt, Temporal Morass = 4
    // Primal: Nondetection

    builder20.add(ModActions.LEARN_SPELL, List.of(
        new GroveReputationEntry(ModGroves.UNITY.value(), RootsAPI.rl("learn_spell/sylvan_light"), new GroveReputation(first_spell_reward), true, List.of(new GroveReputationEntry.SubEntry(GroveReputationEntry.SubEntryType.EXACT_SPELL, ModSpells.SYLVAN_LIGHT.getId()))),
        new GroveReputationEntry(ModGroves.UNITY.value(), RootsAPI.rl("learn_spell/petal_shell"), new GroveReputation(first_spell_reward), true, List.of(new GroveReputationEntry.SubEntry(GroveReputationEntry.SubEntryType.EXACT_SPELL, ModSpells.PETAL_SHELL.getId()))),
        new GroveReputationEntry(ModGroves.UNITY.value(), RootsAPI.rl("learn_spell/rose_thorns"), new GroveReputation(first_spell_reward), true, List.of(new GroveReputationEntry.SubEntry(GroveReputationEntry.SubEntryType.EXACT_SPELL, ModSpells.ROSE_THORNS.getId()))),
        /*        new GroveReputationEntry(ModGroves.FAIRY.value(), RootsAPI.rl("learn_spell/sanctuary"), new GroveReputation(first_spell_reward), true, List.of(new GroveReputationEntry.SubEntry(GroveReputationEntry.SubEntryType.EXACT_SPELL, ModSpells.SANCTUARY.getId()))),*/
        new GroveReputationEntry(ModGroves.FUNGAL.value(), RootsAPI.rl("learn_spell/acid_cloud"), new GroveReputation(first_spell_reward), true, List.of(new GroveReputationEntry.SubEntry(GroveReputationEntry.SubEntryType.EXACT_SPELL, ModSpells.ACID_CLOUD.getId()))),
        new GroveReputationEntry(ModGroves.FUNGAL.value(), RootsAPI.rl("learn_spell/disarm"), new GroveReputation(first_spell_reward), true, List.of(new GroveReputationEntry.SubEntry(GroveReputationEntry.SubEntryType.EXACT_SPELL, ModSpells.DISARM.getId()))),
        new GroveReputationEntry(ModGroves.FUNGAL.value(), RootsAPI.rl("learn_spell/geas"), new GroveReputation(first_spell_reward), true, List.of(new GroveReputationEntry.SubEntry(GroveReputationEntry.SubEntryType.EXACT_SPELL, ModSpells.GEAS.getId()))),
        /*        new GroveReputationEntry(ModGroves.FUNGAL.value(), RootsAPI.rl("learn_spell/summon_undead"), new GroveReputation(first_spell_reward), true, List.of(new GroveReputationEntry.SubEntry(GroveReputationEntry.SubEntryType.EXACT_SPELL, ModSpells.SUMMON_UNDEAD.getId()))),*/
        new GroveReputationEntry(ModGroves.ELEMENTAL.value(), RootsAPI.rl("learn_spell/aqua_bubble"), new GroveReputation(first_elemental_spell_reward), true, List.of(new GroveReputationEntry.SubEntry(GroveReputationEntry.SubEntryType.EXACT_SPELL, ModSpells.AQUA_BUBBLE.getId()))),
        new GroveReputationEntry(ModGroves.ELEMENTAL.value(), RootsAPI.rl("learn_spell/dandelion_winds"), new GroveReputation(first_elemental_spell_reward), true, List.of(new GroveReputationEntry.SubEntry(GroveReputationEntry.SubEntryType.EXACT_SPELL, ModSpells.DANDELION_WINDS.getId()))),
        /*        new GroveReputationEntry(ModGroves.ELEMENTAL.value(), RootsAPI.rl("learn_spell/radiance"), new GroveReputation(first_elemental_spell_reward), true, List.of(new GroveReputationEntry.SubEntry(GroveReputationEntry.SubEntryType.EXACT_SPELL, ModSpells.RADIANCE.getId()))),*/
        new GroveReputationEntry(ModGroves.ELEMENTAL.value(), RootsAPI.rl("learn_spell/shatter"), new GroveReputation(first_elemental_spell_reward), true, List.of(new GroveReputationEntry.SubEntry(GroveReputationEntry.SubEntryType.EXACT_SPELL, ModSpells.SHATTER.getId()))),
        /*        new GroveReputationEntry(ModGroves.ELEMENTAL.value(), RootsAPI.rl("learn_spell/storm_cloud"), new GroveReputation(first_elemental_spell_reward), true, List.of(new GroveReputationEntry.SubEntry(GroveReputationEntry.SubEntryType.EXACT_SPELL, ModSpells.STORM_CLOUD.getId()))),*/
        new GroveReputationEntry(ModGroves.ELEMENTAL.value(), RootsAPI.rl("learn_spell/sky_soarer"), new GroveReputation(first_elemental_spell_reward), true, List.of(new GroveReputationEntry.SubEntry(GroveReputationEntry.SubEntryType.EXACT_SPELL, ModSpells.SKY_SOARER.getId()))),
        /*        new GroveReputationEntry(ModGroves.ELEMENTAL.value(), RootsAPI.rl("learn_spell/wildfire"), new GroveReputation(first_elemental_spell_reward), true, List.of(new GroveReputationEntry.SubEntry(GroveReputationEntry.SubEntryType.EXACT_SPELL, ModSpells.WILDFIRE.getId()))),*/
        new GroveReputationEntry(ModGroves.CULTIVATION.value(), RootsAPI.rl("learn_spell/desaturate"), new GroveReputation(first_spell_reward), true, List.of(new GroveReputationEntry.SubEntry(GroveReputationEntry.SubEntryType.EXACT_SPELL, ModSpells.DESATURATE.getId()))),
        new GroveReputationEntry(ModGroves.CULTIVATION.value(), RootsAPI.rl("learn_spell/saturate"), new GroveReputation(first_spell_reward), true, List.of(new GroveReputationEntry.SubEntry(GroveReputationEntry.SubEntryType.EXACT_SPELL, ModSpells.SATURATE.getId()))),
        new GroveReputationEntry(ModGroves.CULTIVATION.value(), RootsAPI.rl("learn_spell/growth_infusion"), new GroveReputation(first_spell_reward), true, List.of(new GroveReputationEntry.SubEntry(GroveReputationEntry.SubEntryType.EXACT_SPELL, ModSpells.GROWTH_INFUSION.getId()))),
        /*        new GroveReputationEntry(ModGroves.CULTIVATION.value(), RootsAPI.rl("learn_spell/rampant_growth"), new GroveReputation(first_spell_reward), true, List.of(new GroveReputationEntry.SubEntry(GroveReputationEntry.SubEntryType.EXACT_SPELL, ModSpells.RAMPANT_GROWTH.getId()))),*/
        new GroveReputationEntry(ModGroves.CULTIVATION.value(), RootsAPI.rl("learn_spell/harvest"), new GroveReputation(first_spell_reward), true, List.of(new GroveReputationEntry.SubEntry(GroveReputationEntry.SubEntryType.EXACT_SPELL, ModSpells.HARVEST.getId()))),
        new GroveReputationEntry(ModGroves.TWILIGHT.value(), RootsAPI.rl("learn_spell/light_drifter"), new GroveReputation(first_spell_reward), true, List.of(new GroveReputationEntry.SubEntry(GroveReputationEntry.SubEntryType.EXACT_SPELL, ModSpells.LIGHT_DRIFTER.getId()))),
        new GroveReputationEntry(ModGroves.TWILIGHT.value(), RootsAPI.rl("learn_spell/life_drain"), new GroveReputation(first_spell_reward), true, List.of(new GroveReputationEntry.SubEntry(GroveReputationEntry.SubEntryType.EXACT_SPELL, ModSpells.LIFE_DRAIN.getId()))),
        new GroveReputationEntry(ModGroves.TWILIGHT.value(), RootsAPI.rl("learn_spell/jaunt"), new GroveReputation(first_spell_reward), true, List.of(new GroveReputationEntry.SubEntry(GroveReputationEntry.SubEntryType.EXACT_SPELL, ModSpells.JAUNT.getId()))),
        /*        new GroveReputationEntry(ModGroves.TWILIGHT.value(), RootsAPI.rl("learn_spell/temporal_morass"), new GroveReputation(first_spell_reward), true, List.of(new GroveReputationEntry.SubEntry(GroveReputationEntry.SubEntryType.EXACT_SPELL, ModSpells.TEMPORAL_MORASS.getId()))),*/
        new GroveReputationEntry(ModGroves.ANIMATE.value(), RootsAPI.rl("learn_spell/nondetection"), new GroveReputation(first_animate_spell), true, List.of(new GroveReputationEntry.SubEntry(GroveReputationEntry.SubEntryType.EXACT_SPELL, ModSpells.NONDETECTION.getId())))
    ), false);

    int first_ritual_reward = 200;
    int first_elemental_reward = 50;
    int first_cultivation_reward = 200 / 3;
    int first_animate_reward = 200 / 3;
    int first_unity_reward = 200 / 3;

    // Fungal: Purity
    // Elemental: Fire Storm, Frost Lands, Heavy Storms, Windwall
    // Cultivation: Germination, Spreading Forest, Wildroot Growth
    // Twilight: Healing Aura
    // Wild: Animal Harvest, Augmentation, Gathering
    // Fairy: Blooming, Protection, Warding

    builder20.add(ModActions.START_RITUAL, List.of(
        new GroveReputationEntry(ModGroves.FUNGAL.value(), RootsAPI.rl("first_ritual/purity"), new GroveReputation(first_ritual_reward), true, List.of(new GroveReputationEntry.SubEntry(GroveReputationEntry.SubEntryType.EXACT_RITUAL, ModRituals.PURITY.getId()))),
        new GroveReputationEntry(ModGroves.ELEMENTAL.value(), RootsAPI.rl("first_ritual/fire_storm"), new GroveReputation(first_elemental_reward), true, List.of(new GroveReputationEntry.SubEntry(GroveReputationEntry.SubEntryType.EXACT_RITUAL, ModRituals.FIRE_STORM.getId()))),
        new GroveReputationEntry(ModGroves.ELEMENTAL.value(), RootsAPI.rl("first_ritual/frost_lands"), new GroveReputation(first_elemental_reward), true, List.of(new GroveReputationEntry.SubEntry(GroveReputationEntry.SubEntryType.EXACT_RITUAL, ModRituals.FROST_LANDS.getId()))),
        new GroveReputationEntry(ModGroves.ELEMENTAL.value(), RootsAPI.rl("first_ritual/heavy_storms"), new GroveReputation(first_elemental_reward), true, List.of(new GroveReputationEntry.SubEntry(GroveReputationEntry.SubEntryType.EXACT_RITUAL, ModRituals.HEAVY_STORMS.getId()))),
        new GroveReputationEntry(ModGroves.ELEMENTAL.value(), RootsAPI.rl("first_ritual/windwall"), new GroveReputation(first_elemental_reward), true, List.of(new GroveReputationEntry.SubEntry(GroveReputationEntry.SubEntryType.EXACT_RITUAL, ModRituals.WINDWALL.getId()))),
        new GroveReputationEntry(ModGroves.CULTIVATION.value(), RootsAPI.rl("first_ritual/germination"), new GroveReputation(first_cultivation_reward), true, List.of(new GroveReputationEntry.SubEntry(GroveReputationEntry.SubEntryType.EXACT_RITUAL, ModRituals.GERMINATION.getId()))),
        new GroveReputationEntry(ModGroves.CULTIVATION.value(), RootsAPI.rl("first_ritual/spreading_forest"), new GroveReputation(first_cultivation_reward), true, List.of(new GroveReputationEntry.SubEntry(GroveReputationEntry.SubEntryType.EXACT_RITUAL, ModRituals.SPREADING_FOREST.getId()))),
        new GroveReputationEntry(ModGroves.CULTIVATION.value(), RootsAPI.rl("first_ritual/wildroot_growth"), new GroveReputation(first_cultivation_reward), true, List.of(new GroveReputationEntry.SubEntry(GroveReputationEntry.SubEntryType.EXACT_RITUAL, ModRituals.WILDROOT_GROWTH.getId()))),
        new GroveReputationEntry(ModGroves.TWILIGHT.value(), RootsAPI.rl("first_ritual/healing_aura"), new GroveReputation(first_ritual_reward), true, List.of(new GroveReputationEntry.SubEntry(GroveReputationEntry.SubEntryType.EXACT_RITUAL, ModRituals.HEALING_AURA.getId()))),
        new GroveReputationEntry(ModGroves.ANIMATE.value(), RootsAPI.rl("first_ritual/animal_harvest"), new GroveReputation(first_animate_reward), true, List.of(new GroveReputationEntry.SubEntry(GroveReputationEntry.SubEntryType.EXACT_RITUAL, ModRituals.ANIMAL_HARVEST.getId()))),
        new GroveReputationEntry(ModGroves.ANIMATE.value(), RootsAPI.rl("first_ritual/augmentation"), new GroveReputation(first_animate_reward), true, List.of(new GroveReputationEntry.SubEntry(GroveReputationEntry.SubEntryType.EXACT_RITUAL, ModRituals.AUGMENTATION.getId()))),
        new GroveReputationEntry(ModGroves.ANIMATE.value(), RootsAPI.rl("first_ritual/gathering"), new GroveReputation(first_animate_reward), true, List.of(new GroveReputationEntry.SubEntry(GroveReputationEntry.SubEntryType.EXACT_RITUAL, ModRituals.GATHERING.getId()))),
        new GroveReputationEntry(ModGroves.UNITY.value(), RootsAPI.rl("first_ritual/blooming"), new GroveReputation(first_unity_reward), true, List.of(new GroveReputationEntry.SubEntry(GroveReputationEntry.SubEntryType.EXACT_RITUAL, ModRituals.BLOOMING.getId()))),
        new GroveReputationEntry(ModGroves.UNITY.value(), RootsAPI.rl("first_ritual/protection"), new GroveReputation(first_unity_reward), true, List.of(new GroveReputationEntry.SubEntry(GroveReputationEntry.SubEntryType.EXACT_RITUAL, ModRituals.PROTECTION.getId()))),
        new GroveReputationEntry(ModGroves.UNITY.value(), RootsAPI.rl("first_ritual/warding"), new GroveReputation(first_unity_reward), true, List.of(new GroveReputationEntry.SubEntry(GroveReputationEntry.SubEntryType.EXACT_RITUAL, ModRituals.WARDING.getId())))
    ), false);
    builder20.add(ModActions.GEAS, List.of(
        new GroveReputationEntry(ModGroves.FUNGAL.value(), RootsAPI.rl("inflict_geas"), new GroveReputation(50, 10, 5, 1, 1))
    ), false);
    builder20.add(ModActions.CRAFT_ITEM, List.of(
        new GroveReputationEntry(ModGroves.ANIMATE.value(), RootsAPI.rl("create_runic_shears"), new GroveReputation(50), true, List.of(new GroveReputationEntry.SubEntry(GroveReputationEntry.SubEntryType.EXACT_ITEM, ModItems.RUNIC_SHEARS.getId()))),
        new GroveReputationEntry(ModGroves.ELEMENTAL.value(), RootsAPI.rl("create_cloud_berry"), new GroveReputation(50), true, List.of(new GroveReputationEntry.SubEntry(GroveReputationEntry.SubEntryType.EXACT_ITEM, ModItems.CLOUD_BERRY.getId()))),
        new GroveReputationEntry(ModGroves.ELEMENTAL.value(), RootsAPI.rl("create_inferno_bulb"), new GroveReputation(50), true, List.of(new GroveReputationEntry.SubEntry(GroveReputationEntry.SubEntryType.EXACT_ITEM, ModItems.INFERNO_BULB.getId()))),
        new GroveReputationEntry(ModGroves.ELEMENTAL.value(), RootsAPI.rl("create_stalicripe"), new GroveReputation(50), true, List.of(new GroveReputationEntry.SubEntry(GroveReputationEntry.SubEntryType.EXACT_ITEM, ModItems.STALICRIPE.getId()))),
        new GroveReputationEntry(ModGroves.ELEMENTAL.value(), RootsAPI.rl("create_dewgonia"), new GroveReputation(50), true, List.of(new GroveReputationEntry.SubEntry(GroveReputationEntry.SubEntryType.EXACT_ITEM, ModItems.DEWGONIA.getId()))),
        new GroveReputationEntry(ModGroves.FUNGAL.value(), RootsAPI.rl("create_baffle_cap"), new GroveReputation(50), true, List.of(new GroveReputationEntry.SubEntry(GroveReputationEntry.SubEntryType.EXACT_ITEM, ModItems.BAFFLECAP.getId()))),
        new GroveReputationEntry(ModGroves.UNITY.value(), RootsAPI.rl("create_pereskia"), new GroveReputation(50), true, List.of(new GroveReputationEntry.SubEntry(GroveReputationEntry.SubEntryType.EXACT_ITEM, ModItems.PERESKIA.getId()))),
        new GroveReputationEntry(ModGroves.TWILIGHT.value(), RootsAPI.rl("create_moonglow"), new GroveReputation(50), true, List.of(new GroveReputationEntry.SubEntry(GroveReputationEntry.SubEntryType.EXACT_ITEM, ModItems.MOONGLOW.getId())))
    ), false);

    builder20.add(ModActions.RUNIC_SHEARING, List.of(
        new GroveReputationEntry(ModGroves.CULTIVATION.value(), RootsAPI.rl("create_wildewheet"), new GroveReputation(50), true, List.of(new GroveReputationEntry.SubEntry(GroveReputationEntry.SubEntryType.EXACT_ITEM, ModItems.WILDEWHEET.getId()))),
        new GroveReputationEntry(ModGroves.ANIMATE.value(), RootsAPI.rl("create_spirit_leaf"), new GroveReputation(50), true, List.of(new GroveReputationEntry.SubEntry(GroveReputationEntry.SubEntryType.EXACT_ITEM, ModItems.SPIRITLEAF.getId())))
    ), false);

    builder20.add(ModActions.BRED_ANIMAL, List.of(
        new GroveReputationEntry(ModGroves.ANIMATE.value(), RootsAPI.rl("bred_animal"), new GroveReputation(50, 8, 4, 1, 1)),
        new GroveReputationEntry(ModGroves.CULTIVATION.value(), RootsAPI.rl("bred_sprouts"), new GroveReputation(20, 10, 5, 1, 1), GroveReputationEntry.SubEntryType.TARGET_ENTITY, RootsTags.Entities.SPROUTS)
    ), false);
    builder20.add(ModActions.SHATTER_BLOCK, List.of(
        new GroveReputationEntry(ModGroves.ELEMENTAL.value(), RootsAPI.rl("shattered_ore_block"), new GroveReputation(20, 1, 0, 0, 0), GroveReputationEntry.SubEntryType.BLOCK, Tags.Blocks.ORES)
    ), false);
    builder20.add(ModActions.KILL_ENTITY, List.of(
        new GroveReputationEntry(ModGroves.ANIMATE.value(), RootsAPI.rl("kill_pacifist_animals"), new GroveReputation(-2, -8, -10, -20, -20), GroveReputationEntry.SubEntryType.TARGET_ENTITY, RootsTags.Entities.PACIFIST),
        new GroveReputationEntry(ModGroves.TWILIGHT.value(), RootsAPI.rl("kill_pacifist_animals"), new GroveReputation(50, 5, 2, 0, 0), GroveReputationEntry.SubEntryType.TARGET_ENTITY, RootsTags.Entities.PACIFIST),
        new GroveReputationEntry(ModGroves.ELEMENTAL.value(), RootsAPI.rl("kill_withers"), new GroveReputation(50, 40, 30, 20, 20), GroveReputationEntry.SubEntryType.TARGET_ENTITY, RootsTags.Entities.WITHERS),
        new GroveReputationEntry(ModGroves.HOLLOW.value(), RootsAPI.rl("kill_dragons"), new GroveReputation(50, 40, 30, 20, 20), GroveReputationEntry.SubEntryType.TARGET_ENTITY, RootsTags.Entities.DRAGONS),
        new GroveReputationEntry(ModGroves.UNITY.value(), RootsAPI.rl("kill_traders"), new GroveReputation(-5, -8, -10, -20, -20), GroveReputationEntry.SubEntryType.TARGET_ENTITY, RootsTags.Entities.TRADERS),
        new GroveReputationEntry(ModGroves.FUNGAL.value(), RootsAPI.rl("kill_undead"), new GroveReputation(10, 8, 6, 2, 2), GroveReputationEntry.SubEntryType.TARGET_ENTITY, EntityTypeTags.UNDEAD),
        new GroveReputationEntry(ModGroves.CULTIVATION.value(), RootsAPI.rl("kill_sprouts"), new GroveReputation(0, -2, -5, -10, -10), GroveReputationEntry.SubEntryType.TARGET_ENTITY, RootsTags.Entities.SPROUTS)
    ), false);
    builder20.add(ModActions.TAME_ANIMAL, List.of(
        new GroveReputationEntry(ModGroves.ANIMATE.value(), RootsAPI.rl("tame_animals"), new GroveReputation(50, 8, 5, 2, 2))
    ), false);
    builder20.add(ModActions.TRADE_VILLAGER, List.of(
        new GroveReputationEntry(ModGroves.UNITY.value(), RootsAPI.rl("trade_with_villager"), new GroveReputation(50, 15, 8, 2, 2))
    ), false);
    builder20.add(ModActions.TRADE_FAIRY_HUT, List.of(
        new GroveReputationEntry(ModGroves.UNITY.value(), RootsAPI.rl("trade_with_unity_hut"), new GroveReputation(20, 5, 1, 1, 1))
    ), false);
    builder20.add(ModActions.TRADE_PIGLIN, List.of(
        new GroveReputationEntry(ModGroves.UNITY.value(), RootsAPI.rl("trade_with_piglin"), new GroveReputation(20, 2, 1, 0, 0))
    ), false);
    builder20.add(ModActions.CURE_VILLAGER, List.of(
        new GroveReputationEntry(ModGroves.UNITY.value(), RootsAPI.rl("cure_villager"), new GroveReputation(100, 20, 10, 10, 10))
    ), false);
    // TODO: What items?
    builder20.add(ModActions.EAT_ITEM, List.of(
        new GroveReputationEntry(ModGroves.FUNGAL.value(), RootsAPI.rl("eat_rotten_flesh"), new GroveReputation(20, 0, 0, 0, 0), GroveReputationEntry.SubEntryType.ITEM, RootsTags.Items.ROTTEN_FLESH)
    ), false);
    builder20.add(ModActions.HARVEST_BEE_HIVE, List.of(
        new GroveReputationEntry(ModGroves.ANIMATE.value(), RootsAPI.rl("harvest_bee_hive"), new GroveReputation(50, 8, 4, 2, 2)),
        new GroveReputationEntry(ModGroves.CULTIVATION.value(), RootsAPI.rl("harvest_bee_hive"), new GroveReputation(50, 8, 4, 2, 2))
    ), false);
    builder20.add(ModActions.FILL_COMPOST, List.of(
        new GroveReputationEntry(ModGroves.FUNGAL.value(), RootsAPI.rl("fill_compost_fungal"), new GroveReputation(50, 8, 4, 2, 2)),
        new GroveReputationEntry(ModGroves.CULTIVATION.value(), RootsAPI.rl("fill_compost_sprout"), new GroveReputation(50, 5, 0, 0, 0))
    ), false);
    builder20.add(ModActions.GROW_HUGE_MUSHROOM, List.of(
        new GroveReputationEntry(ModGroves.CULTIVATION.value(), RootsAPI.rl("grove_huge_mushroom_sprout"), new GroveReputation(5, 2, 1, 0, 0)),
        new GroveReputationEntry(ModGroves.FUNGAL.value(), RootsAPI.rl("grove_huge_mushroom_fungal"), new GroveReputation(50, 8, 2, 1, 1))
    ), false);
    builder20.add(ModActions.MILK_COW, List.of(
        new GroveReputationEntry(ModGroves.ANIMATE.value(), RootsAPI.rl("milk_cow"), new GroveReputation(10, 1, 0, 0, 0)),
        new GroveReputationEntry(ModGroves.CULTIVATION.value(), RootsAPI.rl("milk_cow"), new GroveReputation(10, 1, 0, 0, 0))
    ), false);
    builder20.add(ModActions.ARRIVE_DIMENSION, List.of(
        new GroveReputationEntry(ModGroves.HOLLOW.value(), RootsAPI.rl("arrive_in_the_end"), new GroveReputation(500), true, List.of(new GroveReputationEntry.SubEntry(GroveReputationEntry.SubEntryType.DIMENSION, Level.END.location()))),
        new GroveReputationEntry(ModGroves.ELEMENTAL.value(), RootsAPI.rl("arrive_in_the_nether"), new GroveReputation(500), true, List.of(new GroveReputationEntry.SubEntry(GroveReputationEntry.SubEntryType.DIMENSION, Level.NETHER.location())))
    ), false);

    var builder21 = builder(DataMaps.GROVE_RANKS);
    RootsRegistries.GROVES.forEach(grove -> {
      builder21.add(grove.builtInRegistryHolder(), grove.getDefaultRanks(), false);
    });

    var builder23 = builder(DataMaps.HARVEST_SEED_TO_CROP);
    BuiltInRegistries.BLOCK.forEach(block -> {
      if (block instanceof CropBlock crop) {
        Item seed = ((AccessorMixinCropBlock) crop).roots$CallGetBaseSeedId().asItem();
        builder23.add(seed.builtInRegistryHolder(), block, false);
      }
    });

    var builder23a = builder(DataMaps.GROWTH_SEED_TO_CROP);
    BuiltInRegistries.BLOCK.forEach(block -> {
      if (block instanceof CropBlock crop) {
        Item seed = ((AccessorMixinCropBlock) crop).roots$CallGetBaseSeedId().asItem();
        builder23a.add(seed.builtInRegistryHolder(), block, false);
      }
    });

    builder23.add(ModItems.PERESKIA, ModBlocks.PERESKIA_CROP.get(), false);
    builder23.add(ModItems.MOONGLOW, ModBlocks.MOONGLOW_CROP.get(), false);
    builder23.add(ModItems.SPIRITLEAF, ModBlocks.SPIRITLEAF_CROP.get(), false);
    builder23.add(ModItems.WILDEWHEET, ModBlocks.WILDEWHEET_CROP.get(), false);
    builder23.add(Items.PITCHER_PLANT.builtInRegistryHolder(), Blocks.PITCHER_CROP, false);
    builder23.add(Items.MELON.builtInRegistryHolder(), Blocks.MELON, false);
    builder23.add(Items.MELON_SLICE.builtInRegistryHolder(), Blocks.MELON, false);
    builder23.add(Items.MELON_SEEDS.builtInRegistryHolder(), Blocks.MELON, false);
    builder23.add(Items.PUMPKIN.builtInRegistryHolder(), Blocks.PUMPKIN, false);
    builder23.add(Items.PUMPKIN_SEEDS.builtInRegistryHolder(), Blocks.PUMPKIN, false);

    builder23a.add(ModItems.PERESKIA, ModBlocks.PERESKIA_CROP.get(), false);
    builder23a.add(ModItems.MOONGLOW, ModBlocks.MOONGLOW_CROP.get(), false);
    builder23a.add(ModItems.SPIRITLEAF, ModBlocks.SPIRITLEAF_CROP.get(), false);
    builder23a.add(ModItems.WILDEWHEET, ModBlocks.WILDEWHEET_CROP.get(), false);
    builder23a.add(Items.PITCHER_PLANT.builtInRegistryHolder(), Blocks.PITCHER_CROP, false);
    builder23a.add(Items.MELON.builtInRegistryHolder(), Blocks.MELON_STEM, false);
    builder23a.add(Items.MELON_SLICE.builtInRegistryHolder(), Blocks.MELON_STEM, false);
    builder23a.add(Items.MELON_SEEDS.builtInRegistryHolder(), Blocks.MELON_STEM, false);
    builder23a.add(Items.PUMPKIN.builtInRegistryHolder(), Blocks.PUMPKIN_STEM, false);
    builder23a.add(Items.PUMPKIN_SEEDS.builtInRegistryHolder(), Blocks.PUMPKIN_STEM, false);

    var builder24 = builder(DataMaps.GROVE_BLOCK_POWER_GENERATORS);
    builder24.add(RootsTags.Blocks.UNITY_GROVE_GENERATORS, List.of(
        new SimpleBlockGenerator(RootsTags.Blocks.UNITY_GROVE_GENERATORS, RootsTags.Groves.UNITY, 5)), false);
    builder24.add(RootsTags.Blocks.UNITY_GROVE_PATHS, List.of(
        new SimpleBlockGenerator(RootsTags.Blocks.UNITY_GROVE_PATHS, RootsTags.Groves.UNITY, 1)), false);
    builder24.add(RootsTags.Blocks.ELEMENTAL_GROVE_GENERATORS, List.of(
        new SimpleBlockGenerator(RootsTags.Blocks.ELEMENTAL_GROVE_GENERATORS, RootsTags.Groves.ELEMENTAL, 5)), false);
    builder24.add(RootsTags.Blocks.ELEMENTAL_GROVE_LIQUID_GENERATORS, List.of(
        new SimpleBlockGenerator(RootsTags.Blocks.ELEMENTAL_GROVE_LIQUID_GENERATORS, RootsTags.Groves.ELEMENTAL, 5)), false);
    builder24.add(RootsTags.Blocks.CULTIVATION_GROVE_GENERATORS, List.of(
        new SimpleBlockGenerator(RootsTags.Blocks.CULTIVATION_GROVE_GENERATORS, RootsTags.Groves.CULTIVATION, 5)), false);
    builder24.add(RootsTags.Blocks.FUNGAL_GROVE_MUSHROOM_GENERATORS, List.of(
        new SimpleBlockGenerator(RootsTags.Blocks.FUNGAL_GROVE_MUSHROOM_GENERATORS, RootsTags.Groves.FUNGAL, 5)), false);
    builder24.add(RootsTags.Blocks.FUNGAL_GROVE_DIRT_GENERATORS, List.of(
        new SimpleBlockGenerator(RootsTags.Blocks.FUNGAL_GROVE_DIRT_GENERATORS, RootsTags.Groves.FUNGAL, 3)), false);
    builder24.add(RootsTags.Blocks.FUNGAL_GROVE_OTHER_GENERATORS, List.of(
        new SimpleBlockGenerator(RootsTags.Blocks.FUNGAL_GROVE_OTHER_GENERATORS, RootsTags.Groves.FUNGAL, 3)), false);
    builder24.add(RootsTags.Blocks.ANIMATE_GROVE_DRAGON_EGG_GENERATORS, List.of(
        new SimpleBlockGenerator(RootsTags.Blocks.ANIMATE_GROVE_DRAGON_EGG_GENERATORS, RootsTags.Groves.ANIMATE, 50)), false);
    builder24.add(RootsTags.Blocks.ANIMATE_GROVE_EGG_GENERATORS, List.of(
        new SimpleBlockGenerator(RootsTags.Blocks.ANIMATE_GROVE_DRAGON_EGG_GENERATORS, RootsTags.Groves.ANIMATE, 8)), false);
    builder24.add(RootsTags.Blocks.ANIMATE_GROVE_GENERATORS, List.of(
        new SimpleBlockGenerator(RootsTags.Blocks.ANIMATE_GROVE_GENERATORS, RootsTags.Groves.ANIMATE, 5)), false);
    builder24.add(RootsTags.Blocks.TWILIGHT_GROVE_GENERATORS, List.of(
        new SimpleBlockGenerator(RootsTags.Blocks.TWILIGHT_GROVE_GENERATORS, RootsTags.Groves.TWILIGHT, 5)), false);
    builder24.add(RootsTags.Blocks.CREATIVE_GROVE_GENERATORS, List.of(
        new SimpleBlockGenerator(RootsTags.Blocks.CREATIVE_GROVE_GENERATORS, RootsTags.Groves.ANY_POWERABLE, 1000)), false);
    builder24.add(RootsTags.Blocks.WILD_GROVE_CAKE_GENERATORS, List.of(new SimpleBlockGenerator(RootsTags.Blocks.WILD_GROVE_CAKE_GENERATORS, RootsTags.Groves.WILD, 20)), false);
    builder24.add(RootsTags.Blocks.WILD_GROVE_CRAFTER_GENERATORS, List.of(new SimpleBlockGenerator(RootsTags.Blocks.WILD_GROVE_CRAFTER_GENERATORS, RootsTags.Groves.WILD, 10)), false);
    builder24.add(RootsTags.Blocks.WILD_GROVE_PYRE_GENERATORS, List.of(new SimpleBlockGenerator(RootsTags.Blocks.WILD_GROVE_PYRE_GENERATORS, RootsTags.Groves.WILD, 10)), false);
    builder24.add(RootsTags.Blocks.WILD_GROVE_LEAF_GENERATORS, List.of(new SimpleBlockGenerator(RootsTags.Blocks.WILD_GROVE_LEAF_GENERATORS, RootsTags.Groves.WILD, 2)), false);
    builder24.add(RootsTags.Blocks.WILD_GROVE_LOG_GENERATORS, List.of(new SimpleBlockGenerator(RootsTags.Blocks.WILD_GROVE_LOG_GENERATORS, RootsTags.Groves.WILD, 2)), false);
    builder24.add(RootsTags.Blocks.WILD_GROVE_GROUND_COVER_GENERATORS, List.of(new SimpleBlockGenerator(RootsTags.Blocks.WILD_GROVE_GROUND_COVER_GENERATORS, RootsTags.Groves.WILD, 2)), false);

    var builder37 = builder(DataMaps.GROVE_ENTITY_POWER_GENERATORS);
    builder37.add(RootsTags.Entities.TAMEABLE, List.of(
        new SimpleEntityGenerator(RootsTags.Entities.TAMEABLE, RootsTags.Groves.ANIMATE, TamedEntityTest.getInstance(), 5)), false);
    builder37.add(RootsTags.Entities.UNTAMEABLE_ANIMALS, List.of(
        new SimpleEntityGenerator(RootsTags.Entities.UNTAMEABLE_ANIMALS, RootsTags.Groves.ANIMATE, new EntityTagTest(RootsTags.Entities.UNTAMEABLE_ANIMALS), 1)), false);
    builder37.add(RootsTags.Entities.SPROUTS, List.of(new SimpleEntityGenerator(RootsTags.Entities.SPROUTS, RootsTags.Groves.ANIMATE, new EntityTagTest(RootsTags.Entities.SPROUTS), 1)), false);

    var builder38 = builder(DataMaps.GROVE_ENTITY_GENERATION_ENTRIES);
    builder38.add(
        ModGroves.ANIMATE,
        List.of(
            new EntityGenerationInfo(
                RootsTags.Entities.TAMEABLE, 2),
            new EntityGenerationInfo(
                RootsTags.Entities.UNTAMEABLE_ANIMALS, 1
            ),
            new EntityGenerationInfo(
                RootsTags.Entities.SPROUTS, 1
            )
        ), false);

    var builder25 = builder(DataMaps.GROVE_BLOCK_GENERATION_ENTRIES);
    builder25.add(ModGroves.UNITY, List.of(
        new BlockGenerationInfo(RootsTags.Blocks.UNITY_GROVE_GENERATORS, 2, Symmetry.RADIAL_SAME_BLOCK),
        new BlockGenerationInfo(RootsTags.Blocks.UNITY_GROVE_PATHS, 30, Symmetry.RADIAL_SAME_BLOCK)
    ), false);
    builder25.add(ModGroves.ELEMENTAL, List.of(
        new BlockGenerationInfo(RootsTags.Blocks.ELEMENTAL_GROVE_GENERATORS, 2, Symmetry.RADIAL_DIFFERENT_SAME_TAG)
    ), false);
    builder25.add(ModGroves.CULTIVATION, List.of(
        new BlockGenerationInfo(RootsTags.Blocks.CULTIVATION_GROVE_GENERATORS, 3, Symmetry.NONE)
    ), false);
    builder25.add(ModGroves.FUNGAL, List.of(
        new BlockGenerationInfo(RootsTags.Blocks.FUNGAL_GROVE_MUSHROOM_GENERATORS, 5, Symmetry.NONE),
        new BlockGenerationInfo(RootsTags.Blocks.FUNGAL_GROVE_DIRT_GENERATORS, 5, Symmetry.NONE),
        new BlockGenerationInfo(RootsTags.Blocks.FUNGAL_GROVE_OTHER_GENERATORS, 8, Symmetry.NONE)
    ), false);
    builder25.add(ModGroves.ANIMATE, List.of(
        new BlockGenerationInfo(RootsTags.Blocks.ANIMATE_GROVE_GENERATORS, 2, Symmetry.NONE),
        new BlockGenerationInfo(RootsTags.Blocks.ANIMATE_GROVE_DRAGON_EGG_GENERATORS, 1, Symmetry.NONE),
        new BlockGenerationInfo(RootsTags.Blocks.ANIMATE_GROVE_EGG_GENERATORS, 3, Symmetry.NONE)
    ), false);
    builder25.add(ModGroves.TWILIGHT, List.of(
        new BlockGenerationInfo(RootsTags.Blocks.TWILIGHT_GROVE_GENERATORS, 1, Symmetry.RADIAL_DIFFERENT_SAME_TAG)
    ), false);

    builder25.add(RootsTags.Groves.ANY_POWERABLE, List.of(
        new BlockGenerationInfo(RootsTags.Blocks.CREATIVE_GROVE_GENERATORS, 1, Symmetry.NONE)
    ), false);

    builder25.add(RootsTags.Groves.WILD, List.of(
        new BlockGenerationInfo(RootsTags.Blocks.WILD_GROVE_GROUND_COVER_GENERATORS, 10, Symmetry.NONE),
        new BlockGenerationInfo(RootsTags.Blocks.WILD_GROVE_PYRE_GENERATORS, 1, Symmetry.NONE),
        new BlockGenerationInfo(RootsTags.Blocks.WILD_GROVE_CRAFTER_GENERATORS, 1, Symmetry.NONE),
        new BlockGenerationInfo(RootsTags.Blocks.WILD_GROVE_LEAF_GENERATORS, 10, Symmetry.NONE),
        new BlockGenerationInfo(RootsTags.Blocks.WILD_GROVE_LOG_GENERATORS, 10, Symmetry.NONE),
        new BlockGenerationInfo(RootsTags.Blocks.WILD_GROVE_CAKE_GENERATORS, 1, Symmetry.NONE)), false
    );

    var builder26 = builder(DataMaps.ADDITIONAL_ANIMAL_HARVEST_LOOT_TABLES);
    builder26.add(EntityType.TURTLE.builtInRegistryHolder(), List.of(RootsAPI.TURTLE_SCUTE), false);
    builder26.add(EntityType.GOAT.builtInRegistryHolder(), List.of(RootsAPI.GOAT_HORN), false);

    var builder27 = builder(DataMaps.GROVE_ACTION_ICONS);
    builder27.add(ModActions.CROP_GROWTH, Items.BONE_MEAL, false);
    builder27.add(ModActions.SPELL_CAST, ModItems.STAFF.get(), false);
    builder27.add(ModActions.START_RITUAL, ModItems.FIRE_STARTER.get(), false);
    builder27.add(ModActions.CRAFT_RECIPE, Items.CRAFTER, false);
    builder27.add(ModActions.CRAFT_ITEM, Items.CRAFTING_TABLE, false);
    builder27.add(ModActions.BRED_ANIMAL, Items.WHEAT, false);
    builder27.add(ModActions.RUNIC_SHEARING, ModItems.RUNIC_SHEARS.get(), false);
    builder27.add(ModActions.SHATTER_BLOCK, Items.IRON_PICKAXE, false);
    builder27.add(ModActions.KILL_ENTITY, Items.IRON_SWORD, false);
    builder27.add(ModActions.TAME_ANIMAL, Items.LEAD, false);
    builder27.add(ModActions.TRADE_VILLAGER, Items.VILLAGER_SPAWN_EGG, false);
    builder27.add(ModActions.TRADE_FAIRY_HUT, ModItems.BROWN_FAIRY_HUT.get(), false);
    builder27.add(ModActions.CURE_VILLAGER, Items.GOLDEN_APPLE, false);
    builder27.add(ModActions.TRADE_PIGLIN, Items.PIGLIN_SPAWN_EGG, false);
    builder27.add(ModActions.EAT_ITEM, Items.BOWL, false);
    builder27.add(ModActions.HARVEST_BEE_HIVE, Items.HONEYCOMB, false);
    builder27.add(ModActions.FILL_COMPOST, Items.COMPOSTER, false);
    builder27.add(ModActions.GROW_HUGE_MUSHROOM, Items.BROWN_MUSHROOM, false);
    builder27.add(ModActions.ARRIVE_DIMENSION, Items.END_PORTAL_FRAME, false);
    builder27.add(ModActions.MILK_COW, Items.MILK_BUCKET, false);
    builder27.add(ModActions.GEAS, ModItems.SPELL_GEAS.get(), false);
    builder27.add(ModActions.LEARN_SPELL, ModItems.PESTLE.get(), false);
    builder27.add(ModActions.LEARN_SPELL_MODIFIER, ModItems.MORTAR.get(), false);
    builder27.add(ModActions.BRUSH_BLOCK, Items.BRUSH, false);

    var builder28 = builder(DataMaps.AUGMENTATION_DATA);
    builder28.add(Attributes.JUMP_STRENGTH, new AugmentationData(Attributes.JUMP_STRENGTH, AttributeModifier.Operation.ADD_VALUE, 0.06, 0.03, 0.3f, 4, 6), false);
    builder28.add(Attributes.ATTACK_DAMAGE, new AugmentationData(Attributes.ATTACK_DAMAGE, AttributeModifier.Operation.ADD_VALUE, 1, 0.5, 0.2f, 2, 3), false);
    builder28.add(Attributes.MAX_HEALTH, new AugmentationData(Attributes.MAX_HEALTH, AttributeModifier.Operation.ADD_VALUE, 2, 1, 0.2f, 2, 3), false);
    builder28.add(Attributes.MOVEMENT_SPEED, new AugmentationData(Attributes.MOVEMENT_SPEED, AttributeModifier.Operation.ADD_VALUE, 0.08, 0.03, 0.2f, 2, 3), false);

    var builder29 = builder(DataMaps.EXTRA_CROP_DATA);
    builder29.add(Blocks.BEETROOTS.builtInRegistryHolder(), Items.BEETROOT, false);
    builder29.add(Blocks.CARROTS.builtInRegistryHolder(), Items.CARROT, false);
    builder29.add(Blocks.POTATOES.builtInRegistryHolder(), Items.POTATO, false);
    builder29.add(Blocks.WHEAT.builtInRegistryHolder(), Items.WHEAT, false);
    builder29.add(Blocks.NETHER_WART.builtInRegistryHolder(), Items.NETHER_WART, false);
    builder29.add(Blocks.COCOA.builtInRegistryHolder(), Items.COCOA_BEANS, false);
    builder29.add(ModBlocks.AUBERGINE_CROP, ModItems.AUBERGINE.value(), false);
    builder29.add(ModBlocks.PERESKIA_CROP, ModItems.PERESKIA.value(), false);
    builder29.add(ModBlocks.MOONGLOW_CROP, ModItems.MOONGLOW.value(), false);
    builder29.add(ModBlocks.SPIRITLEAF_CROP, ModItems.SPIRITLEAF.value(), false);
    builder29.add(ModBlocks.WILDEWHEET_CROP, ModItems.WILDEWHEET.value(), false);
    builder29.add(ModBlocks.WILDROOT_CROP, ModItems.WILDROOT.value(), false);

    var builder30 = builder(DataMaps.DIMENSION_ITEM);

    builder30.add(Items.GRASS_BLOCK.builtInRegistryHolder(), List.of(Level.OVERWORLD), false);
    builder30.add(Items.ANCIENT_DEBRIS.builtInRegistryHolder(), List.of(Level.NETHER), false);
    builder30.add(Items.END_PORTAL_FRAME.builtInRegistryHolder(), List.of(Level.END), false);

    var builder31 = builder(DataMaps.ENTITY_AUGMENTATION_DATA);
    builder31.add(RootsTags.Entities.AUGMENTABLE_JUMP_STRENGTH, List.of(Attributes.JUMP_STRENGTH), false);
    builder31.add(RootsTags.Entities.AUGMENTABLE_ATTACK_DAMAGE, List.of(Attributes.ATTACK_DAMAGE), false);
    builder31.add(RootsTags.Entities.AUGMENTABLE_MOVEMENT_SPEED, List.of(Attributes.MOVEMENT_SPEED), false);
    builder31.add(RootsTags.Entities.AUGMENTABLE_ATTACK_DAMAGE, List.of(Attributes.ATTACK_DAMAGE), false);
    builder31.add(RootsTags.Entities.AUGMENTABLE_MAX_HEALTH, List.of(Attributes.MAX_HEALTH), false);

    var builder32 = builder(DataMaps.SHATTER_COST_MULTIPLIERS);
    builder32.add(RootsTags.Blocks.TIER_00_SHATTER, 0.0, false);
    builder32.add(RootsTags.Blocks.TIER_05_SHATTER, 0.5, false);

    var builder33 = builder(DataMaps.CAN_BREAK_BLOCKS_TAG);
    builder33.add(ModSpells.SHATTER, RootsTags.Blocks.MINEABLE_WITH_SHATTER, false);

    var builder35 = builder(DataMaps.DECAYABLE_DROP_INFO);
    builder35.add(RootsTags.Entities.DECAYABLE_PHANTOMS, new DecayableDropInfo(Items.PHANTOM_MEMBRANE, 0.2f, 0, 2), false);
    builder35.add(RootsTags.Entities.DECAYABLE_SKELETONS, new DecayableDropInfo(Items.BONE, 0.3f, 1, 3), false);
    builder35.add(RootsTags.Entities.DECAYABLE_ZOMBIES, new DecayableDropInfo(Items.ROTTEN_FLESH, 0.3f, 1, 3), false);
    builder35.add(RootsTags.Entities.DECAYABLE_WITHERS, new DecayableDropInfo(Items.COAL, 0.6f, 1, 6), false);

    var builder36 = builder(DataMaps.DECAYABLE_HEALTH_INFO);
    builder36.add(RootsTags.Entities.DECAYABLE_PHANTOMS, new DecayableHealthInfo(RootsTags.Entities.DECAYABLE_PHANTOMS.location(), -4.0, 3), false);
    builder36.add(RootsTags.Entities.DECAYABLE_ZOMBIES, new DecayableHealthInfo(RootsTags.Entities.DECAYABLE_ZOMBIES.location(), -4.0, 3), false);
    builder36.add(RootsTags.Entities.DECAYABLE_SKELETONS, new DecayableHealthInfo(RootsTags.Entities.DECAYABLE_SKELETONS.location(), -4.0, 3), false);
    builder36.add(RootsTags.Entities.DECAYABLE_SKELETONS, new DecayableHealthInfo(RootsTags.Entities.DECAYABLE_SKELETONS.location(), -4.0, 3), false);
    builder36.add(RootsTags.Entities.DECAYABLE_WITHERS, new DecayableHealthInfo(RootsTags.Entities.DECAYABLE_WITHERS.location(), -20.0, 4), false);
  }
}
