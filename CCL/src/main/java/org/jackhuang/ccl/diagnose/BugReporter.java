package org.jackhuang.ccl.diagnose;

import org.jackhuang.ccl.log.ILogger;
import org.jackhuang.ccl.log.LoggerFactory;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * 问题报告生成器
 */
public class BugReporter {
    private static final ILogger logger = LoggerFactory.getLogger(BugReporter.class);
    
    private static final DateTimeFormatter DATE_FORMAT = 
        DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");

    /**
     * 生成问题报告
     */
    public static String generateReport(Exception exception, String description) {
        StringBuilder report = new StringBuilder();
        
        report.append("=".repeat(60)).append("\n");
        report.append("       HMCL Bug Report\n");
        report.append("=".repeat(60)).append("\n");
        report.append("Generated: ").append(LocalDateTime.now().format(DATE_FORMAT)).append("\n\n");
        
        // 异常信息
        report.append("--- Exception Information ---\n");
        report.append("Exception Type: ").append(exception.getClass().getName()).append("\n");
        report.append("Message: ").append(exception.getMessage()).append("\n\n");
        
        // 堆栈跟踪
        report.append("--- Stack Trace ---\n");
        StringWriter sw = new StringWriter();
        exception.printStackTrace(new PrintWriter(sw));
        report.append(sw.toString()).append("\n");
        
        // 原因链
        if (exception.getCause() != null) {
            report.append("--- Caused By ---\n");
            Throwable cause = exception.getCause();
            int depth = 0;
            while (cause != null && depth < 5) {
                report.append("  ".repeat(depth))
                      .append(cause.getClass().getName())
                      .append(": ")
                      .append(cause.getMessage())
                      .append("\n");
                cause = cause.getCause();
                depth++;
            }
        }
        
        // 用户描述
        if (description != null && !description.isEmpty()) {
            report.append("\n--- User Description ---\n");
            report.append(description).append("\n");
        }
        
        // 系统信息
        report.append("\n--- System Information ---\n");
        Map<String, String> sysInfo = Diagnostics.collectSystemInfo();
        for (Map.Entry<String, String> entry : sysInfo.entrySet()) {
            report.append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
        }
        
        // JVM 信息
        report.append("\n--- JVM Information ---\n");
        Map<String, String> jvmInfo = Diagnostics.collectJvmInfo();
        for (Map.Entry<String, String> entry : jvmInfo.entrySet()) {
            report.append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
        }
        
        return report.toString();
    }

    /**
     * 生成并保存报告到文件
     */
    public static Path saveReport(Exception exception, String description, Path outputDir) throws IOException {
        Files.createDirectories(outputDir);
        
        String timestamp = LocalDateTime.now().format(DATE_FORMAT);
        String filename = "hmcl_bugreport_" + timestamp + ".txt";
        Path reportPath = outputDir.resolve(filename);
        
        String report = generateReport(exception, description);
        Files.writeString(reportPath, report);
        
        logger.info("Bug report saved to: %s", reportPath);
        return reportPath;
    }

    /**
     * 创建包含日志的压缩报告包
     */
    public static Path createBundle(Exception exception, String description, Path logDir, Path outputDir) throws IOException {
        Files.createDirectories(outputDir);
        
        String timestamp = LocalDateTime.now().format(DATE_FORMAT);
        String bundleName = "hmcl_bundle_" + timestamp + ".zip";
        Path bundlePath = outputDir.resolve(bundleName);
        
        try (ZipOutputStream zos = new ZipOutputStream(Files.newOutputStream(bundlePath))) {
            // 添加问题报告
            String report = generateReport(exception, description);
            addToZip(zos, "bug_report.txt", report);
            
            // 添加日志文件
            if (Files.exists(logDir)) {
                Files.walk(logDir)
                    .filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".log"))
                    .forEach(p -> {
                        try {
                            String entryName = "logs/" + p.getFileName().toString();
                            String content = Files.readString(p);
                            addToZip(zos, entryName, content);
                        } catch (IOException e) {
                            logger.warn("Failed to add log file: %s", p);
                        }
                    });
            }
            
            // 添加系统信息
            String sysInfo = Diagnostics.generateReport().toString();
            addToZip(zos, "system_info.txt", sysInfo);
        }
        
        logger.info("Bundle created: %s", bundlePath);
        return bundlePath;
    }

    private static void addToZip(ZipOutputStream zos, String entryName, String content) throws IOException {
        zos.putNextEntry(new ZipEntry(entryName));
        zos.write(content.getBytes());
        zos.closeEntry();
    }

    /**
     * 生成简洁的错误摘要
     */
    public static String getErrorSummary(Exception exception) {
        String type = exception.getClass().getSimpleName();
        String message = exception.getMessage();
        
        if (message == null || message.isEmpty()) {
            return type;
        }
        
        // 截断过长的消息
        if (message.length() > 100) {
            message = message.substring(0, 100) + "...";
        }
        
        return type + ": " + message;
    }

    private static String repeat(String str, int count) {
        return str.repeat(count);
    }
}
