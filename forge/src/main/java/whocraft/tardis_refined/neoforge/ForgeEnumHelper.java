package whocraft.tardis_refined.neoforge;

import com.mojang.datafixers.DSL;
import net.minecraft.util.datafix.DataFixTypes;
import whocraft.tardis_refined.mixin.forge.DataFixTypesAccessor;

// This is primarily a workaround because NeoForge is still using outdated mixin on 1.21.1.
// On Fabric, you should use proper [enum extensions](https://docs.fabricmc.net/develop/class-tweakers/enum-extension) (feel free to skip the class tweaker step, only the mixin is needed).
// TODO Use a proper enum extension instead when Mixin 0.17.1 is available, or if the classes actually supported by NeoForge.
public class ForgeEnumHelper {
    
    public static DataFixTypes appendDataFixType(
            String name, DSL.TypeReference reference
    ) {
        var values = DataFixTypesAccessor.getValues();
        var type = DataFixTypesAccessor.init(name, values.length, reference);
        var newValues = new DataFixTypes[values.length+1];
        System.arraycopy(values, 0, newValues, 0, values.length);
        newValues[values.length] = type;
        DataFixTypesAccessor.setValues(newValues);
        return type;
    }
    
}
