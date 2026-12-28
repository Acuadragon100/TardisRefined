package whocraft.tardis_refined.mixin.datafixer;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import net.minecraft.util.datafix.schemas.V1460;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import whocraft.tardis_refined.TREarlyConfig;
import whocraft.tardis_refined.common.util.DataFixerHelper;
import whocraft.tardis_refined.constants.DatafixerConstants;

import java.util.Map;
import java.util.function.Supplier;

@Mixin(V1460.class)
public class V1460Mixin {

    @Inject(
            method = "registerTypes",
            at = @At("RETURN")
    )
    public void registerTypes(Schema schema, Map<String, Supplier<TypeTemplate>> map, Map<String, Supplier<TypeTemplate>> map2, CallbackInfo ci) {
        if (TREarlyConfig.get().use_data_fixer) {
            schema.registerType(false, DataFixerHelper.getTARDISData(), DSL::remainder);
        }
    }

    @ModifyReturnValue(
            method = "registerEntities",
            at = @At("RETURN")
    )
    public Map<String, Supplier<TypeTemplate>> registerEntities(
            Map<String, Supplier<TypeTemplate>> map, @Local(argsOnly = true) Schema schema
    ) {
        if (TREarlyConfig.get().use_data_fixer) {
            schema.registerSimple(map, DatafixerConstants.CONTROL.toString());
        }
        return map;
    }

    @ModifyReturnValue(
            method = "registerBlockEntities",
            at = @At("RETURN")
    )
    public Map<String, Supplier<TypeTemplate>> registerBlockEntities(
            Map<String, Supplier<TypeTemplate>> map, @Local(argsOnly = true) Schema schema
    ) {
	    if (TREarlyConfig.get().use_data_fixer) {
            schema.registerSimple(map, DatafixerConstants.BULK_HEAD_DOOR_EXT.toString());
            schema.registerSimple(map, DatafixerConstants.ASTRAL_MANIPULATOR.toString());
        }
        return map;
    }

}
