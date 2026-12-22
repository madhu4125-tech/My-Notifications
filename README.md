# My Notification (Notification History Vault)

Offline-first native Android application built with Kotlin, Jetpack Compose (Canvas Design), Room, DataStore, and WorkManager.

## How to Build & Download APK via GitHub Releases
1. Create a new repository on GitHub (e.g., `My-Notification`).
2. Extract this ZIP and upload all files/folders to the root of your repository (make sure `.github/workflows/release.yml` is included).
3. Go to **Actions** -> **Build and Publish My Notification Release** -> **Run workflow** (enter tag `v1.0.0`).
4. Once finished, open the **Releases** tab on the right side of your repo and download the APK directly to your Motorola Edge 60 Fusion.

## Phone Setup
1. Install the downloaded APK.
2. Open **My Notification** and tap **Enable** on the banner to grant **Notification Access**.
3. Go to **Settings -> Apps -> My Notification -> App battery usage -> Unrestricted** so Android keeps capturing notifications in the background.
