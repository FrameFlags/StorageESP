/*
 * StorageESP - faithful standalone port of Meteor Client StorageESP behavior.
 * Copyright (c) Itamio
 * Based on Meteor Client (https://github.com/MeteorDevelopment/meteor-client)
 * Copyright (c) Meteor Development. GPL-3.0.
 */
package itamio.storageesp.common;

import java.util.HashSet;
import java.util.Set;

public final class StorageESPState {
    public static boolean enabled = true;
    public static Mode mode = Mode.Shader; // Meteor default; standalone adapters may render Box-equivalent
    public static boolean tracers = false;
    public static ShapeMode shapeMode = ShapeMode.Both;
    public static int fillOpacity = 50;
    public static int outlineWidth = 1; // shader-only in Meteor
    public static double glowMultiplier = 3.5; // shader-only in Meteor
    public static double fadeDistance = 6.0;

    public static boolean hideOpened = false;
    public static int openedColor = argb(203, 90, 203, 0); // transparent by default

    public static int chestColor = argb(255, 160, 0, 255);
    public static int trappedChestColor = argb(255, 0, 0, 255);
    public static int barrelColor = argb(255, 160, 0, 255);
    public static int shulkerColor = argb(255, 160, 0, 255);
    public static int enderChestColor = argb(120, 0, 255, 255);
    public static int otherColor = argb(140, 140, 140, 255);

    // Platform code stores BlockPos instances (or equivalent immutable keys).
    public static final Set<Object> interacted = new HashSet<>();

    public enum Mode { Box, Shader }
    public enum ShapeMode { Lines, Sides, Both }

    private StorageESPState() {}

    public static int argb(int r, int g, int b, int a) {
        return ((a & 255) << 24) | ((r & 255) << 16) | ((g & 255) << 8) | (b & 255);
    }
    public static int a(int c) { return (c >>> 24) & 255; }
    public static int r(int c) { return (c >>> 16) & 255; }
    public static int g(int c) { return (c >>> 8) & 255; }
    public static int b(int c) { return c & 255; }
    public static int withAlpha(int c, int a) { return (c & 0x00FFFFFF) | ((clamp255(a)) << 24); }
    public static int clamp255(int v) { return v < 0 ? 0 : Math.min(255, v); }

    public static void clearInteracted() { interacted.clear(); }
}
