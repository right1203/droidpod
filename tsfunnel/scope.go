package main

import "strings"

// The two scopes DroidPod knows. Reading covers the screen tree, screenshots,
// app list and notifications; control covers everything that changes
// something on the phone (taps, typing, opening apps and links, replies).
// Control includes reading: an agent cannot act on a screen it cannot see.
const (
	scopeRead    = "phone:read"
	scopeControl = "phone:control"
	scopeFull    = scopeRead + " " + scopeControl
)

// normalizeScope defaults to read-only. offline_access is supported as a
// client hint for refresh; it does not grant any phone capability.
func normalizeScope(raw string) string {
	control := false
	for _, s := range strings.Fields(raw) {
		switch s {
		case scopeRead, "offline_access":
		case scopeControl:
			control = true
		default:
			return ""
		}
	}
	if control {
		return scopeFull
	}
	return scopeRead
}

// Only an explicitly issued, canonical control scope grants control.
func scopeAllowsControl(stored string) bool {
	return stored == scopeFull
}

// scopeSummary says in plain words what a scope lets a client do, for the
// consent page.
func scopeSummary(scope string) string {
	if scopeAllowsControl(scope) {
		return "it can read and control the screen, and read and reply to notifications"
	}
	return "it can read the screen and notifications, but cannot tap, type, open apps or reply"
}
