package net.wisecase2.stutterfix.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.Component;
import net.wisecase2.stutterfix.StutterFix;

import java.util.function.IntConsumer;

public class StutterFixOptionsGUI extends OptionsSubScreen {
    public StutterFixOptionsGUI(Screen parent, Options options) {
        super(parent, options, Component.translatable("stutterfix.options.name"));
    }

    @Override
    protected void addOptions() {
        StutterFix.ThreadConfigAccess config = null;
    }
}
