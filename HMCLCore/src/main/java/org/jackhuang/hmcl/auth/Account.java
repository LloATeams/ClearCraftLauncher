package org.jackhuang.hmcl.auth;

import org.jackhuang.ccl.log.ILogger;
import org.jackhuang.ccl.log.LoggerFactory;

/**
 * 用户账户信息
 */
public class Account {
    private static final ILogger logger = LoggerFactory.getLogger(Account.class);
    
    private final String uuid;
    private final String username;
    private final String accessToken;
    private final String clientToken;
    private final AccountType type;

    public Account(String uuid, String username, String accessToken, String clientToken, AccountType type) {
        this.uuid = uuid;
        this.username = username;
        this.accessToken = accessToken;
        this.clientToken = clientToken;
        this.type = type;
    }

    public String getUuid() {
        return uuid;
    }

    public String getUsername() {
        return username;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public String getClientToken() {
        return clientToken;
    }

    public AccountType getType() {
        return type;
    }

    public boolean isOnline() {
        return type == AccountType.OFFLINE;
    }

    @Override
    public String toString() {
        return "Account{" +
                "uuid='" + uuid + '\'' +
                ", username='" + username + '\'' +
                ", type=" + type +
                '}';
    }

    public enum AccountType {
        OFFLINE("离线登录"),
        MICROSOFT("微软账户"),
        YGGDRASIL("外置登录");

        private final String displayName;

        AccountType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }
}
