package org.jackhuang.hmcl.resource;

import org.jackhuang.ccl.io.FileUtils;
import org.jackhuang.ccl.log.ILogger;
import org.jackhuang.ccl.log.LoggerFactory;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.BiConsumer;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

/**
 * 资源包处理器
 */
public class ResourcePackProcessor {
    private static final ILogger logger = LoggerFactory.getLogger(ResourcePackProcessor.class);
    
    private static final String[] SUPPORTED_EXTENSIONS = {".zip", ".mrpack"};
    private static final int BUFFER_SIZE = 8192;

    /**
     * 资源包信息
     */
    public static class ResourcePackInfo {
        public String name;
        public String format;
        public long size;
        public String hash;
        public Path path;
        public List<String> conflicts = new ArrayList<>();
        public boolean valid = true;
        public String errorMessage;
    }

    /**
     * 提取资源包
     */
    public void extract(Path zipFile, Path destDir, BiConsumer<Long, Long> progressCallback) throws IOException {
        Files.createDirectories(destDir);
        
        long totalSize = Files.size(zipFile);
        long extracted = 0;
        
        try (ZipInputStream zis = new ZipInputStream(Files.newInputStream(zipFile))) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                Path targetPath = destDir.resolve(entry.getName());
                
                // 安全检查：防止路径遍历攻击
                if (!targetPath.normalize().startsWith(destDir.normalize())) {
                    throw new IOException("Invalid zip entry path: " + entry.getName());
                }
                
                if (entry.isDirectory()) {
                    Files.createDirectories(targetPath);
                } else {
                    Files.createDirectories(targetPath.getParent());
                    
                    try (OutputStream os = Files.newOutputStream(targetPath)) {
                        byte[] buffer = new byte[BUFFER_SIZE];
                        int len;
                        while ((len = zis.read(buffer)) > 0) {
                            os.write(buffer, 0, len);
                            extracted += len;
                            if (progressCallback != null) {
                                progressCallback.accept(extracted, totalSize);
                            }
                        }
                    }
                }
                
                zis.closeEntry();
            }
        }
        
        logger.info("资源包已提取: %s", destDir);
    }

    /**
     * 打包资源目录
     */
    public void pack(Path sourceDir, Path destFile, BiConsumer<Long, Long> progressCallback) throws IOException {
        List<Path> files = collectFiles(sourceDir);
        long totalSize = 0;
        
        // 计算总大小
        for (Path file : files) {
            totalSize += Files.size(file);
        }
        
        long packed = 0;
        
        try (ZipOutputStream zos = new ZipOutputStream(Files.newOutputStream(destFile))) {
            for (Path file : files) {
                String entryName = sourceDir.relativize(file).toString().replace('\\', '/');
                zos.putNextEntry(new ZipEntry(entryName));
                
                try (InputStream is = Files.newInputStream(file)) {
                    byte[] buffer = new byte[BUFFER_SIZE];
                    int len;
                    while ((len = is.read(buffer)) > 0) {
                        zos.write(buffer, 0, len);
                        packed += len;
                        if (progressCallback != null) {
                            progressCallback.accept(packed, totalSize);
                        }
                    }
                }
                
                zos.closeEntry();
            }
        }
        
        logger.info("资源包已创建: %s", destFile);
    }

    /**
     * 分析资源包
     */
    public ResourcePackInfo analyze(Path packFile) {
        ResourcePackInfo info = new ResourcePackInfo();
        info.path = packFile;
        info.name = packFile.getFileName().toString();
        
        if (!Files.exists(packFile)) {
            info.valid = false;
            info.errorMessage = "文件不存在";
            return info;
        }
        
        info.size = Files.size(packFile);
        
        try {
            // 检查扩展名
            String ext = getExtension(packFile.getFileName().toString());
            if (!Arrays.asList(SUPPORTED_EXTENSIONS).contains("." + ext)) {
                info.valid = false;
                info.errorMessage = "不支持的文件格式: " + ext;
                return info;
            }
            
            // 分析 ZIP 内容
            Set<String> allFiles = new HashSet<>();
            
            try (ZipInputStream zis = new ZipInputStream(Files.newInputStream(packFile))) {
                ZipEntry entry;
                while ((entry = zis.getNextEntry()) != null) {
                    allFiles.add(entry.getName());
                    zis.closeEntry();
                }
            }
            
            // 检测可能的冲突
            detectConflicts(allFiles, info.conflicts);
            
            // 检测格式
            if (allFiles.contains("pack.mcmeta")) {
                info.format = "Minecraft Resource Pack";
            } else if (allFiles.contains("pack.png")) {
                info.format = "Minecraft Resource Pack (legacy)";
            } else {
                info.format = "Unknown";
            }
            
        } catch (IOException e) {
            info.valid = false;
            info.errorMessage = "分析失败: " + e.getMessage();
        }
        
        return info;
    }

    /**
     * 计算资源包哈希
     */
    public String computeHash(Path packFile) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-1");
            try (InputStream is = Files.newInputStream(packFile)) {
                byte[] buffer = new byte[BUFFER_SIZE];
                int len;
                while ((len = is.read(buffer)) > 0) {
                    md.update(buffer, 0, len);
                }
            }
            
            byte[] hash = md.digest();
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            logger.error("计算哈希失败", e);
            return null;
        }
    }

    private List<Path> collectFiles(Path dir) throws IOException {
        List<Path> files = new ArrayList<>();
        
        Files.walk(dir)
            .filter(Files::isRegularFile)
            .filter(p -> !p.getFileName().toString().startsWith("."))
            .forEach(files::add);
        
        return files;
    }

    private void detectConflicts(Set<String> files, List<String> conflicts) {
        // 检测重复的文件路径（忽略大小写）
        Map<String, List<String>> caseInsensitive = new HashMap<>();
        
        for (String file : files) {
            String lower = file.toLowerCase();
            caseInsensitive.computeIfAbsent(lower, k -> new ArrayList<>()).add(file);
        }
        
        for (List<String> duplicates : caseInsensitive.values()) {
            if (duplicates.size() > 1) {
                conflicts.add("Case conflict: " + String.join(" vs ", duplicates));
            }
        }
        
        // 检测元数据冲突
        if (files.contains("pack.mcmeta") && files.contains("pack.png")) {
            // 正常情况，不算冲突
        }
    }

    private String getExtension(String filename) {
        int lastDot = filename.lastIndexOf('.');
        return lastDot > 0 ? filename.substring(lastDot + 1).toLowerCase() : "";
    }
}
