package org.jackhuang.hmcl.auth;

import org.jackhuang.ccl.util.Optional;

/**
 * 认证结果
 */
public class AuthResult {
    private final boolean success;
    private final Account account;
    private final String error;

    private AuthResult(boolean success, Account account, String error) {
        this.success = success;
        this.account = account;
        this.error = error;
    }

    public static AuthResult success(Account account) {
        return new AuthResult(true, account, null);
    }

    public static AuthResult failure(String error) {
        return new AuthResult(false, null, error);
    }

    public boolean isSuccess() {
        return success;
    }

    public Optional<Account> getAccount() {
        return Optional.ofNullable(account);
    }

    public String getError() {
        return error;
    }
}
