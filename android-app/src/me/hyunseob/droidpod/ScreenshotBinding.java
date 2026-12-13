package me.hyunseob.droidpod;

import java.util.UUID;

/** An immutable observation, never inferred from a different client's latest image. */
final class ScreenshotBinding {
    static final long MAX_AGE_MS = 30_000;

    final String id = UUID.randomUUID().toString();
    private final String layout;
    private final long capturedAt;
    private final int screenW, screenH, imageW, imageH;

    ScreenshotBinding(String layout, long capturedAt, int screenW, int screenH, int imageW, int imageH) {
        this.layout = layout;
        this.capturedAt = capturedAt;
        this.screenW = screenW;
        this.screenH = screenH;
        this.imageW = imageW;
        this.imageH = imageH;
    }

    boolean matches(String requestedId, String currentLayout, long now, int width, int height) {
        return mismatch(requestedId, currentLayout, now, width, height) == null;
    }

    String mismatch(String requestedId, String currentLayout, long now, int width, int height) {
        if (!id.equals(requestedId)) return "Screenshot ID is not the latest image";
        if (now < capturedAt || now - capturedAt >= MAX_AGE_MS) return "Screenshot has expired";
        if (width != screenW || height != screenH) return "Display size changed";
        return layoutMismatch(layout, currentLayout);
    }

    /** Return only a reason; never expose the window fingerprint to callers. */
    static String layoutMismatch(String expected, String current) {
        if (expected.equals(current)) return null;
        if (current != null) {
            int a = expected.lastIndexOf(":r");
            int b = current.lastIndexOf(":r");
            if (a >= 0 && a == b && expected.regionMatches(0, current, 0, a)) {
                return "Android reported a UI change";
            }
        }
        return "Window or display layout changed";
    }

    boolean contains(int x, int y) {
        return x >= 0 && x < imageW && y >= 0 && y < imageH;
    }

    int screenX(int x) { return (int) Math.round((double) x * screenW / imageW); }

    int screenY(int y) { return (int) Math.round((double) y * screenH / imageH); }
}
