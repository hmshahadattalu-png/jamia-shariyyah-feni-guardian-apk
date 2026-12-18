# Shariyyah — Guardian App

Official Android download page for Jamia Shariyyah Feni's Guardian App.

- The installed app name is **Shariyyah**.
- Its launcher icon uses the madrasa logo.
- It opens the existing hosted Guardian App, so online website/CMS updates appear without reinstalling this wrapper.
- The original Guardian App source repository remains private.

## Download

Open the [Releases page](../../releases/latest) on an Android phone and download **Shariyyah-Guardian.apk**. If Android blocks installation, use Chrome to open the hosted Guardian App and choose **⋮ → Install app / Add to Home screen**.

## Release signing

Every APK update must use the same Android signing key. The build workflow expects these repository Actions secrets:

- `ANDROID_KEYSTORE_BASE64`
- `ANDROID_KEYSTORE_PASSWORD`
- `ANDROID_KEY_ALIAS`
- `ANDROID_KEY_PASSWORD`

Never commit the signing key or passwords to this public repository. The release workflow fails if the signing secrets are missing, so it cannot publish an unsigned APK that won't update over an existing signed install.
