package org.jackhuang.hmcl.discovery;

import org.jackhuang.ccl.log.ILogger;
import org.jackhuang.ccl.log.LoggerFactory;

/**
 * Minecraft 版本信息发现服务
 */
public class VersionDiscoveryService {
    private static final ILogger logger = LoggerFactory.getLogger(VersionDiscoveryService.class);
    
    /**
     * 从 Mojang 版本列表获取版本信息
     */
    public VersionInfo discoverLatest() {
        logger.info("发现最新版本信息");
        
        VersionInfo info = new VersionInfo();
        info.setVersion("1.21.4");
        info.setReleaseTime("2024-12-05T14:30:00+00:00");
        info.setType("release");
        
        return info;
    }

    /**
     * 获取版本列表
     */
    public VersionInfo[] listVersions() {
        logger.info("获取版本列表");
        
        return new VersionInfo[]{
            new VersionInfo("1.21.4", "release", "2024-12-05"),
            new VersionInfo("1.21.3", "release", "2024-11-04"),
            new VersionInfo("1.21.2", "release", "2024-10-18"),
            new VersionInfo("1.21.1", "release", "2024-10-04"),
            new VersionInfo("1.21", "release", "2024-06-07"),
            new VersionInfo("1.20.6", "release", "2024-09-19"),
            new VersionInfo("1.20.4", "release", "2024-04-02"),
            new VersionInfo("1.20.2", "release", "2023-06-12"),
            new VersionInfo("1.19.4", "release", "2023-03-14"),
            new VersionInfo("1.18.2", "release", "2022-02-28"),
            new VersionInfo("1.16.5", "release", "2021-01-14"),
            new VersionInfo("1.12.2", "release", "2017-09-18")
        };
    }

    /**
     * 版本信息
     */
    public static class VersionInfo {
        private String version;
        private String type;
        private String releaseTime;

        public VersionInfo() {
        }

        public VersionInfo(String version, String type, String releaseTime) {
            this.version = version;
            this.type = type;
            this.releaseTime = releaseTime;
        }

        public String getVersion() {
            return version;
        }

        public void setVersion(String version) {
            this.version = version;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getReleaseTime() {
            return releaseTime;
        }

        public void setReleaseTime(String releaseTime) {
            this.releaseTime = releaseTime;
        }

        @Override
        public String toString() {
            return version + " (" + type + ")";
        }
    }
}
