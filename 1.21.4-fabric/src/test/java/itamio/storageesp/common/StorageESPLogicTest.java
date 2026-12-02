package itamio.storageesp.common;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StorageESPLogicTest {
    @Test
    void fadeAlphaClamps() {
        assertEquals(1.0, StorageESPLogic.fadeAlpha(100, 0));
        assertEquals(0.0, StorageESPLogic.fadeAlpha(0, 10));
        assertEquals(1.0, StorageESPLogic.fadeAlpha(100, 10));
        assertEquals(0.25, StorageESPLogic.fadeAlpha(25, 10), 1e-9);
    }

    @Test
    void visibilityThresholdMatchesMeteor() {
        assertFalse(StorageESPLogic.isVisibleAlpha(0.074));
        assertTrue(StorageESPLogic.isVisibleAlpha(0.075));
        assertTrue(StorageESPLogic.isVisibleAlpha(1.0));
    }

    @Test
    void openedOverrideOnlyWhenAlphaPositive() {
        assertFalse(StorageESPLogic.hasOpenedOverride(StorageESPState.argb(203, 90, 203, 0)));
        assertTrue(StorageESPLogic.hasOpenedOverride(StorageESPState.argb(203, 90, 203, 1)));
    }

    @Test
    void hideOpenedBehavior() {
        assertTrue(StorageESPLogic.shouldRender(false, true));
        assertFalse(StorageESPLogic.shouldRender(true, true));
        assertTrue(StorageESPLogic.shouldRender(true, false));
    }

    @Test
    void openedColorTakesPrecedenceWhenEnabled() {
        int base = StorageESPState.argb(1,2,3,255);
        int opened = StorageESPState.argb(9,8,7,128);
        assertEquals(opened, StorageESPLogic.lineColor(base, true, opened));
        assertEquals(base, StorageESPLogic.lineColor(base, false, opened));
        assertEquals(base, StorageESPLogic.lineColor(base, true, StorageESPState.argb(9,8,7,0)));
    }

    @Test
    void shapeModeFlags() {
        assertTrue(StorageESPLogic.drawLines(StorageESPState.ShapeMode.Lines));
        assertFalse(StorageESPLogic.drawSides(StorageESPState.ShapeMode.Lines));
        assertFalse(StorageESPLogic.drawLines(StorageESPState.ShapeMode.Sides));
        assertTrue(StorageESPLogic.drawSides(StorageESPState.ShapeMode.Sides));
        assertTrue(StorageESPLogic.drawLines(StorageESPState.ShapeMode.Both));
        assertTrue(StorageESPLogic.drawSides(StorageESPState.ShapeMode.Both));
    }

    @Test
    void meteorDefaults() {
        assertTrue(StorageESPState.enabled);
        assertEquals(StorageESPState.Mode.Shader, StorageESPState.mode);
        assertFalse(StorageESPState.tracers);
        assertEquals(StorageESPState.ShapeMode.Both, StorageESPState.shapeMode);
        assertEquals(50, StorageESPState.fillOpacity);
        assertEquals(1, StorageESPState.outlineWidth);
        assertEquals(3.5, StorageESPState.glowMultiplier, 1e-9);
        assertEquals(6.0, StorageESPState.fadeDistance, 1e-9);
        assertFalse(StorageESPState.hideOpened);
        assertEquals(0, StorageESPState.a(StorageESPState.openedColor));
    }
}
