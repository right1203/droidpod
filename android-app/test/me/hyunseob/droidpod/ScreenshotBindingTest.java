package me.hyunseob.droidpod;

final class ScreenshotBindingTest {
    static void run() {
        ScreenshotBinding shot = new ScreenshotBinding("main:left", 100, 1200, 1800, 600, 900);
        ScreenshotBinding newer = new ScreenshotBinding("main:left", 200, 1200, 1800, 600, 900);
        Check.that(shot.matches(shot.id, "main:left", 100, 1200, 1800), "fresh screenshot");
        Check.that(!shot.matches("", "main:left", 100, 1200, 1800), "must provide screenshot id");
        Check.that(!newer.matches(shot.id, "main:left", 200, 1200, 1800), "different image cannot reuse id");
        Check.that(!shot.matches(shot.id, "main:right", 100, 1200, 1800), "same dimensions, changed layout");
        Check.that(!shot.matches(shot.id, "main:left", 100, 900, 1800), "fold changed screen");
        Check.that(!shot.matches(shot.id, "main:left", 100 + ScreenshotBinding.MAX_AGE_MS, 1200, 1800), "expired");
        Check.that(ScreenshotBinding.layoutMismatch("main:left:r8", "main:left:r9").equals("Android reported a UI change"),
                "revision-only change is distinguishable from movement");
        Check.that(ScreenshotBinding.layoutMismatch("main:left:r8", "main:right:r9").equals("Window or display layout changed"),
                "movement remains a hard block even if the revision differs");
        Check.that(shot.contains(599, 899) && !shot.contains(600, 899) && !shot.contains(-1, 0), "image bounds");
        Check.that(shot.screenX(300) == 600 && shot.screenY(450) == 900, "coordinate scaling");
    }
}
