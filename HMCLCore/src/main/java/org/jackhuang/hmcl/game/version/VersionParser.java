package org.jackhuang.hmcl.game.version;

import org.jackhuang.ccl.log.ILogger;
import org.jackhuang.ccl.log.LoggerFactory;

import java.util.*;

/**
 * 游戏版本解析器
 */
public class VersionParser {
    private static final ILogger logger = LoggerFactory.getLogger(VersionParser.class);

    private static final Map<String, VersionFamily> FAMILY_MAP = new HashMap<>();
    
    static {
        // Java 版本映射
        FAMILY_MAP.put("1.21", new VersionFamily("1.21", 21));
        FAMILY_MAP.put("1.20", new VersionFamily("1.20", 20));
        FAMILY_MAP.put("1.19", new VersionFamily("1.19", 19));
        FAMILY_MAP.put("1.18", new VersionFamily("1.18", 18));
        FAMILY_MAP.put("1.17", new VersionFamily("1.17", 17));
        FAMILY_MAP.put("1.16", new VersionFamily("1.16", 16));
        FAMILY_MAP.put("1.15", new VersionFamily("1.15", 15));
        FAMILY_MAP.put("1.14", new VersionFamily("1.14", 14));
        FAMILY_MAP.put("1.13", new VersionFamily("1.13", 13));
        FAMILY_MAP.put("1.12", new VersionFamily("1.12", 12));
        FAMILY_MAP.put("1.11", new VersionFamily("1.11", 11));
        FAMILY_MAP.put("1.10", new VersionFamily("1.10", 10));
        FAMILY_MAP.put("1.9", new VersionFamily("1.9", 9));
        FAMILY_MAP.put("1.8", new VersionFamily("1.8", 8));
        FAMILY_MAP.put("1.7", new VersionFamily("1.7", 7));
        FAMILY_MAP.put("1.6", new VersionFamily("1.6", 6));
        FAMILY_MAP.put("1.5", new VersionFamily("1.5", 5));
        FAMILY_MAP.put("1.4", new VersionFamily("1.4", 4));
    }

    /**
     * 解析版本字符串
     */
    public static ParsedVersion parse(String versionId) {
        if (versionId == null || versionId.isEmpty()) {
            return null;
        }

        ParsedVersion result = new ParsedVersion();
        result.original = versionId;
        
        // 提取主版本号 (1.21)
        String[] parts = versionId.split("\\.");
        if (parts.length < 2) {
            return null;
        }
        
        result.major = Integer.parseInt(parts[0]);
        result.minor = Integer.parseInt(parts[1]);
        
        // 提取第三个版本号（如果有）
        if (parts.length > 2) {
            try {
                // 处理如 1.21.4 或 1.20.2
                String third = parts[2].replaceAll("[^0-9].*", "");
                if (!third.isEmpty()) {
                    result.patch = Integer.parseInt(third);
                }
            } catch (NumberFormatException e) {
                result.patch = 0;
            }
        }
        
        // 检测是否为快照版本
        result.isSnapshot = versionId.contains(" Snapshot") || 
                           versionId.contains("-w") || 
                           versionId.matches(".*\\d{2}w\\d{2}[a-z].*");
        
        // 检测是否为 Pre-Release
        result.isPreRelease = versionId.contains(" Pre-Release") ||
                             versionId.matches(".*-pre\\d*");
        
        // 检测是否为 RC
        result.isReleaseCandidate = versionId.contains(" Release Candidate") ||
                                   versionId.matches(".*-rc\\d*");
        
        // 获取版本家族
        String familyKey = result.major + "." + result.minor;
        result.family = FAMILY_MAP.getOrDefault(familyKey, new VersionFamily(familyKey, result.minor));
        
        return result;
    }

    /**
     * 比较两个版本
     */
    public static int compare(String v1, String v2) {
        ParsedVersion p1 = parse(v1);
        ParsedVersion p2 = parse(v2);
        
        if (p1 == null || p2 == null) {
            return v1.compareTo(v2);
        }
        
        // 比较主版本
        if (p1.major != p2.major) {
            return Integer.compare(p1.major, p2.major);
        }
        
        // 比较次版本
        if (p1.minor != p2.minor) {
            return Integer.compare(p1.minor, p2.minor);
        }
        
        // 比较补丁版本
        return Integer.compare(p1.patch, p2.patch);
    }

    /**
     * 检查版本是否兼容
     */
    public static boolean isCompatible(String v1, String v2) {
        ParsedVersion p1 = parse(v1);
        ParsedVersion p2 = parse(v2);
        
        if (p1 == null || p2 == null) {
            return false;
        }
        
        return p1.major == p2.major && p1.minor == p2.minor;
    }

    /**
     * 获取所需的 Java 版本
     */
    public static int getRequiredJavaVersion(String versionId) {
        ParsedVersion version = parse(versionId);
        if (version == null) {
            return 8; // 默认 Java 8
        }
        
        // 1.17+ 需要 Java 16+
        if (version.major > 1 || (version.major == 1 && version.minor >= 17)) {
            return 16;
        }
        
        // 1.12-1.16 需要 Java 8+
        if (version.major == 1 && version.minor >= 12) {
            return 8;
        }
        
        // 更老的版本可能需要 Java 8
        return 8;
    }

    /**
     * 版本家族信息
     */
    public static class VersionFamily {
        public final String name;
        public final int order;

        VersionFamily(String name, int order) {
            this.name = name;
            this.order = order;
        }
    }

    /**
     * 解析后的版本信息
     */
    public static class ParsedVersion {
        public String original;
        public int major;
        public int minor;
        public int patch;
        public boolean isSnapshot;
        public boolean isPreRelease;
        public boolean isReleaseCandidate;
        public VersionFamily family;

        public String toShortString() {
            if (patch > 0) {
                return major + "." + minor + "." + patch;
            }
            return major + "." + minor;
        }

        @Override
        public String toString() {
            return original;
        }
    }
}
