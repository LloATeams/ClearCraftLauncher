package org.jackhuang.hmcl.game;

import org.jackhuang.ccl.log.ILogger;
import org.jackhuang.ccl.log.LoggerFactory;

import java.io.File;
import java.util.Objects;

/**
 * 游戏版本信息
 */
public class GameVersion {
    private static final ILogger logger = LoggerFactory.getLogger(GameVersion.class);

    private final String id;
    private final String name;
    private final String type;
    private final String url;
    private final String sha1;
    private final long size;

    public GameVersion(String id, String name, String type, String url, String sha1, long size) {
        this.id = Objects.requireNonNull(id, "id cannot be null");
        this.name = name != null ? name : id;
        this.type = type != null ? type : "release";
        this.url = url;
        this.sha1 = sha1;
        this.size = size;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getType() {
        return type;
    }

    public String getUrl() {
        return url;
    }

    public String getSha1() {
        return sha1;
    }

    public long getSize() {
        return size;
    }

    public boolean isRelease() {
        return "release".equals(type);
    }

    public boolean isSnapshot() {
        return "snapshot".equals(type);
    }

    public boolean isOld() {
        return isVersionBefore("1.6");
    }

    /**
     * 判断是否在指定版本之前
     */
    public boolean isVersionBefore(String version) {
        return compareVersion(this.id, version) < 0;
    }

    private int compareVersion(String v1, String v2) {
        String[] parts1 = v1.split("\\.");
        String[] parts2 = v2.split("\\.");
        int length = Math.max(parts1.length, parts2.length);
        for (int i = 0; i < length; i++) {
            int p1 = i < parts1.length ? parseVersionPart(parts1[i]) : 0;
            int p2 = i < parts2.length ? parseVersionPart(parts2[i]) : 0;
            if (p1 != p2) {
                return Integer.compare(p1, p2);
            }
        }
        return 0;
    }

    private int parseVersionPart(String part) {
        StringBuilder num = new StringBuilder();
        for (char c : part.toCharArray()) {
            if (Character.isDigit(c)) {
                num.append(c);
            } else {
                break;
            }
        }
        return num.length() > 0 ? Integer.parseInt(num.toString()) : 0;
    }

    @Override
    public String toString() {
        return "GameVersion{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", type='" + type + '\'' +
                '}';
    }
}
