package org.jackhuang.hmcl.resource;

import org.jackhuang.ccl.io.FileUtils;
import org.jackhuang.ccl.log.ILogger;
import org.jackhuang.ccl.log.LoggerFactory;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Consumer;

/**
 * 资源完整性校验器
 */
public class IntegrityChecker {
    private static final ILogger logger = LoggerFactory.getLogger(IntegrityChecker.class);
    
    private final ExecutorService executor;
    
    public IntegrityChecker() {
        this.executor = Executors.newFixedThreadPool(
            Math.max(2, Runtime.getRuntime().availableProcessors() - 1)
        );
    }

    /**
     * 校验文件完整性
     */
    public CheckResult checkFile(Path file, String expectedHash, String algorithm) {
        try {
            String actualHash = computeHash(file, algorithm);
            boolean valid = expectedHash.equalsIgnoreCase(actualHash);
            
            return new CheckResult(file.getFileName().toString(), valid, 
                valid ? null : "Hash mismatch: expected " + expectedHash + ", got " + actualHash);
        } catch (IOException e) {
            return new CheckResult(file.getFileName().toString(), false, e.getMessage());
        }
    }

    /**
     * 批量校验文件
     */
    public List<CheckResult> checkFiles(Map<Path, String> files, String algorithm, 
                                        Consumer<Integer> progressCallback) {
        List<CheckResult> results = new CopyOnWriteArrayList<>();
        int total = files.size();
        int completed = 0;
        
        List<Future<CheckResult>> futures = new ArrayList<>();
        
        for (Map.Entry<Path, String> entry : files.entrySet()) {
            Future<CheckResult> future = executor.submit(() -> 
                checkFile(entry.getKey(), entry.getValue(), algorithm));
            futures.add(future);
        }
        
        for (Future<CheckResult> future : futures) {
            try {
                results.add(future.get());
                completed++;
                if (progressCallback != null) {
                    progressCallback.accept((int) ((completed * 100.0) / total));
                }
            } catch (InterruptedException | ExecutionException e) {
                logger.error("校验任务执行失败", e);
            }
        }
        
        return results;
    }

    /**
     * 计算文件哈希
     */
    public String computeHash(Path file, String algorithm) throws IOException {
        java.security.MessageDigest digest;
        try {
            digest = java.security.MessageDigest.getInstance(algorithm);
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new IOException("Unsupported hash algorithm: " + algorithm, e);
        }
        
        try (InputStream is = Files.newInputStream(file)) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = is.read(buffer)) != -1) {
                digest.update(buffer, 0, read);
            }
        }
        
        byte[] hash = digest.digest();
        StringBuilder hex = new StringBuilder();
        for (byte b : hash) {
            hex.append(String.format("%02x", b));
        }
        return hex.toString();
    }

    /**
     * 生成文件清单
     */
    public Map<Path, String> generateManifest(Path rootDir, String algorithm) throws IOException {
        Map<Path, String> manifest = new HashMap<>();
        
        Files.walk(rootDir)
            .filter(Files::isRegularFile)
            .filter(p -> !p.getFileName().toString().startsWith("."))
            .forEach(p -> {
                try {
                    String hash = computeHash(p, algorithm);
                    manifest.put(rootDir.relativize(p), hash);
                } catch (IOException e) {
                    logger.warn("Failed to hash: %s", p);
                }
            });
        
        return manifest;
    }

    /**
     * 校验目录完整性
     */
    public VerificationResult verifyDirectory(Path dir, Map<Path, String> manifest, 
                                              String algorithm, boolean repair) {
        VerificationResult result = new VerificationResult();
        
        try {
            // 校验现有文件
            for (Map.Entry<Path, String> entry : manifest.entrySet()) {
                Path file = dir.resolve(entry.getKey());
                
                if (!Files.exists(file)) {
                    result.missingFiles.add(entry.getKey());
                    continue;
                }
                
                CheckResult check = checkFile(file, entry.getValue(), algorithm);
                if (check.valid) {
                    result.validFiles++;
                } else {
                    result.corruptedFiles.add(new CorruptedFile(entry.getKey(), check.errorMessage));
                    
                    if (repair) {
                        // 修复逻辑可以在这里实现
                        logger.info("Corrupted file detected: %s", entry.getKey());
                    }
                }
            }
            
            // 检测多余文件
            Map<Path, String> actualManifest = generateManifest(dir, algorithm);
            for (Path path : actualManifest.keySet()) {
                if (!manifest.containsKey(path)) {
                    result.extraFiles.add(path);
                }
            }
            
        } catch (IOException e) {
            logger.error("目录校验失败", e);
            result.error = e.getMessage();
        }
        
        return result;
    }

    /**
     * 关闭资源
     */
    public void shutdown() {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(30, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
        }
    }

    /**
     * 校验结果
     */
    public static class CheckResult {
        public final String fileName;
        public final boolean valid;
        public final String errorMessage;

        public CheckResult(String fileName, boolean valid, String errorMessage) {
            this.fileName = fileName;
            this.valid = valid;
            this.errorMessage = errorMessage;
        }
    }

    /**
     * 校验结果摘要
     */
    public static class VerificationResult {
        public int validFiles = 0;
        public List<Path> missingFiles = new ArrayList<>();
        public List<Path> extraFiles = new ArrayList<>();
        public List<CorruptedFile> corruptedFiles = new ArrayList<>();
        public String error;

        public boolean isComplete() {
            return missingFiles.isEmpty() && corruptedFiles.isEmpty() && error == null;
        }
    }

    /**
     * 损坏文件信息
     */
    public static class CorruptedFile {
        public final Path path;
        public final String reason;

        public CorruptedFile(Path path, String reason) {
            this.path = path;
            this.reason = reason;
        }
    }
}
