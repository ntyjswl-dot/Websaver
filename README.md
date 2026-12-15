# WebSaver (Android)

A starter native Android app for saving a currently open webpage as a WebView MHTML archive and reopening it offline.

## Build APK in GitHub Actions

1. Upload the contents of this project to a GitHub repository (the default branch should be `main`).
2. Open the repository's **Actions** tab.
3. Select **Build WebSaver APK**.
4. Press **Run workflow** (or push a commit to `main`).
5. Open the completed workflow run and download the `WebSaver-debug-apk` artifact.
6. Extract the artifact ZIP on your Android phone and install `app-debug.apk`. You may need to allow installation from your browser or file manager.

## What this starter does

- Opens a URL in Android WebView.
- Saves the currently loaded page using Android WebView's `saveWebArchive()` API as an `.mht` archive.
- Lists saved archives and attempts to reopen them in WebView.
- Stores archives in the app's private external files directory.

## Important limitations

MHTML archiving is best-effort, not a guarantee that every website will work fully offline. Pages that rely on server APIs, login sessions, streaming, DRM, live content, service workers, or dynamically fetched resources may be incomplete. Some sites intentionally prevent or limit archiving. Test with simple, publicly accessible pages first.

This is a starter project, not a finished production browser. It does not yet provide a full download queue, per-resource dependency crawler, export/share, or robust archive metadata.
