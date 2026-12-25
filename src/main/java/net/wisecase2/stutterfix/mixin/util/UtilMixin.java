package net.wisecase2.stutterfix.mixin.util;

import net.minecraft.TracingExecutor;
import net.minecraft.util.Util;
import net.wisecase2.stutterfix.StutterFix;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Util.class)
public abstract class UtilMixin {
    /**
     * Replaces the vanilla background pool while preserving Minecraft's tracing wrapper.
     */
    @Overwrite
    public static TracingExecutor backgroundExecutor() {
        if (StutterFix.mainWorkerExecutor == null) {
            StutterFix.loadMainWorkerExecutor();
        }
        return StutterFix.mainWorkerExecutor;
    }

    @Inject(method = "shutdownExecutors", at = @At("HEAD"))
    private static void stutterfix$shutdownCustomPool(CallbackInfo ci) {
        StutterFix.shutdownWorkerExecutor();
    }
}
