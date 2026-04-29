package org.jackhuang.ccl.log;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 简单日志适配器
 */
public class SimpleLoggerAdapter implements LoggerFactory.LoggerAdapter {
    
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    @Override
    public ILogger getLogger(String name) {
        return new SimpleLogger(name);
    }

    private static class SimpleLogger implements ILogger {
        private final String name;
        private volatile boolean traceEnabled = false;
        private volatile boolean debugEnabled = true;

        SimpleLogger(String name) {
            this.name = name;
        }

        @Override
        public void trace(String message) {
            if (traceEnabled) {
                log("TRACE", message, null);
            }
        }

        @Override
        public void trace(String format, Object... args) {
            if (traceEnabled) {
                log("TRACE", String.format(format, args), null);
            }
        }

        @Override
        public void debug(String message) {
            if (debugEnabled) {
                log("DEBUG", message, null);
            }
        }

        @Override
        public void debug(String format, Object... args) {
            if (debugEnabled) {
                log("DEBUG", String.format(format, args), null);
            }
        }

        @Override
        public void info(String message) {
            log("INFO", message, null);
        }

        @Override
        public void info(String format, Object... args) {
            log("INFO", String.format(format, args), null);
        }

        @Override
        public void warn(String message) {
            log("WARN", message, null);
        }

        @Override
        public void warn(String format, Object... args) {
            log("WARN", String.format(format, args), null);
        }

        @Override
        public void error(String message) {
            log("ERROR", message, null);
        }

        @Override
        public void error(String format, Object... args) {
            log("ERROR", String.format(format, args), null);
        }

        @Override
        public void error(String message, Throwable t) {
            log("ERROR", message, t);
        }

        private void log(String level, String message, Throwable t) {
            StringBuilder sb = new StringBuilder();
            sb.append("[").append(LocalDateTime.now().format(FORMATTER)).append("] ");
            sb.append("[").append(level).append("] ");
            sb.append("[").append(name).append("] ");
            sb.append(message);
            if (t != null) {
                sb.append("\n").append(t.getClass().getName()).append(": ").append(t.getMessage());
            }
            System.out.println(sb.toString());
            if (t != null) {
                t.printStackTrace(System.out);
            }
        }
    }
}
