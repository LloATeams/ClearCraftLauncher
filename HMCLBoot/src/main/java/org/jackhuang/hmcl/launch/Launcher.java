package org.jackhuang.hmcl.launch;

import org.jackhuang.ccl.log.ILogger;
import org.jackhuang.ccl.log.LoggerFactory;
import org.jackhuang.hmcl.auth.Account;
import org.jackhuang.hmcl.auth.AuthResult;
import org.jackhuang.hmcl.auth.OfflineAuthenticator;
import org.jackhuang.hmcl.game.GameConfiguration;

/**
 * 游戏启动器核心
 */
public class Launcher {
    private static final ILogger logger = LoggerFactory.getLogger(Launcher.class);
    
    private final GameConfiguration config;
    private final OfflineAuthenticator authenticator;

    public Launcher(GameConfiguration config) {
        this.config = config;
        this.authenticator = new OfflineAuthenticator();
    }

    /**
     * 启动游戏
     */
    public LaunchResult launch() {
        logger.info("开始启动游戏: %s", config.getGameVersion());
        
        // 验证配置
        if (!config.validate()) {
            return LaunchResult.failure("游戏配置验证失败");
        }
        
        // 离线认证
        AuthResult authResult = authenticator.authenticate("Player");
        if (!authResult.isSuccess()) {
            return LaunchResult.failure("认证失败: " + authResult.getError());
        }
        
        Account account = authResult.getAccount().orElseThrow();
        
        // 构建启动命令
        LaunchCommand command = buildLaunchCommand(account);
        
        logger.info("启动命令: %s", command);
        
        // 执行启动
        return executeLaunch(command);
    }

    private LaunchCommand buildLaunchCommand(Account account) {
        LaunchCommand cmd = new LaunchCommand();
        
        // Java 路径
        cmd.addJavaPath(config.getJavaPath());
        
        // JVM 参数
        cmd.addJvmArg("-Xms" + config.getMinMemory() + "m");
        cmd.addJvmArg("-Xmx" + config.getMaxMemory() + "m");
        cmd.addJvmArg("-XX:+UseG1GC");
        cmd.addJvmArg("-XX:+ExitOnFullGC");
        
        // 用户参数
        if (!config.getJavaArgs().isEmpty()) {
            cmd.addJvmArg(config.getJavaArgs());
        }
        
        // 游戏参数
        cmd.addGameArg("--username " + account.getUsername());
        cmd.addGameArg("--uuid " + account.getUuid());
        cmd.addGameArg("--accessToken " + account.getAccessToken());
        cmd.addGameArg("--version " + config.getGameVersion());
        cmd.addGameArg("--gameDir " + config.getGameDir().getAbsolutePath());
        
        if (!config.getGameArgs().isEmpty()) {
            cmd.addGameArg(config.getGameArgs());
        }
        
        return cmd;
    }

    private LaunchResult executeLaunch(LaunchCommand command) {
        try {
            ProcessBuilder pb = new ProcessBuilder(command.toList());
            pb.directory(config.getGameDir());
            pb.inheritIO();
            
            Process process = pb.start();
            int exitCode = process.waitFor();
            
            if (exitCode == 0) {
                logger.info("游戏正常退出");
                return LaunchResult.success();
            } else {
                logger.warn("游戏异常退出，退出码: %d", exitCode);
                return LaunchResult.failure("游戏退出，退出码: " + exitCode);
            }
        } catch (Exception e) {
            logger.error("启动游戏失败", e);
            return LaunchResult.failure(e.getMessage());
        }
    }

    /**
     * 启动命令封装
     */
    public static class LaunchCommand {
        private final StringBuilder javaArgs = new StringBuilder();
        private final StringBuilder gameArgs = new StringBuilder();

        public void addJavaPath(String path) {
            javaArgs.insert(0, path + " ");
        }

        public void addJvmArg(String arg) {
            javaArgs.append(arg).append(" ");
        }

        public void addGameArg(String arg) {
            gameArgs.append(arg).append(" ");
        }

        public String toCommand() {
            return javaArgs.toString() + gameArgs.toString();
        }

        public String[] toList() {
            String full = javaArgs + gameArgs;
            return full.trim().split("\\s+");
        }

        @Override
        public String toString() {
            return toCommand();
        }
    }

    /**
     * 启动结果
     */
    public static class LaunchResult {
        private final boolean success;
        private final String error;

        private LaunchResult(boolean success, String error) {
            this.success = success;
            this.error = error;
        }

        public static LaunchResult success() {
            return new LaunchResult(true, null);
        }

        public static LaunchResult failure(String error) {
            return new LaunchResult(false, error);
        }

        public boolean isSuccess() {
            return success;
        }

        public String getError() {
            return error;
        }
    }
}
