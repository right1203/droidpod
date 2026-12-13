package me.hyunseob.droidpod;

import java.util.concurrent.atomic.AtomicLong;

/** The screenshot guard treats ambiguous UI events as changes, never as presentation noise. */
final class ScreenshotUiChanges {
    private final AtomicLong revision = new AtomicLong();
    // Only the accessibility event thread reads or writes this ID. A currently
    // visible non-overlay window always wins over a previously remembered ID.
    private int overlayWindowId = -1;

    long revision() { return revision.get(); }

    enum Window { OWN_OVERLAY, OTHER, NOT_FOUND }

    void record(int windowId, Window identity, boolean onlyRemoved, boolean foreignPackage) {
        if (windowId >= 0 && !foreignPackage && identity == Window.OWN_OVERLAY) {
            overlayWindowId = onlyRemoved ? -1 : windowId;
            return;
        }
        if (windowId >= 0 && windowId == overlayWindowId) {
            if (!foreignPackage && onlyRemoved && identity == Window.NOT_FOUND) {
                overlayWindowId = -1;
                return;
            }
            // An ID can be reassigned. Don't let an old observation mask later events.
            overlayWindowId = -1;
        }
        revision.incrementAndGet();
    }
}
