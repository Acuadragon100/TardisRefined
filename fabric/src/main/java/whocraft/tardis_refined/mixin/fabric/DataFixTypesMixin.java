package whocraft.tardis_refined.mixin.fabric;

import com.bawnorton.mixinsquared.TargetHandler;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.datafixers.DataFixer;
import com.mojang.serialization.Dynamic;
import net.minecraft.util.datafix.DataFixTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import whocraft.tardis_refined.TREarlyConfig;
import whocraft.tardis_refined.common.util.fabric.DataFixerHelperImpl;

@Mixin(value = DataFixTypes.class, priority = 1500)
public class DataFixTypesMixin {

    @TargetHandler(mixin = "org.ladysnake.cca.mixin.world.common.DataFixTypesMixin", name = "cancelIfCca")
    @ModifyArg(
            method = "@MixinSquared:Handler",
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/spongepowered/asm/mixin/injection/callback/CallbackInfoReturnable;setReturnValue(Ljava/lang/Object;)V"
            )
    )
    private <R, T> R forceRunTARDISDataFixer(
            R dynamic, @Local(argsOnly = true) DataFixer dataFixer,
            @Local(argsOnly = true, ordinal = 0) int oldVersion,
            @Local(argsOnly = true, ordinal = 1) int newVersion
    ) {
        if (!TREarlyConfig.get().use_data_fixer) return dynamic;
        return (R) dataFixer.update(
                DataFixerHelperImpl.TARDIS_COMPONENT, (Dynamic<T>) dynamic, oldVersion, newVersion
        );
    }

}
