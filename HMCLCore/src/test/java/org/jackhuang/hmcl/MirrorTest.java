package org.jackhuang.hmcl;

import org.jackhuang.hmcl.download.mirror.MirrorManager;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MirrorTest {

    @Test
    void testMirrorManager() {
        MirrorManager manager = new MirrorManager();
        
        // 测试获取所有镜像
        var mirrors = manager.getAllMirrors();
        assertTrue(mirrors.size() > 0);
        
        // 测试获取特定类型的镜像
        var mcMirrors = manager.getMirrors(MirrorManager.MirrorType.MINECRAFT);
        assertTrue(mcMirrors.size() > 0);
        
        // 测试获取下一个镜像
        var nextMirror = manager.getNextMirror(MirrorManager.MirrorType.MINECRAFT);
        assertTrue(nextMirror.isPresent());
    }

    @Test
    void testMirrorOperations() {
        MirrorManager manager = new MirrorManager();
        int initialCount = manager.getAllMirrors().size();
        
        // 添加镜像
        MirrorManager.Mirror newMirror = new MirrorManager.Mirror(
            "Test Mirror",
            MirrorManager.MirrorType.MAVEN,
            "https://test.example.com/",
            0.5,
            true
        );
        manager.addMirror(newMirror);
        
        assertEquals(initialCount + 1, manager.getAllMirrors().size());
        
        // 启用/禁用镜像
        manager.setMirrorEnabled("Test Mirror", false);
        var disabled = manager.getAllMirrors().stream()
            .filter(m -> m.getName().equals("Test Mirror"))
            .findFirst();
        assertTrue(disabled.isPresent());
        assertFalse(disabled.get().isEnabled());
        
        // 移除镜像
        manager.removeMirror("Test Mirror");
        assertEquals(initialCount, manager.getAllMirrors().size());
    }

    @Test
    void testMirrorLatencyUpdate() {
        MirrorManager manager = new MirrorManager();
        
        var mirrors = manager.getAllMirrors();
        assertTrue(mirrors.size() > 0);
        
        MirrorManager.Mirror mirror = mirrors.get(0);
        String name = mirror.getName();
        
        manager.updateMirrorLatency(name, 100);
        var updated = manager.getAllMirrors().stream()
            .filter(m -> m.getName().equals(name))
            .findFirst();
        
        assertTrue(updated.isPresent());
        assertEquals(100, updated.get().getLatencyMs());
    }
}
