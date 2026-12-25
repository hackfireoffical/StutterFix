package net.wisecase2.stutterfix;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.TracingExecutor;
import net.wisecase2.stutterfix.config.ThreadConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.ForkJoinWorkerThread;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public class StutterFix implements ModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("stutterfix");

    public static volatile boolean isConfigInitialized;
    public static ThreadConfig threadconfig = new ThreadConfig();
    public static ExecutorService saveThread = Executors.newSingleThreadExecutor(r -> {
        Thread thread = new Thread(r, "StutterFix Config Saver");
        thread.setDaemon(true);
        return thread;
    });

    public static volatile TracingExecutor mainWorkerExecutor;
    public static volatile Thread renderThread;
    public static volatile Thread serverThread;

    public static volatile boolean isInitializedMainWorkerExecutor;
    public static volatile boolean isInitializedRenderThread;
    public static volatile boolean isInitializedServerThread;

    @Override
    public void onInitialize() {
        threadconfig = ThreadConfig.readConfig("stutterfix-config.json");
        isConfigInitialized = true;
        reloadAllConfigs();
        saveConfigAsync();
        LOGGER.info("StutterFix initialized: {} background workers", threadconfig.mainWorkerExecutorCount);
    }

    public static synchronized void loadMainWorkerExecutor() {
        int requestedThreads = isConfigInitialized
                ? threadconfig.mainWorkerExecutorCount
                : getDefaultStutterFixMainWorkerExecutorCount();
        int requestedCutoff = isConfigInitialized
                ? threadconfig.mainWorkerExecutorPriorityCut
                : requestedThreads / 2;

        final int threadCount = Math.max(1, Math.min(255, requestedThreads));
        final int threadCut = Math.max(0, Math.min(255, requestedCutoff));

        TracingExecutor previous = mainWorkerExecutor;
        if (previous != null) {
            previous.service().shutdown();
        }

        AtomicInteger nextWorkerId = new AtomicInteger(0);
        ForkJoinPool pool = new ForkJoinPool(threadCount, forkJoinPool -> {
            int workerId = nextWorkerId.getAndIncrement();
            ForkJoinWorkerThread worker = new ForkJoinWorkerThread(forkJoinPool) {
                @Override
                protected void onTermination(Throwable throwable) {
                    if (throwable != null) {
                        LOGGER.warn("{} terminated with an error", getName(), throwable);
                    } else {
                        LOGGER.debug("{} shut down", getName());
                    }
                    super.onTermination(throwable);
                }
            };
            worker.setName("Worker-Main-" + workerId);
            if (workerId >= threadCut) {
                worker.setPriority(Thread.MIN_PRIORITY);
            }
            return worker;
        }, StutterFix::uncaughtExceptionHandler, true);

        mainWorkerExecutor = new TracingExecutor(pool);
        isInitializedMainWorkerExecutor = true;
    }

    public static void loadRenderThread(Thread thread) {
        renderThread = thread;
        isInitializedRenderThread = true;
        configPriorityRenderThread();
    }

    public static void loadServerThread(Thread thread) {
        serverThread = thread;
        isInitializedServerThread = true;
        configPriorityServerThread();
    }

    public static void configPriorityRenderThread() {
        Thread thread = renderThread;
        if (isConfigInitialized && thread != null) {
            thread.setPriority(threadconfig.renderThreadPriority);
        }
    }

    public static void configPriorityServerThread() {
        Thread thread = serverThread;
        if (isConfigInitialized && thread != null) {
            thread.setPriority(threadconfig.serverThreadPriority);
        }
    }

    public static void reloadAllConfigs() {
        loadMainWorkerExecutor();
        configPriorityRenderThread();
        configPriorityServerThread();
    }

    public static void saveConfigAsync() {
        if (threadconfig != null) {
            saveThread.execute(() -> {
                try {
                    threadconfig.saveConfig();
                } catch (RuntimeException exception) {
                    LOGGER.error("Unable to save StutterFix configuration", exception);
                }
            });
        }
    }

    public static void shutdownWorkerExecutor() {
        TracingExecutor executor = mainWorkerExecutor;
        mainWorkerExecutor = null;
        isInitializedMainWorkerExecutor = false;
        if (executor != null) {
            executor.service().shutdown();
        }
    }

    public static int getDefaultStutterFixMainWorkerExecutorCount() {
        int processors = Runtime.getRuntime().availableProcessors();
        int vanillaCount = getDefaultVanillaMainWorkerExecutorCount();
        int stutterFixCount = processors >= 6 ? processors - 5 : 1;
        return Math.max(1, Math.min(vanillaCount, stutterFixCount));
    }

    public static int getDefaultVanillaMainWorkerExecutorCount() {
        int processors = Runtime.getRuntime().availableProcessors();
        return Math.max(1, Math.min(processors - 1, getMaxBackgroundThreads()));
    }

    public static int getMaxBackgroundThreads() {
        String value = System.getProperty("max.bg.threads");
        if (value != null) {
            try {
                int parsed = Integer.parseInt(value);
                if (parsed >= 1 && parsed <= 255) {
                    return parsed;
                }
            } catch (NumberFormatException ignored) {
                // Use the vanilla fallback.
            }
        }
        return 255;
    }

    public static void uncaughtExceptionHandler(Thread thread, Throwable throwable) {
        LOGGER.error("Uncaught exception in background worker {}", thread.getName(), throwable);
    }
}
