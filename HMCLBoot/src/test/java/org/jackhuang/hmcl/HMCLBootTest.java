package org.jackhuang.hmcl;

import org.jackhuang.hmcl.game.GameConfiguration;
import org.jackhuang.hmcl.launch.Launcher;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HMCLBootTest {

    @Test
    void testLauncherCreation() {
        GameConfiguration config = new GameConfiguration();
        config.setGameVersion("1.20.1");
        config.setMaxMemory(1024);
        
        Launcher launcher = new Launcher(config);
        assertNotNull(launcher);
    }

    @Test
    void testLaunchCommand() {
        Launcher.LaunchCommand cmd = new Launcher.LaunchCommand();
        cmd.addJavaPath("/usr/bin/java");
        cmd.addJvmArg("-Xmx1024m");
        cmd.addGameArg("--version 1.20.1");
        
        String command = cmd.toCommand();
        assertTrue(command.contains("/usr/bin/java"));
        assertTrue(command.contains("-Xmx1024m"));
        assertTrue(command.contains("--version 1.20.1"));
    }

    @Test
    void testLaunchResult() {
        Launcher.LaunchResult success = Launcher.LaunchResult.success();
        assertTrue(success.isSuccess());
        assertNull(success.getError());
        
        Launcher.LaunchResult failure = Launcher.LaunchResult.failure("Test error");
        assertFalse(failure.isSuccess());
        assertEquals("Test error", failure.getError());
    }
}
