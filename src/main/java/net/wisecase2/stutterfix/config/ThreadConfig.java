package net.wisecase2.stutterfix.config;

import com.google.gson.FieldNamingPolicy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.wisecase2.stutterfix.StutterFix;

import java.io.IOException;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public class ThreadConfig {
    public int mainWorkerExecutorCount;
    public int mainWorkerExecutorPriorityCut;
    public int renderThreadPriority;
    public int serverThreadPriority;
    public boolean hideGui;
    private Path configPath;

    private static final Gson GSON = new GsonBuilder()
            .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
            .setPrettyPrinting()
            .excludeFieldsWithModifiers(Modifier.PRIVATE)
            .create();

    public ThreadConfig() {
        int processors = Runtime.getRuntime().availableProcessors();
        mainWorkerExecutorCount = StutterFix.getDefaultStutterFixMainWorkerExecutorCount();
        mainWorkerExecutorPriorityCut = mainWorkerExecutorCount / 2;
        renderThreadPriority = processors > 4 ? 10 : 5;
        serverThreadPriority = processors > 4 ? 8 : 5;
        hideGui = false;
    }

    public void validateConfig() {
        int processors = Math.max(1, Runtime.getRuntime().availableProcessors());
        mainWorkerExecutorCount = clamp(mainWorkerExecutorCount, 1, Math.min(processors, 255));
        mainWorkerExecutorPriorityCut = clamp(mainWorkerExecutorPriorityCut, 0, Math.min(processors, 255));
        renderThreadPriority = clamp(renderThreadPriority, 1, 10);
        serverThreadPriority = clamp(serverThreadPriority, 1, 10);
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    public static ThreadConfig readConfig(String name) {
        Path path = FabricLoader.getInstance().getConfigDir().resolve(name);
        ThreadConfig config = null;

        if (Files.exists(path)) {
            try (var reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                config = GSON.fromJson(reader, ThreadConfig.class);
            } catch (IOException | RuntimeException exception) {
                StutterFix.LOGGER.warn("Could not read StutterFix config; using defaults", exception);
            }
        }

        if (config == null) {
            config = new ThreadConfig();
        }
        config.configPath = path;
        config.validateConfig();
        return config;
    }

    public void saveConfig() {
        try {
            Path directory = configPath.getParent();
            Files.createDirectories(directory);
            Path temporaryPath = configPath.resolveSibling(configPath.getFileName() + ".tmp");
            Files.writeString(temporaryPath, GSON.toJson(this), StandardCharsets.UTF_8);
            try {
                Files.move(temporaryPath, configPath, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException atomicMoveUnsupported) {
                Files.move(temporaryPath, configPath, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException exception) {
            throw new RuntimeException("Couldn't save StutterFix config file", exception);
        }
    }
}
