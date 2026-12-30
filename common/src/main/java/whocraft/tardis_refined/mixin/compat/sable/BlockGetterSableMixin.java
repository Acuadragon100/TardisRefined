package whocraft.tardis_refined.mixin.compat.sable;

import com.bawnorton.mixinsquared.TargetHandler;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import whocraft.tardis_refined.common.block.shell.RedirectBlock;

@Mixin(value = BlockGetter.class, priority = 1600)
public interface BlockGetterSableMixin {

    @TargetHandler(name = "lambda$originalClip$0", mixin = "dev.ryanhcode.sable.mixin.clip_overwrite.BlockGetterMixin")
    @Inject(
            method = "@MixinSquared:Handler",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/BlockGetter;getFluidState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/material/FluidState;"
            ),
            require = 0
    )
    private static void sableClipFix(
            BlockGetter level, ClipContext clipContextx, BlockPos orgPos, CallbackInfoReturnable<BlockHitResult> cir,
            @Local(argsOnly = true) LocalRef<BlockPos> blockPos, @SuppressWarnings("LocalMayUseName") @Local LocalRef<BlockState> blockState
    ) {
        RedirectBlock.handleClip(level, clipContextx, orgPos, blockPos, blockState);
    }

}
