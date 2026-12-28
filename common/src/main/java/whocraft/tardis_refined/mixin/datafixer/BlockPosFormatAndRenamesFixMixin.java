package whocraft.tardis_refined.mixin.datafixer;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import net.minecraft.util.datafix.ExtraDataFixUtils;
import net.minecraft.util.datafix.fixes.BlockPosFormatAndRenamesFix;
import net.minecraft.util.datafix.fixes.ItemStackTagFix;
import net.minecraft.util.datafix.fixes.References;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import whocraft.tardis_refined.TREarlyConfig;
import whocraft.tardis_refined.common.blockentity.device.AstralManipulatorBlockEntity;
import whocraft.tardis_refined.common.util.DataFixerHelper;
import whocraft.tardis_refined.constants.DatafixerConstants;
import whocraft.tardis_refined.constants.NbtConstants;

import java.util.List;
import java.util.Map;

@Mixin(BlockPosFormatAndRenamesFix.class)
public abstract class BlockPosFormatAndRenamesFixMixin extends DataFix {

    @Shadow protected abstract TypeRewriteRule createEntityFixer(DSL.TypeReference reference, String entityId, Map<String, String> renames);

    public BlockPosFormatAndRenamesFixMixin(Schema outputSchema, boolean changesType) {
        super(outputSchema, changesType);
    }

    @SuppressWarnings("ModifyVariableMayUseName")
    @ModifyVariable(
            method = "makeRule",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/List;add(Ljava/lang/Object;)Z",
                    ordinal = 0
            )
    )
    public List<TypeRewriteRule> makeRule(List<TypeRewriteRule> list) {
        if (TREarlyConfig.get().use_data_fixer) {
            list.add(
                    this.fixTypeEverywhereTyped(
                            "TARDIS Refined TARDIS BlockPos fix",
                            this.getInputSchema().getType(DataFixerHelper.getTARDISData()),
                            DataFixerHelper::fixTARDISBlockPosData
                    )
            );
            Type<?> itemType = this.getInputSchema().getType(References.ITEM_STACK);
            list.add(
                    this.fixTypeEverywhereTyped(
                            "Sonic Screwdriver Position Fixes",
                            itemType,
                            ItemStackTagFix.createFixer(
                                    itemType, DatafixerConstants.SCREWDRIVER.toString()::equals,
                                    (dynamic) -> dynamic.update(
                                            "linked_manipulator_pos", ExtraDataFixUtils::fixBlockPos
                                    ).update(
                                            "screwdriver_point_a", ExtraDataFixUtils::fixBlockPos
                                    ).update(
                                            "screwdriver_point_b", ExtraDataFixUtils::fixBlockPos
                                    )
                            )
                    )
            );
        }
        return list;
    }

    @Inject(
            method = "addEntityRules",
            at = @At("RETURN")
    )
    public void entity(List<TypeRewriteRule> output, CallbackInfo ci) {
        if (TREarlyConfig.get().use_data_fixer) {
            output.add(
                    this.createEntityFixer(
                            References.ENTITY,
                            DatafixerConstants.CONTROL.toString(),
                            Map.of(NbtConstants.CONSOLE_POS, NbtConstants.CONSOLE_POS)
                    )
            );
        }
    }

    @Inject(
            method = "addBlockEntityRules",
            at = @At("RETURN")
    )
    public void blockEntity(List<TypeRewriteRule> output, CallbackInfo ci) {
        if (TREarlyConfig.get().use_data_fixer) {
            output.add(
                    this.createEntityFixer(
                            References.BLOCK_ENTITY,
                            DatafixerConstants.BULK_HEAD_DOOR_EXT.toString(),
                            Map.of(NbtConstants.MASTER_DOOR, NbtConstants.MASTER_DOOR)
                    )
            );
            output.add(
                    this.createEntityFixer(
                            References.BLOCK_ENTITY,
                            DatafixerConstants.ASTRAL_MANIPULATOR.toString(),
                            Map.of(
                                    AstralManipulatorBlockEntity.MAN_POINT_A, AstralManipulatorBlockEntity.MAN_POINT_A,
                                    AstralManipulatorBlockEntity.MAN_POINT_B, AstralManipulatorBlockEntity.MAN_POINT_B
                            )
                    )
            );
        }
    }

}
