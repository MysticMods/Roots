package mysticmods.roots.api.reference;

import mysticmods.roots.api.RootsAPI;
import net.minecraft.resources.ResourceLocation;

public interface GLMs {
  ResourceLocation AUBERGINE_SHORT_GRASS = RootsAPI.rl("aubergine_from_short_grass");
  ResourceLocation WILDROOT_SHORT_GRASS = RootsAPI.rl("wildroot_from_short_grass");
  ResourceLocation GROVE_SPORES_SHORT_GRASS = RootsAPI.rl("grove_spores_from_short_grass");

  ResourceLocation AUBERGINE_TALL_GRASS = RootsAPI.rl("aubergine_from_tall_grass");
  ResourceLocation WILDROOT_TALL_GRASS = RootsAPI.rl("wildroot_from_tall_grass");
  ResourceLocation GROVE_SPORES_TALL_GRASS = RootsAPI.rl("grove_spores_from_tall_grass");

  ResourceLocation GROVE_SPORES_SINGLE = RootsAPI.rl("grove_spores_from_forageable_single_blocks");
  ResourceLocation GROVE_SPORES_DOUBLE = RootsAPI.rl("grove_spores_from_foragable_double_blocks");
  ResourceLocation GROVE_SPORES_SINGLE_WATERLOGGED = RootsAPI.rl("grove_spores_from_waterlogged_foragable_single_blocks");
  ResourceLocation GROVE_SPORES_DOUBLE_WATERLOGGED = RootsAPI.rl("grove_spores_from_waterlogged_foragable_double_blocks");

  ResourceLocation WILDROOT_SINGLE = RootsAPI.rl("wildroot_from_forageable_single_blocks");
  ResourceLocation WILDROOT_DOUBLE = RootsAPI.rl("wildroot_from_foragable_double_blocks");
}
