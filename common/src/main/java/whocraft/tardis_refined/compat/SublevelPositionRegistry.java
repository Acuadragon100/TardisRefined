package whocraft.tardis_refined.compat;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import whocraft.tardis_refined.TardisRefined;
import whocraft.tardis_refined.compat.valkyrienskies.VSAccessor;
import whocraft.tardis_refined.registry.DeferredRegistry;

import java.util.Optional;
import java.util.function.Supplier;

public class SublevelPositionRegistry {
    
    public static final ResourceKey<Registry<MapCodec<? extends SublevelAccessor.LoadablePositionReference>>> KEY = ResourceKey.createRegistryKey(new ResourceLocation(TardisRefined.MODID, "sublevel_position_reference"));

    public static final DeferredRegistry<MapCodec<? extends SublevelAccessor.LoadablePositionReference>> DEFERRED = DeferredRegistry.createCustom(TardisRefined.MODID, KEY, true);

    public static final Supplier<Registry<MapCodec<? extends SublevelAccessor.LoadablePositionReference>>> REGISTRY = DEFERRED::getRegistry;

	private static class Dummy implements SublevelAccessor.LoadablePositionReference {

		private static final MapCodec<Dummy> CODEC = MapCodec.unit(new Dummy());

		private Dummy() {}

		@Override
		public Optional<SublevelAccessor.PositionReference> tryLoad(MinecraftServer server) {
			return Optional.empty();
		}

        @Override
        public MapCodec<? extends SublevelAccessor.LoadablePositionReference> codec() {
            return CODEC;
        }
    }

    static {
	    DEFERRED.register("dummy", () -> Dummy.CODEC); // Needed because game crashes when registry is empty.
        if (ModCompatChecker.valkyrienSkies()) {
            DEFERRED.register("valkyrien_skies", () -> VSAccessor.VSPos.CODEC);
        }
    }
}
