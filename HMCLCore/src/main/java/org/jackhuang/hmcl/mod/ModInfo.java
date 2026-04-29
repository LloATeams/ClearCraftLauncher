package org.jackhuang.hmcl.mod;

import org.jackhuang.ccl.log.ILogger;
import org.jackhuang.ccl.log.LoggerFactory;

import java.io.File;
import java.util.Objects;

/**
 * Mod 信息
 */
public class ModInfo {
    private static final ILogger logger = LoggerFactory.getLogger(ModInfo.class);

    private final String name;
    private final String version;
    private final String description;
    private final String author;
    private final File file;
    private final ModSource source;

    public ModInfo(String name, String version, String description, String author, File file, ModSource source) {
        this.name = Objects.requireNonNull(name, "name cannot be null");
        this.version = version;
        this.description = description;
        this.author = author;
        this.file = file;
        this.source = source;
    }

    public String getName() {
        return name;
    }

    public String getVersion() {
        return version;
    }

    public String getDescription() {
        return description;
    }

    public String getAuthor() {
        return author;
    }

    public File getFile() {
        return file;
    }

    public ModSource getSource() {
        return source;
    }

    public boolean isEnabled() {
        return file != null && file.exists() && !file.getName().endsWith(".disabled");
    }

    @Override
    public String toString() {
        return "ModInfo{" +
                "name='" + name + '\'' +
                ", version='" + version + '\'' +
                ", author='" + author + '\'' +
                ", source=" + source +
                '}';
    }

    public enum ModSource {
        LOCAL("本地"),
        CURSEFORGE("CurseForge"),
        MODRINTH("Modrinth"),
        MANIFEST("整合包");

        private final String displayName;

        ModSource(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }
}
