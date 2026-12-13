# Connect an Android phone to DroidPod

Guide the user one step at a time. Ask which client they are using and where they stopped only if unclear. Skip completed steps. If `phone_status` is available, call it first. A successful response means the phone is already connected, even if the browser showed a blocked callback.

Never ask for the six-digit pairing code, credentials, or a screenshot of the pairing screen. The user enters the code privately on the DroidPod consent page after checking that its HTTPS origin matches the phone’s MCP URL and reviewing the permissions.

## Get the phone online

1. On a spare arm64 phone running Android 9 or newer, open the [fork releases](https://github.com/right1203/droidpod/releases) and install the APK.
2. Follow the in-app checks for notifications, Accessibility, notification access and battery optimization. If Android blocks a permission, see [restricted settings](setup.md#2-allow-restricted-settings-android-13).
3. Sign in to Tailscale, enable MagicDNS and HTTPS certificates, and wait for **LIVE**. Never enable Public Funnel for this fork.

## Connect the client

1. Use the MCP URL from the phone. If the user only has the **Device** and **Tailnet** labels, build `https://<device>.<tailnet>.ts.net/mcp` and have them verify it against the app, preserving suffixes like `-1`.
2. Use a Streamable HTTP client with OAuth PKCE S256 that runs on a device allowed to reach the tailnet. A cloud connector outside the tailnet cannot connect. See [client setup](setup.md#5-pair-a-client-from-a-tailnet-device).
3. If handling OAuth directly without a working browser callback, use Device Flow below. If you cannot store tokens privately or call MCP, use a compatible connector instead. Do not ask the user to paste tokens into chat.

## Device Flow for direct HTTP clients (RFC 8628)

Use this only if you can make HTTPS requests, keep credentials private across calls, and use the resulting bearer token with MCP. Do not create a localhost listener. Keep device codes, tokens and secrets out of chat, logs and command output.

1. From the confirmed MCP URL, remove only the trailing `/mcp`. GET `/.well-known/oauth-authorization-server` on that origin. Require the same HTTPS origin for the issuer and endpoints. If `device_authorization_endpoint` is absent, use a native PKCE connector or suggest updating DroidPod.
2. POST JSON to `registration_endpoint` with your actual client name, for example
   ```json
   {"client_name":"Dots","grant_types":["urn:ietf:params:oauth:grant-type:device_code","refresh_token"],"token_endpoint_auth_method":"none"}
   ```
3. POST form-encoded `client_id` and `scope=phone:read` to `device_authorization_endpoint`. Request `phone:control` only if the user wants actions. Show the user the returned `user_code` and same-origin `verification_uri_complete`. Ask them to compare the request code and permissions, then enter the separate six-digit phone code privately. They can also open `verification_uri` and type the request code.
4. Wait `interval` seconds before each form POST to `token_endpoint` with `client_id`, `device_code` and `grant_type=urn:ietf:params:oauth:grant-type:device_code`. Continue on `authorization_pending`. On `slow_down`, add five seconds to all subsequent waits. Stop on other errors or at `expires_in`. Never restart a declined request automatically.
5. Use `Authorization: Bearer <access_token>` only with the confirmed MCP endpoint. Initialize the MCP session and call `phone_status` via `tools/call`. Approval alone does not prove connectivity. If a previous callback showed a blocked page, check the existing connection before starting another pairing.

## Verify the connection

Call `phone_status` and report any issues. If the connector is only available in a new chat, have the user run that check there. A locked phone can still be connected. Ask the user to unlock it locally only for screen control.

If the user wants a control test and granted control, open Calculator, compute 123 × 456 and check that the display shows 56,088. The optional [DroidPod skill](../SKILL.md) covers everyday tasks after pairing.
