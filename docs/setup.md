[DroidPod](../README.md) / [Documentation](../README.md#documentation)

# Set up DroidPod

## Quick start

You need an arm64 phone on Android 9 or newer and a free [Tailscale](https://tailscale.com) account.
A spare phone is strongly recommended; see [Security and privacy](security.md).

### 1. Install the APK

> **Upgrading from v0.5.0?** Install v0.6.0 or later for security fixes.

Download `droidpod-<version>.apk` from [Releases](https://github.com/right1203/droidpod/releases) (check it
against `SHA256SUMS.txt`), or [build it yourself](development.md#build-from-source), and install it. Android will ask you
to allow installs from your browser or file manager.

### 2. Allow restricted settings (Android 13+)

Android blocks Accessibility and Notification access for apps installed outside the Play Store until you
lift the restriction by hand:

1. Open DroidPod and tap **Open App Info** in the setup prompt (or long-press the app icon → **App info**).
2. Open the **⋮** menu in the top right and choose **Allow restricted settings**, then confirm with your PIN.

If the menu entry is missing, try to switch on DroidPod under Accessibility once, dismiss the
"Restricted setting" dialog, and look again. The entry only appears after Android has blocked you once.

### 3. Grant the permissions

The first-run setup flow walks through five checks one step at a time and moves to **Home** automatically once all five are ready (re-accessible anytime under **Settings → System checks**):

| Step | Why DroidPod needs it |
| --- | --- |
| **Notifications** | Shows the status notification that keeps the server alive |
| **Accessibility service** | Reads the screen and performs taps, typing and scrolling |
| **Notification access** | Reads notifications and sends inline replies |
| **Battery optimization** | Stops Android from freezing the server in the background |
| **Tailscale (Tailnet only)** | Puts the phone online privately (next step) |

### 4. Join your tailnet and enable HTTPS

Tap **Open Tailscale Login** to add DroidPod’s embedded node to your tailnet. In the
[Tailscale admin console](https://login.tailscale.com/admin), enable **DNS → MagicDNS**
and **DNS → HTTPS Certificates**. Do not enable Funnel. Confirm your policy only permits
the intended clients to reach the phone’s TCP port 443. Wait for **LIVE** and copy the app’s MCP URL.

### 5. Pair a client from a tailnet device

Use a local MCP client, for example one running on a Mac signed into the same tailnet.
Check that the host part of the phone’s URL is reachable from the computer that actually
runs the MCP connection. Add the exact `https://…ts.net/mcp` URL as a Streamable HTTP
server. A cloud-hosted connector that cannot join or route into the tailnet will not work,
even if the browser you use to approve consent is on the tailnet.

The client opens DroidPod's consent page in your browser. Type the **6-digit pairing code** shown in the
app and tap **Approve and connect**. No separate DroidPod account or password is needed.

#### Connecting without a localhost callback (v0.7.0+)

If Dots, Pickle or another agent shows a blocked localhost page, ask it to call `phone_status` first.
If that works, keep the connection. Otherwise, an agent that can make authenticated HTTP requests
and retain credentials can follow the [Device Flow instructions](agent-setup.md#device-flow-for-direct-http-clients-rfc-8628).
A built-in connector must implement this grant to use it.

Open the verification link on the same HTTPS host as the phone’s MCP URL. Match the request code
(e.g. `ABCD-EFGH-JKLM`) against the one your agent shows. Review the permissions and enter the
**six-digit phone code** only on that page. Decline unexpected requests. Return to the agent after
approval. It checks for a token every five seconds and has ten minutes to finish. No local callback
is needed. Device Flow defaults to read-only. To allow taps or replies, explicitly request
`phone:control` when pairing and review the new permissions.

### 6. Verify the connection

After pairing, tap **Copy first prompt** and paste it into the paired agent. It asks the agent
to call `phone_status` and suggest three tasks. The agent can wake the display on supported
devices, but you must unlock a locked phone yourself. With control access, unlock the phone and ask
*"Open Calculator on my phone, calculate 123 × 456 and read back the result."* Expect **56,088**.

## Tailnet Only

The fork has no public listener or network-mode switch. On startup it clears any persisted
Funnel permission before opening private HTTPS. The HTTPS hostname can still appear in public
Certificate Transparency logs. Tailscale node authorization is independent of DroidPod OAuth:
the default is `phone:read`, with separate consent for `phone:control`.
Access tokens last 24 hours. A successful refresh rotates the token and starts a new 90-day
inactivity window; there is no fixed seven-day re-pairing deadline. Revoke access from the
phone when a client is no longer needed.

## Tested on

| | |
| --- | --- |
| **Device** | POCO X3 Pro |
| **OS** | Android 17 (API 37), AOSP-based crDroid |
| **How** | Every tool and protection exercised over the public Funnel endpoint with a scripted OAuth 2.0 + MCP client; both network modes switched back and forth; webhook deliveries received and signature-checked on another tailnet device |

That is the only configuration verified so far. Things to expect elsewhere:

- **Battery managers.** MIUI / HyperOS, One UI, ColorOS and others kill background apps far more
  aggressively than AOSP. Besides the in-app battery step you may need the vendor's own switches
  (autostart, "no restrictions", locking the app in recents). [dontkillmyapp.com](https://dontkillmyapp.com)
  lists them per manufacturer.
- **Waking the screen** from a background service works on the tested ROM; some devices refuse it, in
  which case tools answer `wake_failed`.
- **arm64 only.** There is no x86 or 32-bit build, so most emulators will not run it.
- **Older Android.** The minimum is Android 9; screenshots need Android 11, and reading a field's IME action
  needs Android 13. Versions below 17 are untested.

Reports from other devices, good or bad, are very welcome.

## Known limitations

- A field whose input type is `VISIBLE_PASSWORD` is masked too, which also hides a few non-secret fields
  that use it to disable autocorrect.
- `last_actions`, `operation_id` results and the 60 s duplicate guard live in memory and reset when the app
  process restarts.
- Client registration is open (as dynamic registration requires). At most 50 registrations that never
  completed pairing are kept; beyond that the oldest are dropped, so a client that registered long ago
  without pairing may have to register again. Paired clients are never dropped, and only they count as
  connected.
- Webhook deliveries are not retried, and the last-delivery status line is not kept across app restarts.
- Sensitive App Guard works by package name. It does not recognize a bank's website in a browser.
