package org.jackhuang.ccl.log;

/**
 * 日志接口
 */
public interface ILogger {
    
    void trace(String message);
    void trace(String format, Object... args);
    
    void debug(String message);
    void debug(String format, Object... args);
    
    void info(String message);
    void info(String format, Object... args);
    
    void warn(String message);
    void warn(String format, Object... args);
    
    void error(String message);
    void error(String format, Object... args);
    void error(String message, Throwable t);
}
