package whocraft.tardis_refined.mixin.forge;

import com.mojang.datafixers.DSL;
import net.minecraft.util.datafix.DataFixTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.throwables.MixinError;

// Funny how NeoForge enum extensions don't support the one enum you actually want to extend.
@Mixin(DataFixTypes.class)
public interface DataFixTypesAccessor {

    @Invoker("<init>")
    static DataFixTypes init(String key, int id, DSL.TypeReference reference) {
        throw new MixinError("");
    }

    @Accessor("$VALUES")
    static DataFixTypes[] getValues() {
        throw new MixinError("");
    }

    @Mutable
    @Accessor("$VALUES")
    static void setValues(DataFixTypes[] values) {
        throw new MixinError("");
    }


}
