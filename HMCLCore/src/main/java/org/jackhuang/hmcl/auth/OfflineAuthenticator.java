package org.jackhuang.hmcl.auth;

import org.jackhuang.ccl.log.ILogger;
import org.jackhuang.ccl.log.LoggerFactory;
import org.jackhuang.ccl.util.StringUtils;

import java.util.UUID;

/**
 * 离线账户认证
 */
public class OfflineAuthenticator implements Authenticator {
    private static final ILogger logger = LoggerFactory.getLogger(OfflineAuthenticator.class);

    @Override
    public AuthResult authenticate(String username) {
        if (StringUtils.isBlank(username)) {
            return AuthResult.failure("用户名不能为空");
        }

        // 离线模式使用固定 UUID 计算方式
        String uuid = generateOfflineUUID(username);
        String accessToken = UUID.randomUUID().toString().replace("-", "");

        logger.info("离线账户认证成功: %s", username);
        return AuthResult.success(new Account(
                uuid,
                username,
                accessToken,
                accessToken,
                Account.AccountType.OFFLINE
        ));
    }

    private String generateOfflineUUID(String username) {
        return UUID.nameUUIDFromBytes(("OfflinePlayer:" + username).getBytes()).toString();
    }
}
