package com.mycompany.mideation.monitoring;

import java.io.File;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.MemoryUsage;
import java.lang.management.RuntimeMXBean;
import java.lang.management.ThreadMXBean;
import java.util.LinkedHashMap;
import java.util.Map;

public class RuntimeMetricsService {

    public Map<String, Object> collect() {
        Map<String, Object> metrics = new LinkedHashMap<>();

        RuntimeMXBean runtime = ManagementFactory.getRuntimeMXBean();
        MemoryMXBean memory = ManagementFactory.getMemoryMXBean();
        ThreadMXBean threads = ManagementFactory.getThreadMXBean();
        MemoryUsage heap = memory.getHeapMemoryUsage();

        long heapUsed = heap.getUsed();
        long heapMax = heap.getMax();
        double heapUsedPercent = heapMax > 0 ? percent(heapUsed, heapMax) : 0;

        metrics.put("startedAt", AppEventRegistry.getStartedAt().toString());
        metrics.put("uptimeMillis", runtime.getUptime());
        metrics.put("jvmName", runtime.getVmName());
        metrics.put("jvmVersion", runtime.getVmVersion());
        metrics.put("heapUsedBytes", heapUsed);
        metrics.put("heapMaxBytes", heapMax);
        metrics.put("heapUsedPercent", heapUsedPercent);
        metrics.put("threadCount", threads.getThreadCount());
        metrics.put("daemonThreadCount", threads.getDaemonThreadCount());
        metrics.put("availableProcessors", Runtime.getRuntime().availableProcessors());

        addCpuMetrics(metrics);
        addDiskMetrics(metrics);

        return metrics;
    }

    private void addCpuMetrics(Map<String, Object> metrics) {
        java.lang.management.OperatingSystemMXBean bean = ManagementFactory.getOperatingSystemMXBean();
        metrics.put("systemLoadAverage", bean.getSystemLoadAverage());

        if (bean instanceof com.sun.management.OperatingSystemMXBean) {
            com.sun.management.OperatingSystemMXBean osBean = (com.sun.management.OperatingSystemMXBean) bean;
            double processCpu = osBean.getProcessCpuLoad();
            double systemCpu = osBean.getCpuLoad();
            metrics.put("processCpuPercent", processCpu >= 0 ? round(processCpu * 100) : null);
            metrics.put("systemCpuPercent", systemCpu >= 0 ? round(systemCpu * 100) : null);
        } else {
            metrics.put("processCpuPercent", null);
            metrics.put("systemCpuPercent", null);
        }
    }

    private void addDiskMetrics(Map<String, Object> metrics) {
        File root = new File(System.getProperty("user.dir")).getAbsoluteFile();
        File probe = root;
        while (probe != null && !probe.exists()) {
            probe = probe.getParentFile();
        }
        if (probe == null) {
            probe = File.listRoots().length > 0 ? File.listRoots()[0] : root;
        }

        long total = probe.getTotalSpace();
        long free = probe.getFreeSpace();
        long used = total > 0 ? total - free : 0;

        metrics.put("diskPath", probe.getAbsolutePath());
        metrics.put("diskTotalBytes", total);
        metrics.put("diskFreeBytes", free);
        metrics.put("diskUsedBytes", used);
        metrics.put("diskUsedPercent", total > 0 ? percent(used, total) : 0);
    }

    private double percent(long value, long total) {
        return round((value * 100.0) / total);
    }

    private double round(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}
