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
        return id.equals(requestedId) && layout.equals(currentLayout)
                && now >= capturedAt && now - capturedAt < MAX_AGE_MS
                && width == screenW && height == screenH;
    }

    boolean contains(int x, int y) {
        return x >= 0 && x < imageW && y >= 0 && y < imageH;
    }

    int screenX(int x) { return (int) Math.round((double) x * screenW / imageW); }

    int screenY(int y) { return (int) Math.round((double) y * screenH / imageH); }
}
