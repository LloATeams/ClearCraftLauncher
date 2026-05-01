package org.jackhuang.hmcl.download.mirror;

import org.jackhuang.ccl.log.ILogger;
import org.jackhuang.ccl.log.LoggerFactory;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 下载镜像管理器
 */
public class MirrorManager {
    private static final ILogger logger = LoggerFactory.getLogger(MirrorManager.class);
    
    private final List<Mirror> mirrors;
    private final Map<String, List<Mirror>> categorizedMirrors;
    private int currentIndex;

    public MirrorManager() {
        this.mirrors = new CopyOnWriteArrayList<>();
        this.categorizedMirrors = new HashMap<>();
        this.currentIndex = 0;
        
        initializeDefaultMirrors();
    }

    private void initializeDefaultMirrors() {
        // Mojang 官方
        addMirror(new Mirror(
            "Mojang Official",
            MirrorType.MINECRAFT,
            "https://launchermeta.mojang.com/",
            1.0,
            true
        ));
        
        // BMCLAPI
        addMirror(new Mirror(
            "BMCLAPI",
            MirrorType.MINECRAFT,
            "https://bmclapi2.bangbang93.com/",
            0.9,
            true
        ));
        
        // MCBBS
        addMirror(new Mirror(
            "MCBBS",
            MirrorType.MINECRAFT,
            "https://download.mcbbs.xyz/",
            0.8,
            false
        ));
        
        // LWJGL 官方
        addMirror(new Mirror(
            "LWJGL Official",
            MirrorType.LIBRARY,
            "https://repo.lwjgl.org/",
            1.0,
            true
        ));
        
        // Maven Central
        addMirror(new Mirror(
            "Maven Central",
            MirrorType.MAVEN,
            "https://repo1.maven.org/maven2/",
            0.9,
            true
        ));
        
        // JitPack
        addMirror(new Mirror(
            "JitPack",
            MirrorType.MAVEN,
            "https://jitpack.io/",
            0.7,
            true
        ));
        
        logger.info("已初始化 %d 个下载镜像", mirrors.size());
    }

    /**
     * 添加镜像
     */
    public void addMirror(Mirror mirror) {
        mirrors.add(mirror);
        categorizedMirrors
            .computeIfAbsent(mirror.type, k -> new CopyOnWriteArrayList<>())
            .add(mirror);
    }

    /**
     * 移除镜像
     */
    public void removeMirror(String name) {
        mirrors.removeIf(m -> m.name.equals(name));
        categorizedMirrors.values().forEach(list -> list.removeIf(m -> m.name.equals(name)));
    }

    /**
     * 获取指定类型的下一个可用镜像
     */
    public Optional<Mirror> getNextMirror(MirrorType type) {
        List<Mirror> typeMirrors = categorizedMirrors.get(type);
        if (typeMirrors == null || typeMirrors.isEmpty()) {
            return Optional.empty();
        }
        
        // 过滤启用的镜像
        List<Mirror> enabled = typeMirrors.stream()
            .filter(Mirror::isEnabled)
            .sorted(Comparator.comparingDouble(Mirror::getPriority).reversed())
            .toList();
        
        if (enabled.isEmpty()) {
            return Optional.empty();
        }
        
        // 轮询选择
        currentIndex = (currentIndex + 1) % enabled.size();
        return Optional.of(enabled.get(currentIndex));
    }

    /**
     * 获取所有镜像
     */
    public List<Mirror> getAllMirrors() {
        return new ArrayList<>(mirrors);
    }

    /**
     * 获取指定类型的镜像
     */
    public List<Mirror> getMirrors(MirrorType type) {
        List<Mirror> typeMirrors = categorizedMirrors.get(type);
        return typeMirrors != null ? new ArrayList<>(typeMirrors) : Collections.emptyList();
    }

    /**
     * 启用/禁用镜像
     */
    public void setMirrorEnabled(String name, boolean enabled) {
        mirrors.stream()
            .filter(m -> m.name.equals(name))
            .findFirst()
            .ifPresent(m -> m.setEnabled(enabled));
    }

    /**
     * 更新镜像延迟
     */
    public void updateMirrorLatency(String name, long latencyMs) {
        mirrors.stream()
            .filter(m -> m.name.equals(name))
            .findFirst()
            .ifPresent(m -> m.updateLatency(latencyMs));
    }

    /**
     * 镜像类
     */
    public static class Mirror {
        private final String name;
        private final MirrorType type;
        private final String baseUrl;
        private double priority;
        private boolean enabled;
        private long latencyMs;
        private long lastUsed;

        public Mirror(String name, MirrorType type, String baseUrl, double priority, boolean enabled) {
            this.name = name;
            this.type = type;
            this.baseUrl = baseUrl;
            this.priority = priority;
            this.enabled = enabled;
            this.latencyMs = 0;
            this.lastUsed = 0;
        }

        public String getName() {
            return name;
        }

        public MirrorType getType() {
            return type;
        }

        public String getBaseUrl() {
            return baseUrl;
        }

        public double getPriority() {
            return priority;
        }

        public void setPriority(double priority) {
            this.priority = priority;
        }

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public long getLatencyMs() {
            return latencyMs;
        }

        public void updateLatency(long latencyMs) {
            this.latencyMs = latencyMs;
            // 根据延迟调整优先级
            if (latencyMs > 0) {
                this.priority = Math.max(0.1, 1.0 - (latencyMs / 1000.0));
            }
        }

        public void markUsed() {
            this.lastUsed = System.currentTimeMillis();
        }

        @Override
        public String toString() {
            return String.format("%s [%s] - %s (延迟: %dms)",
                name, type, baseUrl, latencyMs);
        }
    }

    /**
     * 镜像类型
     */
    public enum MirrorType {
        MINECRAFT("Minecraft 资源"),
        LIBRARY("LWJGL 库"),
        MAVEN("Maven 仓库"),
        MOD("Mod 资源");

        private final String displayName;

        MirrorType(String displayName) {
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
    }
}
