package org.jackhuang.hmcl;

import org.jackhuang.hmcl.auth.Account;
import org.jackhuang.hmcl.auth.AuthResult;
import org.jackhuang.hmcl.auth.OfflineAuthenticator;
import org.jackhuang.hmcl.game.GameConfiguration;
import org.junit.jupiter.api.Test;

import java.io.File;

import static org.junit.jupiter.api.Assertions.*;

class HMCLCoreTest {

    @Test
    void testOfflineAuthenticator() {
        OfflineAuthenticator authenticator = new OfflineAuthenticator();
        
        AuthResult result = authenticator.authenticate("TestPlayer");
        
        assertTrue(result.isSuccess());
        assertTrue(result.getAccount().isPresent());
        
        Account account = result.getAccount().get();
        assertEquals("TestPlayer", account.getUsername());
        assertEquals(Account.AccountType.OFFLINE, account.getType());
        assertNotNull(account.getUuid());
        assertNotNull(account.getAccessToken());
    }

    @Test
    void testOfflineAuthenticatorEmptyUsername() {
        OfflineAuthenticator authenticator = new OfflineAuthenticator();
        
        AuthResult result = authenticator.authenticate("");
        
        assertFalse(result.isSuccess());
        assertEquals("用户名不能为空", result.getError());
    }

    @Test
    void testGameConfigurationValidation() {
        GameConfiguration config = new GameConfiguration();
        
        // 默认配置应该有效
        assertTrue(config.validate());
        
        // 测试无效配置
        config.setMinMemory(64);
        assertFalse(config.validate());
        
        config.setMinMemory(512);
        config.setMaxMemory(256);
        assertFalse(config.validate());
    }

    @Test
    void testGameConfigurationDefaults() {
        GameConfiguration config = new GameConfiguration();
        
        assertEquals("1.20.1", config.getGameVersion());
        assertEquals("java", config.getJavaPath());
        assertEquals(512, config.getMinMemory());
        assertEquals(2048, config.getMaxMemory());
        assertNotNull(config.getGameDir());
    }
}
