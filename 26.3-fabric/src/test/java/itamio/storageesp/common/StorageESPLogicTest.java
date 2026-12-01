package itamio.storageesp.common;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StorageESPLogicTest {
    @Test
    void fadeAlphaClamps() {
        assertEquals(1.0, StorageESPLogic.fadeAlpha(100, 0));
        assertEquals(0.0, StorageESPLogic.fadeAlpha(0, 10));
        assertEquals(1.0, StorageESPLogic.fadeAlpha(100, 10));
        assertEquals(0.25, StorageESPLogic.fadeAlpha(25, 10));
    }

    @Test
    void visibilityThreshold() {
        assertFalse(StorageESPLogic.isVisibleAlpha(0.074));
        assertTrue(StorageESPLogic.isVisibleAlpha(0.075));
    }

    @Test
    void openedOverride() {
        assertFalse(StorageESPLogic.hasOpenedOverride(StorageESPState.argb(1,2,3,0)));
        assertTrue(StorageESPLogic.hasOpenedOverride(StorageESPState.argb(1,2,3,1)));
    }

    @Test
    void shouldRenderHideOpened() {
        assertTrue(StorageESPLogic.shouldRender(false, true));
        assertFalse(StorageESPLogic.shouldRender(true, true));
        assertTrue(StorageESPLogic.shouldRender(true, false));
    }
}
