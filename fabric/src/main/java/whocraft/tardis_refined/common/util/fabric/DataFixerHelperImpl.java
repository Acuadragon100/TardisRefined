package whocraft.tardis_refined.common.util.fabric;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import net.minecraft.util.datafix.fixes.References;
import whocraft.tardis_refined.TardisRefined;
import whocraft.tardis_refined.common.capability.fabric.TRComponents;
import whocraft.tardis_refined.common.util.DataFixerHelper;

public class DataFixerHelperImpl {

    public static final DSL.TypeReference TARDIS_COMPONENT = References.reference(TardisRefined.MODID + ":saved_data/tardis_component");

    public static Typed<?> fixTARDISBlockPosData(Typed<?> typed) {
        return typed.update(
                DSL.remainderFinder(),
                t -> t.update("data", data -> data.update(
                        "cardinal_components",
                        components -> components.update(
                                TRComponents.TARDIS_DATA.getId().toString(),
                                DataFixerHelper::fixTARDISBlockPosCommon
                        )
                ))
        );
    }

    public static DSL.TypeReference getTARDISData() {
        return TARDIS_COMPONENT;
    }

}
