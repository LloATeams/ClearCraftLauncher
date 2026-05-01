package org.jackhuang.hmcl.config;

import com.google.gson.*;
import org.jackhuang.ccl.io.FileUtils;
import org.jackhuang.ccl.log.ILogger;
import org.jackhuang.ccl.log.LoggerFactory;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 账户存储管理器
 */
public class AccountStore {
    private static final ILogger logger = LoggerFactory.getLogger(AccountStore.class);
    
    private static final String ACCOUNTS_FILE = "config/accounts.json";
    
    private final Path accountsFile;
    private final List<AccountEntry> accounts;
    private String selectedAccountId;

    public AccountStore(Path configDir) {
        this.accountsFile = configDir.resolve(ACCOUNTS_FILE);
        this.accounts = new ArrayList<>();
        this.selectedAccountId = null;
        
        load();
    }

    /**
     * 加载账户
     */
    public void load() {
        if (!Files.exists(accountsFile)) {
            logger.info("账户文件不存在");
            return;
        }
        
        try {
            String content = FileUtils.readFile(accountsFile.toFile());
            JsonObject root = JsonParser.parseString(content).getAsJsonObject();
            
            // 加载账户列表
            JsonArray accountsArray = root.getAsJsonArray("accounts");
            if (accountsArray != null) {
                for (JsonElement element : accountsArray) {
                    JsonObject obj = element.getAsJsonObject();
                    AccountEntry entry = new AccountEntry();
                    entry.id = getString(obj, "id", UUID.randomUUID().toString());
                    entry.type = AccountType.valueOf(getString(obj, "type", "OFFLINE"));
                    entry.username = getString(obj, "username", "");
                    entry.uuid = getString(obj, "uuid", "");
                    entry.accessToken = getString(obj, "accessToken", "");
                    entry.lastUsed = obj.has("lastUsed") ? obj.get("lastUsed").getAsLong() : 0;
                    
                    accounts.add(entry);
                }
            }
            
            // 加载选中的账户
            selectedAccountId = root.has("selected") ? root.get("selected").getAsString() : null;
            
            logger.info("已加载 %d 个账户", accounts.size());
        } catch (Exception e) {
            logger.error("加载账户失败", e);
        }
    }

    /**
     * 保存账户
     */
    public void save() {
        try {
            Files.createDirectories(accountsFile.getParent());
            
            JsonObject root = new JsonObject();
            
            // 保存账户列表
            JsonArray accountsArray = new JsonArray();
            for (AccountEntry entry : accounts) {
                JsonObject obj = new JsonObject();
                obj.addProperty("id", entry.id);
                obj.addProperty("type", entry.type.name());
                obj.addProperty("username", entry.username);
                obj.addProperty("uuid", entry.uuid);
                obj.addProperty("accessToken", entry.accessToken);
                obj.addProperty("lastUsed", entry.lastUsed);
                accountsArray.add(obj);
            }
            root.add("accounts", accountsArray);
            
            // 保存选中的账户
            if (selectedAccountId != null) {
                root.addProperty("selected", selectedAccountId);
            }
            
            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            FileUtils.writeFile(accountsFile.toFile(), gson.toJson(root));
            
            logger.info("账户已保存");
        } catch (IOException e) {
            logger.error("保存账户失败", e);
        }
    }

    /**
     * 添加账户
     */
    public void addAccount(AccountEntry entry) {
        if (entry.id == null) {
            entry.id = UUID.randomUUID().toString();
        }
        accounts.add(entry);
        save();
    }

    /**
     * 移除账户
     */
    public void removeAccount(String accountId) {
        accounts.removeIf(a -> a.id.equals(accountId));
        if (selectedAccountId != null && selectedAccountId.equals(accountId)) {
            selectedAccountId = accounts.isEmpty() ? null : accounts.get(0).id;
        }
        save();
    }

    /**
     * 获取账户
     */
    public Optional<AccountEntry> getAccount(String accountId) {
        return accounts.stream()
            .filter(a -> a.id.equals(accountId))
            .findFirst();
    }

    /**
     * 获取所有账户
     */
    public List<AccountEntry> getAllAccounts() {
        return new ArrayList<>(accounts);
    }

    /**
     * 获取选中的账户
     */
    public Optional<AccountEntry> getSelectedAccount() {
        if (selectedAccountId == null) {
            return Optional.empty();
        }
        return getAccount(selectedAccountId);
    }

    /**
     * 选择账户
     */
    public void selectAccount(String accountId) {
        if (accounts.stream().anyMatch(a -> a.id.equals(accountId))) {
            selectedAccountId = accountId;
            save();
        }
    }

    /**
     * 更新账户最后使用时间
     */
    public void markAccountUsed(String accountId) {
        accounts.stream()
            .filter(a -> a.id.equals(accountId))
            .findFirst()
            .ifPresent(a -> a.lastUsed = System.currentTimeMillis());
        save();
    }

    private String getString(JsonObject obj, String key, String defaultValue) {
        return obj.has(key) ? obj.get(key).getAsString() : defaultValue;
    }

    /**
     * 账户条目
     */
    public static class AccountEntry {
        public String id;
        public AccountType type;
        public String username;
        public String uuid;
        public String accessToken;
        public long lastUsed;
        
        public String getDisplayName() {
            return username + " (" + type.getDisplayName() + ")";
        }
    }

    /**
     * 账户类型
     */
    public enum AccountType {
        OFFLINE("离线"),
        MICROSOFT("微软"),
        YGGDRASIL("外置");

        private final String displayName;

        AccountType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    private static class Optional<T> {
        private final T value;
        
        Optional(T value) {
            this.value = value;
        }
        
        static <T> Optional<T> empty() {
            return new Optional<>(null);
        }
        
        static <T> Optional<T> of(T value) {
            return new Optional<>(value);
        }
        
        boolean isPresent() {
            return value != null;
        }
        
        T get() {
            return value;
        }
        
        T orElse(T other) {
            return value != null ? value : other;
        }
    }
}
