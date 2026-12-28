package whocraft.tardis_refined.common.util.neoforge;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.util.datafix.fixes.References;
import whocraft.tardis_refined.TardisRefined;
import whocraft.tardis_refined.common.util.DataFixerHelper;
import whocraft.tardis_refined.neoforge.ForgeEnumHelper;

public class DataFixerHelperImpl {

    public static final DSL.TypeReference TARDIS_DATA = References.reference(TardisRefined.MODID + ":saved_data/tardis_component");

    public final static DataFixTypes TARDIS_DATA_TYPE = ForgeEnumHelper.appendDataFixType(
            "TARDIS_REFINED_TARDIS_DATA", DataFixerHelperImpl.TARDIS_DATA
    );

    public static Typed<?> fixTARDISBlockPosData(Typed<?> typed) {
        return typed.update(
                DSL.remainderFinder(),
                t -> t.update("data", DataFixerHelper::fixTARDISBlockPosCommon)
        );
    }

    public static DSL.TypeReference getTARDISData() {
        return TARDIS_DATA;
    }

}
