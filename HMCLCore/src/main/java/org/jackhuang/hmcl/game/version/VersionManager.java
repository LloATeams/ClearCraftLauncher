package org.jackhuang.hmcl.game.version;

import org.jackhuang.ccl.log.ILogger;
import org.jackhuang.ccl.log.LoggerFactory;

import java.io.File;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 游戏版本管理器
 */
public class VersionManager {
    private static final ILogger logger = LoggerFactory.getLogger(VersionManager.class);
    
    private final Path versionsDir;
    private final Map<String, VersionMetadata> versions;
    private final VersionMetadata latestRelease;
    private final VersionMetadata latestSnapshot;

    public VersionManager(Path versionsDir) {
        this.versionsDir = versionsDir;
        this.versions = new ConcurrentHashMap<>();
        
        // 默认版本信息
        this.latestRelease = new VersionMetadata("1.21.4", "release");
        this.latestSnapshot = new VersionMetadata("24w21a", "snapshot");
        
        loadVersions();
    }

    private void loadVersions() {
        File dir = versionsDir.toFile();
        if (!dir.exists() || !dir.isDirectory()) {
            logger.info("版本目录不存在，将创建");
            return;
        }
        
        File[] versionDirs = dir.listFiles(File::isDirectory);
        if (versionDirs == null) {
            return;
        }
        
        for (File versionDir : versionDirs) {
            String versionId = versionDir.getName();
            VersionMetadata metadata = loadVersionMetadata(versionDir, versionId);
            if (metadata != null) {
                versions.put(versionId, metadata);
            }
        }
        
        logger.info("已加载 %d 个游戏版本", versions.size());
    }

    private VersionMetadata loadVersionMetadata(File versionDir, String versionId) {
        File jsonFile = new File(versionDir, versionId + ".json");
        if (!jsonFile.exists()) {
            return null;
        }
        
        VersionMetadata metadata = new VersionMetadata(versionId, "release");
        metadata.directory = versionDir.getAbsolutePath();
        metadata.jarPath = new File(versionDir, versionId + ".jar").exists() 
            ? new File(versionDir, versionId + ".jar").getAbsolutePath() 
            : null;
        
        return metadata;
    }

    /**
     * 获取所有已安装的版本
     */
    public List<VersionMetadata> getInstalledVersions() {
        return new ArrayList<>(versions.values());
    }

    /**
     * 获取指定版本信息
     */
    public Optional<VersionMetadata> getVersion(String versionId) {
        return Optional.ofNullable(versions.get(versionId));
    }

    /**
     * 检查版本是否已安装
     */
    public boolean isInstalled(String versionId) {
        return versions.containsKey(versionId);
    }

    /**
     * 获取最新正式版
     */
    public VersionMetadata getLatestRelease() {
        return latestRelease;
    }

    /**
     * 获取最新快照版
     */
    public VersionMetadata getLatestSnapshot() {
        return latestSnapshot;
    }

    /**
     * 删除版本
     */
    public boolean deleteVersion(String versionId) {
        VersionMetadata metadata = versions.remove(versionId);
        if (metadata == null) {
            return false;
        }
        
        File versionDir = new File(metadata.directory);
        if (versionDir.exists()) {
            return deleteDirectory(versionDir);
        }
        
        return true;
    }

    private boolean deleteDirectory(File dir) {
        File[] files = dir.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isDirectory()) {
                    deleteDirectory(file);
                } else {
                    file.delete();
                }
            }
        }
        return dir.delete();
    }

    /**
     * 获取版本家族列表
     */
    public List<String> getVersionFamilies() {
        Set<String> families = new TreeSet<>();
        for (VersionMetadata metadata : versions.values()) {
            VersionParser.ParsedVersion parsed = VersionParser.parse(metadata.id);
            if (parsed != null && parsed.family != null) {
                families.add(parsed.family.name);
            }
        }
        return new ArrayList<>(families);
    }

    /**
     * 版本元数据
     */
    public static class VersionMetadata {
        public final String id;
        public final String type;
        public String directory;
        public String jarPath;
        public long size;
        public String lastModified;
        
        // 解析后的版本信息
        public transient VersionParser.ParsedVersion parsed;

        public VersionMetadata(String id, String type) {
            this.id = id;
            this.type = type;
            this.parsed = VersionParser.parse(id);
        }

        public boolean isRelease() {
            return "release".equals(type);
        }

        public boolean isSnapshot() {
            return "snapshot".equals(type);
        }

        public String getDisplayName() {
            return parsed != null ? parsed.toShortString() : id;
        }

        @Override
        public String toString() {
            return id + " (" + type + ")";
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
        
        static <T> Optional<T> ofNullable(T value) {
            return value != null ? of(value) : empty();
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
