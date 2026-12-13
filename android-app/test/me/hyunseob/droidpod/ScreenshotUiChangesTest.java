package me.hyunseob.droidpod;

import static me.hyunseob.droidpod.ScreenshotUiChanges.Window.NOT_FOUND;
import static me.hyunseob.droidpod.ScreenshotUiChanges.Window.OTHER;
import static me.hyunseob.droidpod.ScreenshotUiChanges.Window.OWN_OVERLAY;

final class ScreenshotUiChangesTest {
    static void run() {
        ScreenshotUiChanges ui = new ScreenshotUiChanges();
        long start = ui.revision();
        ui.record(12, OWN_OVERLAY, false, false);
        ui.record(12, OWN_OVERLAY, false, false);
        ui.record(12, NOT_FOUND, true, false);
        Check.that(ui.revision() == start, "overlay show, cosmetic events and its confirmed removal do not stale a shot");

        ui.record(12, NOT_FOUND, true, false);
        Check.that(ui.revision() == start + 1, "a previously consumed overlay ID does not exempt another removal");
        ui.record(12, OWN_OVERLAY, false, false);
        ui.record(12, OTHER, false, false);
        ui.record(12, NOT_FOUND, true, false);
        Check.that(ui.revision() == start + 3, "ID reuse invalidates the binding and the old exemption");
        ui.record(42, NOT_FOUND, false, false);
        ui.record(42, OTHER, false, true);
        ui.record(-1, OWN_OVERLAY, false, false);
        Check.that(ui.revision() == start + 6, "ambiguous events, external events and invalid IDs invalidate the shot");
        ui.record(12, OWN_OVERLAY, false, true);
        Check.that(ui.revision() == start + 7, "foreign package never qualifies as DroidPod presentation");

        ui.record(12, OWN_OVERLAY, false, false);
        ui.record(12, NOT_FOUND, false, false);
        Check.that(ui.revision() == start + 8, "ambiguous removal with another window change invalidates the shot");
    }
}
