package whocraft.tardis_refined.common.util;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.serialization.Dynamic;
import dev.architectury.injectables.annotations.ExpectPlatform;
import net.minecraft.util.datafix.ExtraDataFixUtils;
import whocraft.tardis_refined.constants.NbtConstants;

public class DataFixerHelper {

    @ExpectPlatform
    public static Typed<?> fixTARDISBlockPosData(Typed<?> typed) {
        throw new RuntimeException(PlatformWarning.addWarning(DataFixerHelper.class));
    }

    public static <T> Dynamic<T> fixTARDISBlockPosCommon(Dynamic<T> tardis) {
        return tardis.update(
                NbtConstants.TARDIS_IM_AIRLOCK_CENTER, ExtraDataFixUtils::fixBlockPos
        ).update(
                NbtConstants.CURRENT_CONSOLE_POS, ExtraDataFixUtils::fixBlockPos
        ).update(
                NbtConstants.TARDIS_INTERNAL_DOOR_POSITION, ExtraDataFixUtils::fixBlockPos
        );
    }

    @ExpectPlatform
    public static DSL.TypeReference getTARDISData() {
        throw new RuntimeException(PlatformWarning.addWarning(DataFixerHelper.class));
    }

}
