package org.jackhuang.ccl;

import org.jackhuang.ccl.util.StringUtils;
import org.jackhuang.ccl.util.Optional;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CCLTest {

    @Test
    void testStringUtils() {
        assertTrue(StringUtils.isEmpty(null));
        assertTrue(StringUtils.isEmpty(""));
        assertFalse(StringUtils.isEmpty("hello"));
        
        assertTrue(StringUtils.isBlank(null));
        assertTrue(StringUtils.isBlank(""));
        assertTrue(StringUtils.isBlank("   "));
        assertFalse(StringUtils.isBlank(" hello "));
        
        assertEquals("default", StringUtils.defaultString(null, "default"));
        assertEquals("hello", StringUtils.defaultString("hello", "default"));
        
        assertEquals("hello", StringUtils.trim("  hello  "));
        assertNull(StringUtils.trim(null));
    }

    @Test
    void testOptional() {
        Optional<String> empty = Optional.empty();
        assertTrue(empty.isEmpty());
        assertFalse(empty.isPresent());
        
        Optional<String> present = Optional.of("hello");
        assertTrue(present.isPresent());
        assertFalse(present.isEmpty());
        assertEquals("hello", present.get());
        
        assertEquals("default", present.orElse("default"));
        assertEquals("hello", present.orElseGet(() -> "default"));
    }
}
