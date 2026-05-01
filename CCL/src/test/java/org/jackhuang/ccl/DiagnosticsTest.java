package org.jackhuang.ccl;

import org.jackhuang.ccl.diagnose.Diagnostics;
import org.jackhuang.ccl.diagnose.BugReporter;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class DiagnosticsTest {

    @Test
    void testDiagnosticsReport() {
        Diagnostics.DiagnosticReport report = Diagnostics.generateReport();
        
        assertNotNull(report.systemInfo);
        assertNotNull(report.jvmInfo);
        assertNotNull(report.memoryInfo);
        assertNotNull(report.threadInfo);
        
        // 验证系统信息
        assertTrue(report.systemInfo.containsKey("OS Name"));
        assertTrue(report.systemInfo.containsKey("OS Architecture"));
        assertTrue(report.systemInfo.containsKey("Available Processors"));
        
        // 验证 JVM 信息
        assertTrue(report.jvmInfo.containsKey("Java Version"));
        assertTrue(report.jvmInfo.containsKey("JVM Name"));
        
        // 验证内存信息
        assertTrue(report.memoryInfo.containsKey("Heap Memory Used"));
        assertTrue(report.memoryInfo.containsKey("Max Memory"));
        
        // 验证线程信息
        assertTrue(report.threadInfo.containsKey("Total Threads"));
    }

    @Test
    void testSystemInfoContainsExpectedKeys() {
        Diagnostics.DiagnosticReport report = Diagnostics.generateReport();
        Map<String, String> sysInfo = report.systemInfo;
        
        assertTrue(sysInfo.containsKey("OS Name"));
        assertTrue(sysInfo.containsKey("OS Version"));
        assertTrue(sysInfo.containsKey("OS Architecture"));
        assertTrue(sysInfo.containsKey("Available Processors"));
    }

    @Test
    void testJvmInfoContainsExpectedKeys() {
        Diagnostics.DiagnosticReport report = Diagnostics.generateReport();
        Map<String, String> jvmInfo = report.jvmInfo;
        
        assertTrue(jvmInfo.containsKey("Java Version"));
        assertTrue(jvmInfo.containsKey("Java Vendor"));
        assertTrue(jvmInfo.containsKey("JVM Version"));
        assertTrue(jvmInfo.containsKey("JVM Name"));
    }

    @Test
    void testBugReporter() {
        Exception testException = new RuntimeException("Test error message");
        
        String report = BugReporter.generateReport(testException, "Test description");
        
        assertNotNull(report);
        assertTrue(report.contains("HMCL Bug Report"));
        assertTrue(report.contains("RuntimeException"));
        assertTrue(report.contains("Test error message"));
        assertTrue(report.contains("Test description"));
        assertTrue(report.contains("System Information"));
        assertTrue(report.contains("JVM Information"));
    }

    @Test
    void testErrorSummary() {
        Exception e = new IllegalArgumentException("Invalid argument");
        String summary = BugReporter.getErrorSummary(e);
        
        assertTrue(summary.contains("IllegalArgumentException"));
        assertTrue(summary.contains("Invalid argument"));
    }

    @Test
    void testMemoryMetrics() {
        Diagnostics.DiagnosticReport report = Diagnostics.generateReport();
        Map<String, String> memory = report.memoryInfo;
        
        // 验证内存格式
        String heapUsed = memory.get("Heap Memory Used");
        assertNotNull(heapUsed);
        assertTrue(heapUsed.endsWith(" MB") || heapUsed.endsWith(" KB") || heapUsed.endsWith(" GB"));
    }
}
