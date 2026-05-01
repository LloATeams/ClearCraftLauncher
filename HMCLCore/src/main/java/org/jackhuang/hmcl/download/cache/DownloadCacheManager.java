package org.jackhuang.hmcl.download.cache;

import org.jackhuang.ccl.io.FileUtils;
import org.jackhuang.ccl.log.ILogger;
import org.jackhuang.ccl.log.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 下载缓存管理器
 */
public class DownloadCacheManager {
    private static final ILogger logger = LoggerFactory.getLogger(DownloadCacheManager.class);
    
    private final Path cacheDir;
    private final Map<String, CacheEntry> cache;
    private final long maxCacheSize;
    private final long ttlMillis;

    public DownloadCacheManager(Path cacheDir, long maxCacheSize, long ttlHours) {
        this.cacheDir = cacheDir;
        this.cache = new ConcurrentHashMap<>();
        this.maxCacheSize = maxCacheSize;
        this.ttlMillis = ttlHours * 60 * 60 * 1000L;
        
        loadCacheIndex();
    }

    /**
     * 获取缓存条目
     */
    public Optional<CacheEntry> get(String url) {
        CacheEntry entry = cache.get(url);
        if (entry == null) {
            return Optional.empty();
        }
        
        // 检查过期
        if (System.currentTimeMillis() - entry.timestamp > ttlMillis) {
            cache.remove(url);
            return Optional.empty();
        }
        
        // 检查文件是否存在
        File file = cacheDir.resolve(entry.fileName).toFile();
        if (!file.exists()) {
            cache.remove(url);
            return Optional.empty();
        }
        
        return Optional.of(entry);
    }

    /**
     * 添加缓存条目
     */
    public void put(String url, String fileName, long size, String checksum) {
        CacheEntry entry = new CacheEntry(fileName, size, checksum);
        cache.put(url, entry);
        saveCacheIndex();
        
        // 检查缓存大小
        checkCacheSize();
    }

    /**
     * 移除缓存条目
     */
    public void remove(String url) {
        CacheEntry entry = cache.remove(url);
        if (entry != null) {
            File file = cacheDir.resolve(entry.fileName).toFile();
            if (file.exists()) {
                file.delete();
            }
            saveCacheIndex();
        }
    }

    /**
     * 清空所有缓存
     */
    public void clear() {
        cache.clear();
        try {
            FileUtils.delete(cacheDir.toFile());
            Files.createDirectories(cacheDir);
        } catch (IOException e) {
            logger.error("清空缓存失败", e);
        }
        saveCacheIndex();
    }

    /**
     * 获取缓存统计
     */
    public CacheStats getStats() {
        long totalSize = 0;
        int count = 0;
        
        for (CacheEntry entry : cache.values()) {
            totalSize += entry.size;
            count++;
        }
        
        return new CacheStats(count, totalSize, maxCacheSize);
    }

    private void loadCacheIndex() {
        File indexFile = cacheDir.resolve(".cache-index").toFile();
        if (!indexFile.exists()) {
            return;
        }
        
        try {
            Properties props = new Properties();
            props.load(Files.newInputStream(indexFile.toPath()));
            
            for (String url : props.stringPropertyNames()) {
                String[] parts = props.getProperty(url).split(",");
                if (parts.length >= 3) {
                    CacheEntry entry = new CacheEntry(parts[0], Long.parseLong(parts[1]), parts[2]);
                    entry.timestamp = Long.parseLong(parts[3]);
                    cache.put(url, entry);
                }
            }
            
            logger.info("已加载 %d 个缓存条目", cache.size());
        } catch (Exception e) {
            logger.error("加载缓存索引失败", e);
        }
    }

    private void saveCacheIndex() {
        try {
            Files.createDirectories(cacheDir);
            File indexFile = cacheDir.resolve(".cache-index").toFile();
            
            Properties props = new Properties();
            for (Map.Entry<String, CacheEntry> e : cache.entrySet()) {
                CacheEntry entry = e.getValue();
                props.setProperty(e.getKey(), 
                    String.format("%s,%d,%s,%d", entry.fileName, entry.size, entry.checksum, entry.timestamp));
            }
            
            try (java.io.OutputStream os = Files.newOutputStream(indexFile.toPath())) {
                props.store(os, "HMCL Download Cache Index");
            }
        } catch (IOException e) {
            logger.error("保存缓存索引失败", e);
        }
    }

    private void checkCacheSize() {
        long totalSize = 0;
        for (CacheEntry entry : cache.values()) {
            totalSize += entry.size;
        }
        
        if (totalSize > maxCacheSize) {
            logger.info("缓存大小超出限制，开始清理...");
            cleanOldest((totalSize - maxCacheSize) / 2);
        }
    }

    private void cleanOldest(long sizeToFree) {
        List<Map.Entry<String, CacheEntry>> sorted = new ArrayList<>(cache.entrySet());
        sorted.sort(Comparator.comparingLong(e -> e.getValue().timestamp));
        
        long freed = 0;
        for (Map.Entry<String, CacheEntry> entry : sorted) {
            if (freed >= sizeToFree) break;
            remove(entry.getKey());
            freed += entry.getValue().size;
        }
        
        logger.info("已清理 %d 字节缓存", freed);
    }

    /**
     * 缓存条目
     */
    public static class CacheEntry {
        String fileName;
        long size;
        String checksum;
        long timestamp;

        CacheEntry(String fileName, long size, String checksum) {
            this.fileName = fileName;
            this.size = size;
            this.checksum = checksum;
            this.timestamp = System.currentTimeMillis();
        }
    }

    /**
     * 缓存统计
     */
    public static class CacheStats {
        public final int count;
        public final long usedSize;
        public final long maxSize;

        CacheStats(int count, long usedSize, long maxSize) {
            this.count = count;
            this.usedSize = usedSize;
            this.maxSize = maxSize;
        }

        public double getUsagePercent() {
            return maxSize > 0 ? (double) usedSize / maxSize * 100 : 0;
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
