package whocraft.tardis_refined.compat;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import whocraft.tardis_refined.TardisRefined;
import whocraft.tardis_refined.registry.DeferredRegistry;

public class SublevelPositionRegistry {
    
    public static final ResourceKey<Registry<MapCodec<? extends SublevelAccessor.LoadablePositionReference>>> KEY = ResourceKey.createRegistryKey(new ResourceLocation(TardisRefined.MODID, "sublevel_position_reference"));

    public static final DeferredRegistry<MapCodec<? extends SublevelAccessor.LoadablePositionReference>> DEFERRED = DeferredRegistry.createCustom(TardisRefined.MODID, KEY, true);

    public static final Registry<MapCodec<? extends SublevelAccessor.LoadablePositionReference>> REGISTRY = DEFERRED.getRegistry();

    static {
        if (ModCompatChecker.valkyrienSkies()) {
            //DEFERRED.register("valkyrien_skies", () -> SableSublevelAccessor.LoadableSablePosition.CODEC);
        }
    }
}
