package org.jackhuang.hmcl.launch;

import org.jackhuang.ccl.log.ILogger;
import org.jackhuang.ccl.log.LoggerFactory;
import org.jackhuang.hmcl.game.GameConfiguration;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * HMCL 启动器入口
 */
public class HMCLBootstrap {
    private static final ILogger logger = LoggerFactory.getLogger(HMCLBootstrap.class);
    
    private static final String VERSION = "3.0.0";
    private static final String CONFIG_FILE = "hmcl.properties";

    public static void main(String[] args) {
        logger.info("=================================================");
        logger.info("  HMCL - Hello Minecraft! Launcher");
        logger.info("  Version: %s", VERSION);
        logger.info("  Author: HMCL Team");
        logger.info("=================================================");
        
        try {
            // 加载配置
            GameConfiguration config = loadConfiguration();
            
            // 创建启动器
            Launcher launcher = new Launcher(config);
            
            // 启动游戏
            Launcher.LaunchResult result = launcher.launch();
            
            if (result.isSuccess()) {
                logger.info("游戏已关闭");
            } else {
                logger.error("启动失败: %s", result.getError());
                System.exit(1);
            }
        } catch (Exception e) {
            logger.error("启动器异常", e);
            System.exit(1);
        }
    }

    private static GameConfiguration loadConfiguration() {
        GameConfiguration config = new GameConfiguration();
        
        Path configPath = new File(CONFIG_FILE).toPath();
        
        if (Files.exists(configPath)) {
            try (InputStream is = Files.newInputStream(configPath)) {
                Properties props = new Properties();
                props.load(is);
                
                String version = props.getProperty("game.version");
                if (version != null) config.setGameVersion(version);
                
                String javaPath = props.getProperty("java.path");
                if (javaPath != null) config.setJavaPath(javaPath);
                
                String minMem = props.getProperty("java.minMemory");
                if (minMem != null) config.setMinMemory(Integer.parseInt(minMem));
                
                String maxMem = props.getProperty("java.maxMemory");
                if (maxMem != null) config.setMaxMemory(Integer.parseInt(maxMem));
                
                String gameDir = props.getProperty("game.directory");
                if (gameDir != null) config.setGameDir(new File(gameDir));
                
                logger.info("配置文件已加载: %s", config);
            } catch (Exception e) {
                logger.warn("加载配置文件失败，使用默认配置", e);
            }
        } else {
            logger.info("配置文件不存在，使用默认配置");
        }
        
        return config;
    }
}
