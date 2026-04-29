package org.jackhuang.hmcl.auth;

/**
 * 认证器接口
 */
public interface Authenticator {
    AuthResult authenticate(String username);
}
