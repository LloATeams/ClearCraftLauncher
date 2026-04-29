package org.jackhuang.hmcl.game;

import org.jackhuang.ccl.log.ILogger;
import org.jackhuang.ccl.log.LoggerFactory;

import java.io.File;
import java.util.Objects;

/**
 * 游戏配置
 */
public class GameConfiguration {
    private static final ILogger logger = LoggerFactory.getLogger(GameConfiguration.class);

    private String gameVersion;
    private String javaPath;
    private int minMemory;
    private int maxMemory;
    private String javaArgs;
    private String gameArgs;
    private File gameDir;
    private String nativePath;

    public GameConfiguration() {
        this.gameVersion = "1.20.1";
        this.javaPath = "java";
        this.minMemory = 512;
        this.maxMemory = 2048;
        this.gameDir = new File(".");
        this.nativePath = "";
    }

    public String getGameVersion() {
        return gameVersion;
    }

    public void setGameVersion(String gameVersion) {
        this.gameVersion = gameVersion;
    }

    public String getJavaPath() {
        return javaPath;
    }

    public void setJavaPath(String javaPath) {
        this.javaPath = javaPath;
    }

    public int getMinMemory() {
        return minMemory;
    }

    public void setMinMemory(int minMemory) {
        this.minMemory = minMemory;
    }

    public int getMaxMemory() {
        return maxMemory;
    }

    public void setMaxMemory(int maxMemory) {
        this.maxMemory = maxMemory;
    }

    public String getJavaArgs() {
        return javaArgs != null ? javaArgs : "";
    }

    public void setJavaArgs(String javaArgs) {
        this.javaArgs = javaArgs;
    }

    public String getGameArgs() {
        return gameArgs != null ? gameArgs : "";
    }

    public void setGameArgs(String gameArgs) {
        this.gameArgs = gameArgs;
    }

    public File getGameDir() {
        return gameDir;
    }

    public void setGameDir(File gameDir) {
        this.gameDir = gameDir;
    }

    public String getNativePath() {
        return nativePath != null ? nativePath : "";
    }

    public void setNativePath(String nativePath) {
        this.nativePath = nativePath;
    }

    /**
     * 验证配置是否有效
     */
    public boolean validate() {
        if (Objects.isNull(gameVersion) || gameVersion.isEmpty()) {
            logger.warn("游戏版本不能为空");
            return false;
        }
        if (minMemory < 256) {
            logger.warn("最小内存不能小于256MB");
            return false;
        }
        if (maxMemory < minMemory) {
            logger.warn("最大内存不能小于最小内存");
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "GameConfiguration{" +
                "gameVersion='" + gameVersion + '\'' +
                ", javaPath='" + javaPath + '\'' +
                ", minMemory=" + minMemory +
                ", maxMemory=" + maxMemory +
                ", gameDir=" + gameDir +
                '}';
    }
}
