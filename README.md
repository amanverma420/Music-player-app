# Music Player App 🎵

A premium, modern Android application for playing local music files, designed with **Jetpack Compose**, **Material Design 3**, and integrated with **Google AdMob** for monetization. 

This project demonstrates clean architecture patterns, reactive state-driven UI in Compose, Android's `MediaStore` querying, permission management, and interstitial/banner ad integration.

---

## ✨ Features

- 📂 **Local Music Library**: Queries and lists local audio tracks on your device dynamically using Android's `MediaStore` API.
- 🎶 **Comprehensive Playback Controls**:
  - Play, Pause, Resume, and Stop.
  - Skip forward to the next track or backward to the previous track (or restart the current song if >3s in).
  - Seek through songs interactively using a slider.
- 🔁 **Playback Loop Modes**:
  - `NONE`: Play through the song list once.
  - `ALL`: Loop the entire playlist indefinitely.
  - `ONE`: Repeat the currently playing song in a continuous loop.
- 💳 **AdMob Integration**:
  - **Banner Ad**: Anchored at the bottom of the screen.
  - **Interstitial Ad**: Preloaded and automatically displayed after every 5 song plays to maximize ad views without disrupting user flow.
- 🛡️ **Runtime Permissions**: Fully compatible with Android 13+ (API 33+ `READ_MEDIA_AUDIO`) and older Android versions (`READ_EXTERNAL_STORAGE`) using Google's Accompanist Permissions library.
- 🎨 **Modern Design**: Built entirely using Jetpack Compose and Material 3, featuring glassmorphism elements, custom shape card representations, dynamic progress states, and smooth UI transition feedback.

---

## 🏗️ Architecture & Component Overview

The codebase is structured logically to separate business logic, media players, ads handling, and Compose UI elements:

```mermaid
graph TD
    MA[MainActivity] --> AH[AdHelper]
    MA --> MS[MusicPlayerScreen]
    MS --> ML[MusicLibrary]
    MS --> MPS[MusicPlayerService]
    MS --> PC[PlayerControls]
    MS --> SI[SongItem]
    MS --> BA[BannerAdView]
    MPS --> MP[Android MediaPlayer]
```

### Key Components

- **[MainActivity.kt](file:///app/src/main/java/com/example/musicplayer/MainActivity.kt)**: Entry point of the application. It initializes the Mobile Ads SDK, creates an `AdHelper` instance, and applies the custom Material 3 Theme.
- **[MusicLibrary.kt](file:///app/src/main/java/com/example/musicplayer/MusicLibrary.kt)**: Manages local media querying. It runs an optimized query using `ContentResolver` on the Android `MediaStore` database, filtering for music tracks, retrieving metadata (ID, title, artist, duration), and mapping them into type-safe objects.
- **[MusicPlayerService.kt](file:///app/src/main/java/com/example/musicplayer/MusicPlayerService.kt)**: A robust, lifecycle-aware Kotlin wrapper around Android's low-level `MediaPlayer` APIs. Provides clean play, pause, resume, seek, and loop functionality alongside callbacks for periodic position changes and song completion.
- **[AdHelper.kt](file:///app/src/main/java/com/example/musicplayer/AdHelper.kt)**: Coordinates the Google Mobile Ads SDK logic. Preloads interstitial ads, handles fullscreen callback states (such as ad dismissing or failing), and tracks song play counts (`songPlayCount`) to schedule interstitial popups.
- **[Song.kt](file:///app/src/main/java/com/example/musicplayer/Song.kt)**: Core data structure representing a music track.
- **UI Components (`ui/components/`)**:
  - **[PlayerControls.kt](file:///app/src/main/java/com/example/musicplayer/ui/components/PlayerControls.kt)**: A control panel featuring playback buttons, loop toggle actions, and a state-updating seek slider.
  - **[SongItem.kt](file:///app/src/main/java/com/example/musicplayer/ui/components/SongItem.kt)**: A sleek Card list item representing a song track.
  - **[BannerAdView.kt](file:///app/src/main/java/com/example/musicplayer/ui/components/BannerAdView.kt)**: Interoperability container wrapping Google AdMob's traditional View-based `AdView` into Compose.

---

## 🛠️ Technology Stack

- **Language**: Kotlin 
- **Min SDK**: API 24 (Android 7.0)
- **Target SDK**: API 35 (Android 15)
- **UI Framework**: Jetpack Compose (Material Design 3)
- **Dependency Management**: Gradle Kotlin DSL with Version Catalogs (`libs.versions.toml`)
- **Key Dependencies**:
  - `androidx.compose.material3`: Latest Material Design elements.
  - `com.google.accompanist:accompanist-permissions`: Declarative Android permissions runtime logic.
  - `com.google.android.gms:play-services-ads`: AdMob Ads delivery SDK.

---

## ⚙️ Project Setup & Installation

### Prerequisites

1. **Android Studio**: Android Studio Jellyfish / Ladybug (or newer version) recommended.
2. **JDK**: JDK 17 or JDK 21.
3. **Android Device / Emulator**: Running Android 7.0 or higher. Make sure you upload a few test `.mp3` or other audio files onto the device storage to list them in the application!

### Building and Running

1. **Clone the Repository**:
   ```bash
   git clone https://github.com/amanverma420/Music-player-app.git
   cd Music-player-app
   ```

2. **Open the Project**:
   Open Android Studio and click **Open -> Select the root folder** of the project.

3. **Verify Gradle Configuration**:
   Ensure dependencies are loaded by syncing Gradle. You can do this by selecting **File -> Sync Project with Gradle Files**.

4. **Run via Gradle CLI (Optional)**:
   To build and install the debug app on a connected device via CLI, run:
   ```bash
   ./gradlew installDebug
   ```

---

## 🛡️ Permissions Handling

The application requires storage permissions to fetch music files from the device:

* **Android 13 (API 33) and above**: Requests `Manifest.permission.READ_MEDIA_AUDIO`
* **Android 12 (API 32) and below**: Requests `Manifest.permission.READ_EXTERNAL_STORAGE`

These are managed automatically inside **[MusicPlayerScreen.kt](file:///app/src/main/java/com/example/musicplayer/ui/screens/MusicPlayerScreen.kt)**:

```kotlin
val storagePermission = rememberPermissionState(
    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_AUDIO
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }
)
```

---

## 💰 Monetization (AdMob Config)

The app is preconfigured with official Google **Test Ad Unit IDs** to prevent publisher account flags during development:

- **App ID**: `ca-app-pub-1593599027594266~2060790818` (declared in `AndroidManifest.xml`)
- **Banner Ad ID**: `ca-app-pub-1593599027594266/7031966725`
- **Interstitial Ad ID**: `ca-app-pub-1593599027594266/7857963239`

> [!NOTE]
> For production deployment, remember to replace these IDs in `AndroidManifest.xml` and `AdHelper.kt` with your own unique production keys from the Google AdMob Console.

---

## 📄 License

```text
Copyright 2026 Aman Verma

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

    http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
```
