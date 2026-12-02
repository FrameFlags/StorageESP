/*
 * StorageESP - faithful standalone port of Meteor Client StorageESP behavior.
 * Copyright (c) Itamio
 * Based on Meteor Client (https://github.com/MeteorDevelopment/meteor-client)
 * Copyright (c) Meteor Development. GPL-3.0.
 */
package itamio.storageesp.common;

public final class StorageESPLogic {
    private StorageESPLogic() {}

    public static boolean shouldRender(boolean interacted, boolean hideOpened) {
        return !(interacted && hideOpened);
    }

    public static double fadeAlpha(double distSq, double fadeDistance) {
        double fadeSq = fadeDistance * fadeDistance;
        if (fadeSq <= 0) return 1.0;
        double a = distSq / fadeSq;
        if (a > 1.0) a = 1.0;
        return a;
    }

    public static boolean isVisibleAlpha(double a) {
        return a >= 0.075;
    }

    public static int applyFade(int argb, double a) {
        int alpha = (int) (StorageESPState.a(argb) * a);
        return StorageESPState.withAlpha(argb, alpha);
    }

    public static int applySideOpacity(int argb, double a, int fillOpacity) {
        int alpha = (int) (fillOpacity * a);
        return StorageESPState.withAlpha(argb, alpha);
    }

    public static boolean hasOpenedOverride(int openedColor) {
        return StorageESPState.a(openedColor) > 0;
    }

    public static int lineColor(int baseColor, boolean interacted, int openedColor) {
        return (interacted && hasOpenedOverride(openedColor)) ? openedColor : baseColor;
    }

    public static boolean drawLines(StorageESPState.ShapeMode mode) {
        return mode == StorageESPState.ShapeMode.Lines || mode == StorageESPState.ShapeMode.Both;
    }

    public static boolean drawSides(StorageESPState.ShapeMode mode) {
        return mode == StorageESPState.ShapeMode.Sides || mode == StorageESPState.ShapeMode.Both;
    }
}
