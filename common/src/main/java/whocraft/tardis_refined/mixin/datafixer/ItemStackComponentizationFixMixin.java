package whocraft.tardis_refined.mixin.datafixer;

import com.mojang.serialization.Dynamic;
import net.minecraft.util.datafix.fixes.ItemStackComponentizationFix;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import whocraft.tardis_refined.TREarlyConfig;
import whocraft.tardis_refined.common.blockentity.shell.GlobalShellBlockEntity;
import whocraft.tardis_refined.common.items.TRItemData;
import whocraft.tardis_refined.constants.NbtConstants;

import java.util.Map;
import java.util.stream.Stream;

@Mixin(ItemStackComponentizationFix.class)
public class ItemStackComponentizationFixMixin {

    @Inject(method = "fixItemStack", at = @At("TAIL"))
    private static void fixItemComponents(
            ItemStackComponentizationFix.ItemStackData stack, Dynamic<?> dynamic, CallbackInfo ci
    ) {
        if (TREarlyConfig.get().use_data_fixer) {
            stack.moveTagToComponent(
                    "screwdriver_mode", TRItemData.SCREWDRIVER_MODE.getId().toString()
            );
            stack.moveTagToComponent(
                    "linked_manipulator_pos", TRItemData.LINKED_MANIPULATOR_POS.getId().toString()
            );
            stack.moveTagToComponent(
                    "screwdriver_point_a", TRItemData.SCREWDRIVER_POINT_A.getId().toString()
            );
            stack.moveTagToComponent(
                    "screwdriver_point_b", TRItemData.SCREWDRIVER_POINT_B.getId().toString()
            );
            stack.moveTagToComponent(
                    "screwdriver_b_was_last_updated_pos", TRItemData.SCREWDRIVER_B_WAS_LAST_UPDATED.getId().toString()
            );

            stack.moveTagToComponent(
                    "potentialDim", TRItemData.POTENTIAL_DIM.getId().toString()
            );
            stack.moveTagToComponent(
                    "savedDim", TRItemData.SAVED_DIM.getId().toString()
            );
            stack.moveTagToComponent(
                    "timer", TRItemData.TIMER.getId().toString()
            );

            stack.moveTagToComponent(
                    NbtConstants.KEYCHAIN,
                    TRItemData.KEYCHAIN.getId().toString(),
                    dynamic.createList(Stream.of())
            );

            stack.moveTagToComponent(
                    GlobalShellBlockEntity.SETUP_DATA,
                    TRItemData.SETUP_STATE.getId().toString(),
                    dynamic.createMap(Map.of())
            );
        }
    }

}
