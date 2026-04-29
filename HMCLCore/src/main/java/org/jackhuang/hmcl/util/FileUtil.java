package org.jackhuang.hmcl.util;

import org.jackhuang.ccl.log.ILogger;
import org.jackhuang.ccl.log.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * 文件工具类
 */
public final class FileUtil {
    private static final ILogger logger = LoggerFactory.getLogger(FileUtil.class);

    private FileUtil() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * 计算文件 SHA1
     */
    public static String getSHA1(File file) {
        return hashFile(file, "SHA-1");
    }

    /**
     * 计算文件 MD5
     */
    public static String getMD5(File file) {
        return hashFile(file, "MD5");
    }

    private static String hashFile(File file, String algorithm) {
        if (!file.exists() || !file.isFile()) {
            return null;
        }

        try {
            MessageDigest digest = MessageDigest.getInstance(algorithm);
            byte[] data = Files.readAllBytes(file.toPath());
            byte[] hash = digest.digest(data);
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException | IOException e) {
            logger.error("计算文件哈希失败: " + algorithm, e);
            return null;
        }
    }

    /**
     * 格式化文件大小
     */
    public static String formatSize(long bytes) {
        if (bytes < 1024) {
            return bytes + " B";
        }
        int unit = 0;
        double size = bytes;
        String[] units = {"B", "KB", "MB", "GB", "TB"};
        while (size >= 1024 && unit < units.length - 1) {
            size /= 1024;
            unit++;
        }
        return String.format("%.2f %s", size, units[unit]);
    }

    /**
     * 获取文件名（不含扩展名）
     */
    public static String getBaseName(String filename) {
        if (filename == null) {
            return null;
        }
        int lastDot = filename.lastIndexOf('.');
        return lastDot > 0 ? filename.substring(0, lastDot) : filename;
    }

    /**
     * 获取文件扩展名
     */
    public static String getExtension(String filename) {
        if (filename == null) {
            return "";
        }
        int lastDot = filename.lastIndexOf('.');
        return lastDot > 0 ? filename.substring(lastDot + 1).toLowerCase() : "";
    }

    /**
     * 规范化路径
     */
    public static String normalizePath(String path) {
        if (path == null) {
            return null;
        }
        return path.replace('\\', '/');
    }
}
