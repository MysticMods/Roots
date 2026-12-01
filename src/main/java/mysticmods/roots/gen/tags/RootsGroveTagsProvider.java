package mysticmods.roots.gen.tags;

import mysticmods.roots.api.RootsAPI;
import mysticmods.roots.api.RootsTags;
import mysticmods.roots.api.grove.Grove;
import mysticmods.roots.api.registry.RootsRegistries;
import mysticmods.roots.init.ModGroves;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.IntrinsicHolderTagsProvider;

import java.util.concurrent.CompletableFuture;

public final class RootsGroveTagsProvider extends IntrinsicHolderTagsProvider<Grove> {


  public RootsGroveTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> provider, @org.jetbrains.annotations.Nullable net.neoforged.neoforge.common.data.ExistingFileHelper existingFileHelper) {
    super(output, RootsRegistries.Keys.GROVES, provider, p_256665_ -> p_256665_.builtInRegistryHolder()
        .getKey(), RootsAPI.MODID, existingFileHelper);
  }

  @Override
  protected void addTags(HolderLookup.Provider provider) {
    tag(RootsTags.Groves.WILD).add(ModGroves.WILD.get());
    tag(RootsTags.Groves.UNITY).add(ModGroves.UNITY.get());
    tag(RootsTags.Groves.ELEMENTAL).add(ModGroves.ELEMENTAL.get());
    tag(RootsTags.Groves.ANIMATE).add(ModGroves.ANIMATE.get());
    tag(RootsTags.Groves.HOLLOW).add(ModGroves.HOLLOW.get());
    tag(RootsTags.Groves.TWILIGHT).add(ModGroves.TWILIGHT.get());
    tag(RootsTags.Groves.CULTIVATION).add(ModGroves.CULTIVATION.get());
    tag(RootsTags.Groves.FUNGAL).add(ModGroves.FUNGAL.get());
    //noinspection unchecked
    tag(RootsTags.Groves.ANY).addTags(RootsTags.Groves.UNITY, RootsTags.Groves.ELEMENTAL, RootsTags.Groves.ANIMATE, RootsTags.Groves.TWILIGHT, RootsTags.Groves.CULTIVATION, RootsTags.Groves.FUNGAL, RootsTags.Groves.WILD);
    //noinspection unchecked
    tag(RootsTags.Groves.ANY_ACTIVATABLE).addTags(RootsTags.Groves.UNITY, RootsTags.Groves.ELEMENTAL, RootsTags.Groves.ANIMATE, RootsTags.Groves.TWILIGHT, RootsTags.Groves.CULTIVATION, RootsTags.Groves.FUNGAL);
    tag(RootsTags.Groves.ANY_POWERABLE).addTag(RootsTags.Groves.ANY_ACTIVATABLE).addTag(RootsTags.Groves.WILD);
    //noinspection unchecked
    tag(RootsTags.Groves.CARES_ABOUT_PACIFIST).addTags(RootsTags.Groves.ANIMATE, RootsTags.Groves.TWILIGHT);
  }

  @Override
  public String getName() {
    return "Roots Grove Tags";
  }
}
