package org.jackhuang.hmcl.config;

import org.jackhuang.ccl.io.FileUtils;
import org.jackhuang.ccl.log.ILogger;
import org.jackhuang.ccl.log.LoggerFactory;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * HMCL 全局配置管理器
 */
public class ConfigManager {
    private static final ILogger logger = LoggerFactory.getLogger(ConfigManager.class);
    
    private static final String CONFIG_FILE = "config/hmcl.properties";
    private static final String ACCOUNTS_FILE = "config/accounts.json";
    private static final String SETTINGS_FILE = "config/settings.json";
    
    private final Path configDir;
    private final GlobalConfig globalConfig;
    private final Map<String, Object> settings;

    public ConfigManager(Path configDir) {
        this.configDir = configDir;
        this.settings = new ConcurrentHashMap<>();
        this.globalConfig = new GlobalConfig();
        
        loadAll();
    }

    private void loadAll() {
        loadGlobalConfig();
        loadSettings();
    }

    /**
     * 加载全局配置
     */
    public void loadGlobalConfig() {
        Path configPath = configDir.resolve(CONFIG_FILE);
        if (!Files.exists(configPath)) {
            logger.info("配置文件不存在，使用默认配置");
            saveGlobalConfig();
            return;
        }
        
        try (InputStream is = Files.newInputStream(configPath)) {
            Properties props = new Properties();
            props.load(is);
            
            globalConfig.javaPath = props.getProperty("java.path", "java");
            globalConfig.javaArgs = props.getProperty("java.args", "");
            globalConfig.minMemory = Integer.parseInt(props.getProperty("java.minMemory", "512"));
            globalConfig.maxMemory = Integer.parseInt(props.getProperty("java.maxMemory", "2048"));
            globalConfig.gameDir = props.getProperty("game.directory", "minecraft");
            globalConfig.javaVersion = Integer.parseInt(props.getProperty("java.version", "17"));
            globalConfig.enableProxy = Boolean.parseBoolean(props.getProperty("proxy.enable", "false"));
            globalConfig.proxyHost = props.getProperty("proxy.host", "");
            globalConfig.proxyPort = Integer.parseInt(props.getProperty("proxy.port", "8080"));
            
            logger.info("全局配置已加载");
        } catch (Exception e) {
            logger.error("加载全局配置失败", e);
        }
    }

    /**
     * 保存全局配置
     */
    public void saveGlobalConfig() {
        try {
            Files.createDirectories(configDir);
            Path configPath = configDir.resolve(CONFIG_FILE);
            
            Properties props = new Properties();
            props.setProperty("java.path", globalConfig.javaPath);
            props.setProperty("java.args", globalConfig.javaArgs);
            props.setProperty("java.minMemory", String.valueOf(globalConfig.minMemory));
            props.setProperty("java.maxMemory", String.valueOf(globalConfig.maxMemory));
            props.setProperty("game.directory", globalConfig.gameDir);
            props.setProperty("java.version", String.valueOf(globalConfig.javaVersion));
            props.setProperty("proxy.enable", String.valueOf(globalConfig.enableProxy));
            props.setProperty("proxy.host", globalConfig.proxyHost);
            props.setProperty("proxy.port", String.valueOf(globalConfig.proxyPort));
            
            try (OutputStream os = Files.newOutputStream(configPath)) {
                props.store(os, "HMCL Configuration");
            }
            
            logger.info("全局配置已保存");
        } catch (IOException e) {
            logger.error("保存全局配置失败", e);
        }
    }

    /**
     * 加载设置
     */
    public void loadSettings() {
        Path settingsPath = configDir.resolve(SETTINGS_FILE);
        if (!Files.exists(settingsPath)) {
            return;
        }
        
        try {
            String content = FileUtils.readFile(settingsPath.toFile());
            // 简单解析 JSON
            parseSimpleJson(content);
        } catch (Exception e) {
            logger.error("加载设置失败", e);
        }
    }

    private void parseSimpleJson(String content) {
        // 简化实现：直接存储原始内容
        settings.put("_raw", content);
    }

    /**
     * 获取设置值
     */
    @SuppressWarnings("unchecked")
    public <T> T getSetting(String key, T defaultValue) {
        Object value = settings.get(key);
        return value != null ? (T) value : defaultValue;
    }

    /**
     * 设置值
     */
    public void setSetting(String key, Object value) {
        settings.put(key, value);
    }

    /**
     * 保存设置
     */
    public void saveSettings() {
        try {
            Files.createDirectories(configDir);
            Path settingsPath = configDir.resolve(SETTINGS_FILE);
            
            StringBuilder json = new StringBuilder();
            json.append("{\n");
            int i = 0;
            for (Map.Entry<String, Object> entry : settings.entrySet()) {
                if (entry.getKey().startsWith("_")) continue;
                if (i > 0) json.append(",\n");
                json.append("  \"").append(entry.getKey()).append("\": ");
                if (entry.getValue() instanceof String) {
                    json.append("\"").append(entry.getValue()).append("\"");
                } else {
                    json.append(entry.getValue());
                }
                i++;
            }
            json.append("\n}");
            
            FileUtils.writeFile(settingsPath.toFile(), json.toString());
            logger.info("设置已保存");
        } catch (IOException e) {
            logger.error("保存设置失败", e);
        }
    }

    /**
     * 获取全局配置
     */
    public GlobalConfig getGlobalConfig() {
        return globalConfig;
    }

    /**
     * 更新全局配置
     */
    public void updateGlobalConfig(GlobalConfig config) {
        this.globalConfig.copyFrom(config);
        saveGlobalConfig();
    }

    /**
     * 全局配置类
     */
    public static class GlobalConfig {
        public String javaPath = "java";
        public String javaArgs = "";
        public int minMemory = 512;
        public int maxMemory = 2048;
        public String gameDir = "minecraft";
        public int javaVersion = 17;
        public boolean enableProxy = false;
        public String proxyHost = "";
        public int proxyPort = 8080;
        
        public void copyFrom(GlobalConfig other) {
            this.javaPath = other.javaPath;
            this.javaArgs = other.javaArgs;
            this.minMemory = other.minMemory;
            this.maxMemory = other.maxMemory;
            this.gameDir = other.gameDir;
            this.javaVersion = other.javaVersion;
            this.enableProxy = other.enableProxy;
            this.proxyHost = other.proxyHost;
            this.proxyPort = other.proxyPort;
        }

        @Override
        public String toString() {
            return "GlobalConfig{" +
                    "javaPath='" + javaPath + '\'' +
                    ", minMemory=" + minMemory +
                    ", maxMemory=" + maxMemory +
                    ", gameDir='" + gameDir + '\'' +
                    ", javaVersion=" + javaVersion +
                    '}';
        }
    }
}
