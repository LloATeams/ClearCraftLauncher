package org.jackhuang.ccl.diagnose;

import org.jackhuang.ccl.log.ILogger;
import org.jackhuang.ccl.log.LoggerFactory;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.MemoryUsage;
import java.lang.management.ThreadMXBean;
import java.util.*;

/**
 * 系统诊断工具
 */
public class Diagnostics {
    private static final ILogger logger = LoggerFactory.getLogger(Diagnostics.class);
    
    private static final MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
    private static final ThreadMXBean threadBean = ManagementFactory.getThreadMXBean();
    private static final Runtime runtime = Runtime.getRuntime();

    /**
     * 获取完整的诊断报告
     */
    public static DiagnosticReport generateReport() {
        DiagnosticReport report = new DiagnosticReport();
        
        // 系统信息
        report.systemInfo = collectSystemInfo();
        
        // JVM 信息
        report.jvmInfo = collectJvmInfo();
        
        // 内存信息
        report.memoryInfo = collectMemoryInfo();
        
        // 线程信息
        report.threadInfo = collectThreadInfo();
        
        // 环境变量（敏感信息已过滤）
        report.environment = collectEnvironment();
        
        return report;
    }

    /**
     * 打印诊断报告
     */
    public static void printReport() {
        DiagnosticReport report = generateReport();
        
        logger.info("========================================");
        logger.info("         System Diagnostic Report");
        logger.info("========================================");
        
        // 系统信息
        logger.info("--- System Information ---");
        for (Map.Entry<String, String> entry : report.systemInfo.entrySet()) {
            logger.info("  %s: %s", entry.getKey(), entry.getValue());
        }
        
        // JVM 信息
        logger.info("--- JVM Information ---");
        for (Map.Entry<String, String> entry : report.jvmInfo.entrySet()) {
            logger.info("  %s: %s", entry.getKey(), entry.getValue());
        }
        
        // 内存信息
        logger.info("--- Memory Information ---");
        for (Map.Entry<String, String> entry : report.memoryInfo.entrySet()) {
            logger.info("  %s: %s", entry.getKey(), entry.getValue());
        }
        
        // 线程信息
        logger.info("--- Thread Information ---");
        for (Map.Entry<String, String> entry : report.threadInfo.entrySet()) {
            logger.info("  %s: %s", entry.getKey(), entry.getValue());
        }
        
        logger.info("========================================");
    }

    private static Map<String, String> collectSystemInfo() {
        Map<String, String> info = new LinkedHashMap<>();
        info.put("OS Name", System.getProperty("os.name", "Unknown"));
        info.put("OS Version", System.getProperty("os.version", "Unknown"));
        info.put("OS Architecture", System.getProperty("os.arch", "Unknown"));
        info.put("Available Processors", String.valueOf(runtime.availableProcessors()));
        info.put("System Uptime", formatUptime());
        return info;
    }

    private static Map<String, String> collectJvmInfo() {
        Map<String, String> info = new LinkedHashMap<>();
        info.put("Java Version", System.getProperty("java.version", "Unknown"));
        info.put("Java Vendor", System.getProperty("java.vendor", "Unknown"));
        info.put("JVM Version", System.getProperty("java.vm.version", "Unknown"));
        info.put("JVM Name", System.getProperty("java.vm.name", "Unknown"));
        info.put("JVM Args", truncate(System.getProperty("sun.java.command", ""), 100));
        info.put("Classpath", truncate(System.getProperty("java.class.path", ""), 100));
        return info;
    }

    private static Map<String, String> collectMemoryInfo() {
        Map<String, String> info = new LinkedHashMap<>();
        
        MemoryUsage heap = memoryBean.getHeapMemoryUsage();
        info.put("Heap Memory Used", formatBytes(heap.getUsed()));
        info.put("Heap Memory Max", formatBytes(heap.getMax()));
        info.put("Heap Memory Committed", formatBytes(heap.getCommitted()));
        
        MemoryUsage nonHeap = memoryBean.getNonHeapMemoryUsage();
        info.put("Non-Heap Memory Used", formatBytes(nonHeap.getUsed()));
        info.put("Non-Heap Memory Max", formatBytes(nonHeap.getMax()));
        
        info.put("Max Memory", formatBytes(runtime.maxMemory()));
        info.put("Total Memory", formatBytes(runtime.totalMemory()));
        info.put("Free Memory", formatBytes(runtime.freeMemory()));
        
        return info;
    }

    private static Map<String, String> collectThreadInfo() {
        Map<String, String> info = new LinkedHashMap<>();
        
        Thread[] threads = getThreads();
        int daemonCount = 0;
        int nonDaemonCount = 0;
        
        for (Thread thread : threads) {
            if (thread.isDaemon()) {
                daemonCount++;
            } else {
                nonDaemonCount++;
            }
        }
        
        info.put("Total Threads", String.valueOf(threads.length));
        info.put("Daemon Threads", String.valueOf(daemonCount));
        info.put("Non-Daemon Threads", String.valueOf(nonDaemonCount));
        info.put("Peak Threads", String.valueOf(threadBean.getPeakThreadCount()));
        info.put("Started Threads", String.valueOf(threadBean.getTotalStartedThreadCount()));
        
        return info;
    }

    private static Map<String, String> collectEnvironment() {
        Map<String, String> env = new LinkedHashMap<>();
        
        // 关键环境变量
        String[] keys = {
            "JAVA_HOME", "PATH", "HOME", "USER",
            "LANG", "LC_ALL", "TMPDIR"
        };
        
        for (String key : keys) {
            String value = System.getenv(key);
            if (value != null) {
                // 隐藏敏感信息
                if (key.equals("PATH") || key.equals("HOME")) {
                    value = truncate(value, 80);
                }
                env.put(key, value);
            }
        }
        
        return env;
    }

    private static Thread[] getThreads() {
        ThreadGroup rootGroup = Thread.currentThread().getThreadGroup();
        while (rootGroup.getParent() != null) {
            rootGroup = rootGroup.getParent();
        }
        
        int size = rootGroup.activeCount() * 2;
        Thread[] threads;
        do {
            threads = new Thread[size];
            size = rootGroup.enumerate(threads, true);
        } while (size >= threads.length);
        
        return threads;
    }

    private static String formatBytes(long bytes) {
        if (bytes < 0) return "N/A";
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.2f KB", bytes / 1024.0);
        if (bytes < 1024 * 1024 * 1024) return String.format("%.2f MB", bytes / (1024.0 * 1024));
        return String.format("%.2f GB", bytes / (1024.0 * 1024 * 1024));
    }

    private static String formatUptime() {
        long uptime = ManagementFactory.getRuntimeMXBean().getUptime();
        long seconds = uptime / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        long days = hours / 24;
        
        if (days > 0) {
            return String.format("%d days, %d hours", days, hours % 24);
        }
        if (hours > 0) {
            return String.format("%d hours, %d minutes", hours, minutes % 60);
        }
        if (minutes > 0) {
            return String.format("%d minutes, %d seconds", minutes, seconds % 60);
        }
        return seconds + " seconds";
    }

    private static String truncate(String str, int maxLength) {
        if (str == null || str.length() <= maxLength) {
            return str;
        }
        return str.substring(0, maxLength) + "...";
    }

    /**
     * 诊断报告
     */
    public static class DiagnosticReport {
        public Map<String, String> systemInfo;
        public Map<String, String> jvmInfo;
        public Map<String, String> memoryInfo;
        public Map<String, String> threadInfo;
        public Map<String, String> environment;
    }
}
