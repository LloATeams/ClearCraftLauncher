package org.jackhuang.hmcl.launch;

/**
 * 启动器状态
 */
public enum LauncherState {
    /**
     * 空闲状态
     */
    IDLE("空闲"),
    
    /**
     * 正在检查游戏文件
     */
    CHECKING("检查游戏文件"),
    
    /**
     * 正在下载游戏
     */
    DOWNLOADING("下载游戏中"),
    
    /**
     * 正在启动游戏
     */
    LAUNCHING("启动游戏中"),
    
    /**
     * 游戏运行中
     */
    RUNNING("游戏运行中"),
    
    /**
     * 游戏已关闭
     */
    CLOSED("游戏已关闭"),
    
    /**
     * 发生错误
     */
    ERROR("发生错误");

    private final String displayName;

    LauncherState(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isIdle() {
        return this == IDLE;
    }

    public boolean isRunning() {
        return this == RUNNING;
    }

    public boolean canLaunch() {
        return this == IDLE || this == CLOSED;
    }
}
