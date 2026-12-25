package net.wisecase2.stutterfix.mixin.client;

import net.minecraft.client.Minecraft;
import net.wisecase2.stutterfix.StutterFix;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Inject(method = "run", at = @At("HEAD"))
    private void stutterfix$captureRenderThread(CallbackInfo ci) {
        StutterFix.loadRenderThread(Thread.currentThread());
    }

    // Vanilla raises this thread to priority 10 on CPUs with more than four cores.
    // Replace that value with the user's setting after vanilla's call.
    @ModifyArg(
            method = "run",
            at = @At(value = "INVOKE", target = "Ljava/lang/Thread;setPriority(I)V"),
            index = 0
    )
    private int stutterfix$applyConfiguredRenderPriority(int vanillaPriority) {
        return StutterFix.isConfigInitialized
                ? StutterFix.threadconfig.renderThreadPriority
                : vanillaPriority;
    }
}
