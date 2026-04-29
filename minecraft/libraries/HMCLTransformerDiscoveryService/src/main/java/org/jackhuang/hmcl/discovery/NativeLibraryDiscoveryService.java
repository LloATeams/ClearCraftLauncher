package org.jackhuang.hmcl.discovery;

import org.jackhuang.ccl.log.ILogger;
import org.jackhuang.ccl.log.LoggerFactory;

/**
 * Minecraft 原生库发现服务
 */
public class NativeLibraryDiscoveryService {
    private static final ILogger logger = LoggerFactory.getLogger(NativeLibraryDiscoveryService.class);
    
    /**
     * 发现指定平台和版本的原生库
     */
    public NativeLibraryInfo discover(String minecraftVersion, String osName, String osArch) {
        logger.info("发现原生库: Minecraft=%s, OS=%s, Arch=%s", 
                minecraftVersion, osName, osArch);
        
        NativeLibraryInfo info = new NativeLibraryInfo();
        info.setMinecraftVersion(minecraftVersion);
        info.setOsName(osName);
        info.setOsArch(osArch);
        info.setNativesDirectory("natives");
        
        // 平台映射
        String nativeOs = mapOsName(osName);
        String nativeArch = mapArch(osArch);
        
        info.setNativeOs(nativeOs);
        info.setNativeArch(nativeArch);
        
        // 发现原生库列表
        String[] requiredLibs = getRequiredNatives(minecraftVersion);
        info.setRequiredLibraries(requiredLibs);
        
        logger.info("原生库发现完成: %s", info);
        return info;
    }

    private String mapOsName(String osName) {
        if (osName.contains("win")) return "windows";
        if (osName.contains("mac")) return "osx";
        if (osName.contains("linux")) return "linux";
        if (osName.contains("bsd")) return "bsd";
        return "unknown";
    }

    private String mapArch(String arch) {
        if (arch.contains("64")) return "64";
        if (arch.contains("86")) return "32";
        return arch;
    }

    private String[] getRequiredNatives(String version) {
        // Minecraft 1.17+ 需要的原生库
        if (compareVersion(version, "1.17") >= 0) {
            return new String[]{
                "lwjgl",
                "lwjgl_natives",
                "opensoundsystem"
            };
        }
        // 1.7-1.16 的原生库
        if (compareVersion(version, "1.7") >= 0) {
            return new String[]{
                "lwjgl",
                "lwjgl_natives",
                "lwjgl_antenna",
                "opensoundsystem"
            };
        }
        // 1.6 及以下
        return new String[]{
            "lwjgl",
            "lwjgl_natives",
            "jinput"
        };
    }

    private int compareVersion(String v1, String v2) {
        String[] parts1 = v1.split("\\.");
        String[] parts2 = v2.split("\\.");
        int length = Math.max(parts1.length, parts2.length);
        for (int i = 0; i < length; i++) {
            int p1 = i < parts1.length ? parsePart(parts1[i]) : 0;
            int p2 = i < parts2.length ? parsePart(parts2[i]) : 0;
            if (p1 != p2) {
                return Integer.compare(p1, p2);
            }
        }
        return 0;
    }

    private int parsePart(String part) {
        StringBuilder num = new StringBuilder();
        for (char c : part.toCharArray()) {
            if (Character.isDigit(c)) {
                num.append(c);
            } else {
                break;
            }
        }
        return num.length() > 0 ? Integer.parseInt(num.toString()) : 0;
    }

    /**
     * 原生库信息
     */
    public static class NativeLibraryInfo {
        private String minecraftVersion;
        private String osName;
        private String osArch;
        private String nativesDirectory;
        private String nativeOs;
        private String nativeArch;
        private String[] requiredLibraries;

        public String getMinecraftVersion() {
            return minecraftVersion;
        }

        public void setMinecraftVersion(String minecraftVersion) {
            this.minecraftVersion = minecraftVersion;
        }

        public String getOsName() {
            return osName;
        }

        public void setOsName(String osName) {
            this.osName = osName;
        }

        public String getOsArch() {
            return osArch;
        }

        public void setOsArch(String osArch) {
            this.osArch = osArch;
        }

        public String getNativesDirectory() {
            return nativesDirectory;
        }

        public void setNativesDirectory(String nativesDirectory) {
            this.nativesDirectory = nativesDirectory;
        }

        public String getNativeOs() {
            return nativeOs;
        }

        public void setNativeOs(String nativeOs) {
            this.nativeOs = nativeOs;
        }

        public String getNativeArch() {
            return nativeArch;
        }

        public void setNativeArch(String nativeArch) {
            this.nativeArch = nativeArch;
        }

        public String[] getRequiredLibraries() {
            return requiredLibraries;
        }

        public void setRequiredLibraries(String[] requiredLibraries) {
            this.requiredLibraries = requiredLibraries;
        }

        @Override
        public String toString() {
            return "NativeLibraryInfo{" +
                    "minecraftVersion='" + minecraftVersion + '\'' +
                    ", os=" + nativeOs + "-" + nativeArch +
                    ", libs=" + (requiredLibraries != null ? requiredLibraries.length : 0) +
                    '}';
        }
    }
}
