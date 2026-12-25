package net.wisecase2.stutterfix.mixin.server;

import net.minecraft.server.MinecraftServer;
import net.wisecase2.stutterfix.StutterFix;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftServer.class)
public abstract class MinecraftServerMixin {
    @Inject(method = "runServer", at = @At("HEAD"))
    private void stutterfix$captureServerThread(CallbackInfo ci) {
        StutterFix.loadServerThread(Thread.currentThread());
    }

    @Inject(method = "stopServer", at = @At("HEAD"))
    private void stutterfix$releaseServerThread(CallbackInfo ci) {
        StutterFix.isInitializedServerThread = false;
        StutterFix.serverThread = null;
    }
}
