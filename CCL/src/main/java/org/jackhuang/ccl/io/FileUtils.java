package org.jackhuang.ccl.io;

import java.io.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * IO 工具类
 */
public final class FileUtils {
    
    private static final int BUFFER_SIZE = 8192;

    private FileUtils() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * 读取文件内容为字符串
     */
    public static String readFile(File file) throws IOException {
        return readFile(file, StandardCharsets.UTF_8);
    }

    public static String readFile(File file, Charset charset) throws IOException {
        try (InputStream is = new FileInputStream(file);
             Reader reader = new InputStreamReader(is, charset);
             BufferedReader br = new BufferedReader(reader)) {
            return br.lines().collect(Collectors.joining("\n"));
        }
    }

    /**
     * 写入字符串到文件
     */
    public static void writeFile(File file, String content) throws IOException {
        writeFile(file, content, StandardCharsets.UTF_8, false);
    }

    public static void writeFile(File file, String content, boolean append) throws IOException {
        writeFile(file, content, StandardCharsets.UTF_8, append);
    }

    public static void writeFile(File file, String content, Charset charset, boolean append) throws IOException {
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        try (OutputStream os = new FileOutputStream(file, append);
             Writer writer = new OutputStreamWriter(os, charset);
             BufferedWriter bw = new BufferedWriter(writer)) {
            bw.write(content);
        }
    }

    /**
     * 复制文件
     */
    public static void copyFile(File source, File dest) throws IOException {
        if (!dest.exists()) {
            dest.getParentFile().mkdirs();
        }
        Files.copy(source.toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
    }

    /**
     * 复制目录
     */
    public static void copyDirectory(File source, File dest) throws IOException {
        if (!source.exists() || !source.isDirectory()) {
            throw new IllegalArgumentException("Source must be an existing directory");
        }
        if (!dest.exists()) {
            dest.mkdirs();
        }
        File[] children = source.listFiles();
        if (children != null) {
            for (File child : children) {
                File target = new File(dest, child.getName());
                if (child.isDirectory()) {
                    copyDirectory(child, target);
                } else {
                    copyFile(child, target);
                }
            }
        }
    }

    /**
     * 删除文件或目录
     */
    public static boolean delete(File file) {
        if (!file.exists()) {
            return true;
        }
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) {
                for (File child : children) {
                    if (!delete(child)) {
                        return false;
                    }
                }
            }
        }
        return file.delete();
    }

    /**
     * 列出目录下的所有文件
     */
    public static List<File> listFiles(File directory) {
        if (!directory.exists() || !directory.isDirectory()) {
            return List.of();
        }
        File[] files = directory.listFiles();
        if (files == null) {
            return List.of();
        }
        return Stream.of(files)
                .filter(File::isFile)
                .collect(Collectors.toList());
    }

    /**
     * 列出目录下的所有子目录
     */
    public static List<File> listDirectories(File directory) {
        if (!directory.exists() || !directory.isDirectory()) {
            return List.of();
        }
        File[] dirs = directory.listFiles();
        if (dirs == null) {
            return List.of();
        }
        return Stream.of(dirs)
                .filter(File::isDirectory)
                .collect(Collectors.toList());
    }

    /**
     * 确保目录存在
     */
    public static void ensureDirectory(File directory) {
        if (directory.exists()) {
            if (!directory.isDirectory()) {
                throw new IllegalStateException("File exists and is not a directory: " + directory);
            }
        } else {
            if (!directory.mkdirs()) {
                throw new IllegalStateException("Failed to create directory: " + directory);
            }
        }
    }

    /**
     * 获取文件扩展名
     */
    public static String getExtension(File file) {
        String name = file.getName();
        int lastDot = name.lastIndexOf('.');
        return lastDot > 0 ? name.substring(lastDot + 1) : "";
    }

    /**
     * 获取不带扩展名的文件名
     */
    public static String getBaseName(File file) {
        String name = file.getName();
        int lastDot = name.lastIndexOf('.');
        return lastDot > 0 ? name.substring(0, lastDot) : name;
    }
}
