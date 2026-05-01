package org.jackhuang.hmcl;

import org.jackhuang.hmcl.game.version.VersionParser;
import org.jackhuang.hmcl.game.version.VersionManager;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameVersionTest {

    @Test
    void testVersionParser() {
        VersionParser.ParsedVersion v1 = VersionParser.parse("1.21.4");
        assertNotNull(v1);
        assertEquals(1, v1.major);
        assertEquals(21, v1.minor);
        assertEquals(4, v1.patch);
        assertFalse(v1.isSnapshot);
        
        VersionParser.ParsedVersion v2 = VersionParser.parse("24w21a");
        assertNotNull(v2);
        assertEquals(1, v2.major);
        assertEquals(24, v2.minor);
        assertTrue(v2.isSnapshot);
        
        VersionParser.ParsedVersion v3 = VersionParser.parse("1.20.2");
        assertNotNull(v3);
        assertEquals(1, v3.major);
        assertEquals(20, v3.minor);
        assertEquals(2, v3.patch);
    }

    @Test
    void testVersionComparison() {
        assertTrue(VersionParser.compare("1.21.4", "1.20.2") > 0);
        assertTrue(VersionParser.compare("1.20.2", "1.21.4") < 0);
        assertEquals(0, VersionParser.compare("1.20.2", "1.20.2"));
        assertTrue(VersionParser.compare("1.21", "1.21.4") < 0);
    }

    @Test
    void testVersionCompatibility() {
        assertTrue(VersionParser.isCompatible("1.20.2", "1.20.4"));
        assertTrue(VersionParser.isCompatible("1.20.2", "1.20.1"));
        assertFalse(VersionParser.isCompatible("1.20.2", "1.19.4"));
        assertFalse(VersionParser.isCompatible("1.21.4", "1.22.0"));
    }

    @Test
    void testRequiredJavaVersion() {
        assertEquals(16, VersionParser.getRequiredJavaVersion("1.17"));
        assertEquals(16, VersionParser.getRequiredJavaVersion("1.21"));
        assertEquals(8, VersionParser.getRequiredJavaVersion("1.12.2"));
        assertEquals(8, VersionParser.getRequiredJavaVersion("1.16.5"));
    }

    @Test
    void testVersionMetadata() {
        VersionManager.VersionMetadata metadata = new VersionManager.VersionMetadata("1.20.2", "release");
        
        assertEquals("1.20.2", metadata.id);
        assertEquals("release", metadata.type);
        assertTrue(metadata.isRelease());
        assertFalse(metadata.isSnapshot());
        assertEquals("1.20.2", metadata.getDisplayName());
    }
}
