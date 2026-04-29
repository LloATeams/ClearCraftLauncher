package org.jackhuang.hmcl.download;

import org.jackhuang.ccl.log.ILogger;
import org.jackhuang.ccl.log.LoggerFactory;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 文件下载器
 */
public class Downloader {
    private static final ILogger logger = LoggerFactory.getLogger(Downloader.class);
    
    private static final int BUFFER_SIZE = 8192;
    private static final int CONNECT_TIMEOUT = 10000;
    private static final int READ_TIMEOUT = 30000;

    private final DownloadListener listener;

    public Downloader() {
        this(null);
    }

    public Downloader(DownloadListener listener) {
        this.listener = listener;
    }

    /**
     * 下载文件
     * @param url 下载地址
     * @param dest 目标文件
     * @return 下载结果
     */
    public DownloadResult download(String url, Path dest) {
        logger.info("开始下载: %s", url);
        
        HttpURLConnection connection = null;
        InputStream input = null;
        OutputStream output = null;
        
        try {
            // 确保目标目录存在
            Files.createDirectories(dest.getParent());
            
            // 建立连接
            URL urlObj = new URL(url);
            connection = (HttpURLConnection) urlObj.openConnection();
            connection.setConnectTimeout(CONNECT_TIMEOUT);
            connection.setReadTimeout(READ_TIMEOUT);
            connection.setRequestMethod("GET");
            connection.setRequestProperty("User-Agent", "HMCL/" + getVersion());
            
            int responseCode = connection.getResponseCode();
            if (responseCode != HttpURLConnection.HTTP_OK) {
                return DownloadResult.failure("HTTP错误: " + responseCode);
            }

            long totalSize = connection.getContentLengthLong();
            AtomicLong downloaded = new AtomicLong(0);

            // 下载
            input = connection.getInputStream();
            output = Files.newOutputStream(dest);
            byte[] buffer = new byte[BUFFER_SIZE];
            int bytesRead;
            
            while ((bytesRead = input.read(buffer)) != -1) {
                output.write(buffer, 0, bytesRead);
                downloaded.addAndGet(bytesRead);
                
                if (listener != null) {
                    listener.onProgress(url, downloaded.get(), totalSize);
                }
            }
            
            output.flush();
            
            logger.info("下载完成: %s", dest);
            return DownloadResult.success(dest);
            
        } catch (Exception e) {
            logger.error("下载失败: " + url, e);
            return DownloadResult.failure(e.getMessage());
        } finally {
            closeQuietly(input);
            closeQuietly(output);
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private String getVersion() {
        return "3.0";
    }

    private void closeQuietly(Closeable closeable) {
        if (closeable != null) {
            try {
                closeable.close();
            } catch (IOException ignored) {
            }
        }
    }

    public interface DownloadListener {
        void onProgress(String url, long downloaded, long total);
    }

    public static class DownloadResult {
        private final boolean success;
        private final Path path;
        private final String error;

        private DownloadResult(boolean success, Path path, String error) {
            this.success = success;
            this.path = path;
            this.error = error;
        }

        public static DownloadResult success(Path path) {
            return new DownloadResult(true, path, null);
        }

        public static DownloadResult failure(String error) {
            return new DownloadResult(false, null, error);
        }

        public boolean isSuccess() {
            return success;
        }

        public Path getPath() {
            return path;
        }

        public String getError() {
            return error;
        }
    }
}
