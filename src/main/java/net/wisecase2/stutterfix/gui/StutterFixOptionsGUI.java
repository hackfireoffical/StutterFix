package net.wisecase2.stutterfix.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.Component;
import net.wisecase2.stutterfix.StutterFix;
import net.wisecase2.stutterfix.config.ThreadConfig;

import java.util.function.IntConsumer;

public class StutterFixOptionsGUI extends OptionsSubScreen {
    public StutterFixOptionsGUI(Screen parent, Options options) {
        super(parent, options, Component.translatable("stutterfix.options.name"));
    }

    @Override
    protected void addOptions() {
        ThreadConfig config = StutterFix.threadconfig;
        int maxThreads = Math.max(1, Math.min(255, Runtime.getRuntime().availableProcessors()));

        addIntegerOption(
                "Worker threads count",
                "Number of background workers used for chunk and other background tasks. Fewer workers can reduce CPU contention but may slow chunk generation.",
                1, maxThreads, config.mainWorkerExecutorCount,
                value -> {
                    config.mainWorkerExecutorCount = value;
                    StutterFix.loadMainWorkerExecutor();
                });

        addIntegerOption(
                "Worker priority cutoff",
                "Workers with an ID at or above this cutoff use the lowest Java thread priority.",
                0, maxThreads, Math.min(config.mainWorkerExecutorPriorityCut, maxThreads),
                value -> {
                    config.mainWorkerExecutorPriorityCut = value;
                    StutterFix.loadMainWorkerExecutor();
                });

        addIntegerOption(
                "Render thread priority",
                "Priority of the client game/render thread. Operating systems may ignore or limit priority changes.",
                1, 10, config.renderThreadPriority,
                value -> {
                    config.renderThreadPriority = value;
                    StutterFix.configPriorityRenderThread();
                });

        if (StutterFix.isInitializedServerThread) {
            addIntegerOption(
                    "Integrated server thread priority",
                    "Priority of the single-player integrated server thread. Operating systems may ignore or limit priority changes.",
                    1, 10, config.serverThreadPriority,
                    value -> {
                        config.serverThreadPriority = value;
                        StutterFix.configPriorityServerThread();
                    });
        }
    }

    private void addIntegerOption(String name, String help, int min, int max, int current, IntConsumer setter) {
        this.list.addBig(new OptionInstance<Integer>(
                name,
                OptionInstance.cachedConstantTooltip(Component.literal(help)),
                (caption, value) -> Options.genericValueLabel(caption, Component.literal(Integer.toString(value))),
                new OptionInstance.IntRange(min, max),
                current,
                setter::accept));
    }

    @Override
    public void removed() {
        StutterFix.saveConfigAsync();
        super.removed();
    }
}
