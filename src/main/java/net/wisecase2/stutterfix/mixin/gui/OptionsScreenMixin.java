package net.wisecase2.stutterfix.mixin.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.network.chat.Component;
import net.wisecase2.stutterfix.StutterFix;
import net.wisecase2.stutterfix.gui.StutterFixOptionsGUI;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(OptionsScreen.class)
public abstract class OptionsScreenMixin {
    @Shadow
    @Final
    private HeaderAndFooterLayout layout;

    @Inject(method = "init", at = @At("TAIL"))
    private void stutterfix$addOptionsButton(CallbackInfo ci) {
        if (StutterFix.threadconfig.hideGui) {
            return;
        }

        Button button = Button.builder(Component.translatable("stutterfix.name"), ignored -> {
            Minecraft minecraft = Minecraft.getInstance();
            minecraft.setScreenAndShow(new StutterFixOptionsGUI(
                    (Screen) (Object) this,
                    minecraft.options
            ));
        }).width(200).build();

        this.layout.addToFooter(button);
        this.layout.arrangeElements();
    }
}
