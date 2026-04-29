package org.jackhuang.ccl.log;

/**
 * 日志工厂
 */
public final class LoggerFactory {
    
    private static volatile LoggerAdapter adapter = new SimpleLoggerAdapter();

    private LoggerFactory() {
        throw new UnsupportedOperationException("Utility class");
    }

    public static void setAdapter(LoggerAdapter adapter) {
        LoggerFactory.adapter = adapter;
    }

    public static ILogger getLogger(Class<?> clazz) {
        return adapter.getLogger(clazz.getName());
    }

    public static ILogger getLogger(String name) {
        return adapter.getLogger(name);
    }

    public interface LoggerAdapter {
        ILogger getLogger(String name);
    }
}
