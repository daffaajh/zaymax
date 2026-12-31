package com.zaymax.util;

import java.lang.management.ManagementFactory;
import java.lang.management.OperatingSystemMXBean;
import java.lang.reflect.Method;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Zero-render-thread-overhead CPU and RAM telemetry monitor.
 * Samples OS/JVM metrics once per second on a single low-priority daemon thread
 * so the Minecraft render thread only reads volatile primitives.
 */
public final class CpuMonitor {
    private static final AtomicBoolean STARTED = new AtomicBoolean(false);
    private static volatile int cachedCpuPercent = -1;
    private static volatile long cachedUsedMb = 0;
    private static volatile long cachedMaxMb = 0;

    private static Method cpuLoadMethod;
    private static Object osBean;

    private CpuMonitor() {}

    public static void start() {
        if (!STARTED.compareAndSet(false, true)) {
            return;
        }
        initBean();
        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "Zaymax-Telemetry");
            t.setDaemon(true);
            t.setPriority(Thread.MIN_PRIORITY);
            return t;
        });
        scheduler.scheduleAtFixedRate(CpuMonitor::sample, 0L, 1000L, TimeUnit.MILLISECONDS);
    }

    private static void initBean() {
        try {
            OperatingSystemMXBean bean = ManagementFactory.getOperatingSystemMXBean();
            osBean = bean;
            Class<?> sunClass = Class.forName("com.sun.management.OperatingSystemMXBean");
            if (sunClass.isInstance(bean)) {
                try {
                    cpuLoadMethod = sunClass.getMethod("getCpuLoad");
                } catch (NoSuchMethodException e) {
                    cpuLoadMethod = sunClass.getMethod("getSystemCpuLoad");
                }
            }
        } catch (Throwable ignored) {
            cpuLoadMethod = null;
        }
    }

    private static void sample() {
        try {
            Runtime rt = Runtime.getRuntime();
            long max = rt.maxMemory();
            long used = rt.totalMemory() - rt.freeMemory();
            cachedMaxMb = max >> 20;
            cachedUsedMb = used >> 20;

            if (cpuLoadMethod != null && osBean != null) {
                Object val = cpuLoadMethod.invoke(osBean);
                if (val instanceof Double d && d >= 0.0) {
                    int pct = (int) Math.round(d * 100.0);
                    cachedCpuPercent = Math.max(0, Math.min(100, pct));
                }
            }
        } catch (Throwable ignored) {
            // Never crash telemetry daemon
        }
    }

    public static int getCpuPercent() {
        return cachedCpuPercent;
    }

    public static long getUsedRamMb() {
        return cachedUsedMb;
    }

    public static long getMaxRamMb() {
        return cachedMaxMb;
    }
}
