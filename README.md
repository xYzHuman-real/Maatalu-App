# Maatalu

**Your phone, in your language.**

Maatalu is a calm, voice-first Android accessibility application built with **Kotlin** and **Jetpack Compose** to help elderly users and people who struggle with English, reading small text, typing, or navigating smartphones use their phone independently.

> **Zero API Keys Required:** Maatalu runs completely offline out of the box using native Android `SpeechRecognizer`, `TextToSpeech`, Jetpack DataStore, and Room Database. No backend credentials, paid services, or `.env` secrets are required to build or launch.

---

## Problem Maatalu Solves

Millions of older adults and regional-language speakers own smartphones yet rely on family members to read English messages, understand app notifications, or type replies. Small text, cluttered layouts, English-only alerts, and complex navigation create daily friction and anxiety.

Maatalu transforms everyday phone communication into a calm, spoken, native-language experience across **6 languages**:
- **English**
- **Telugu (`తెలుగు`)**
- **Hindi (`हिन्दी`)**
- **Tamil (`தமிழ்`)**
- **Kannada (`ಕನ್ನಡ`)**
- **Malayalam (`മലയാളം`)**

---

## Key Features

- **Animated Splash & Multilingual Onboarding**
  - Calm monogram splash screen (`M` + tagline) followed by 2-step native and outgoing language selection.
  - Selecting a language immediately translates all labels, buttons, tutorials, dialogs, and spoken voice guidance and persists preferences locally.
- **Voice-First Home Screen & Frosted Glass Navigation**
  - Cohesive premium **Blue & White** visual identity with crisp white content surfaces, layered icy-blue backgrounds, soft sky-blue voice stages, medium-blue interactive controls, and deep navy typography.
  - Floating translucent white/blue frosted glass bottom navigation capsule (**Home**, **Messages**, **Alerts**) paired with a separate elevated circular **Microphone** button.
  - Supports natural multilingual voice commands (*"Send a message"*, *"Send a message to Lakshmi"*, *"Read my latest message"*, *"Read notifications"*, *"What does this mean?"*, *"Speak slower"*, *"Repeat that"*, *"Go home"*, *"Go back"*, *"Help me"*) with a large accessible **Manual Command & Quick-Button Sheet** fallback whenever speech recognition or microphone permission is unavailable.
- **Complete Simulated Send-Message Workflow**
  - Step-by-step flow: **Select Contact → Speak or Type → Transcribe → Translate → Listen to Original & Translation → Edit / Re-record → Confirm Dialog → Simulated Send → Saved to History**.
  - Includes **Recently Messaged (Demo)** contacts, expandable **Simulated Conversations** per contact with audio replay, preserved drafts, validation states, and double-tap duplicate-send protection.
- **Incoming Message Intelligence**
  - Sample incoming messages translated into the user's native language with **Tone & Context** badges, calm **Simple Explanation** cards, **Pause / Resume / Replay / Read Slowly** TTS controls, a context-aware voice helper card, and one-tap **Reply to sender**.
- **Demo Notification Center**
  - Categorized alerts (**All**, **Messages**, **Calls**, **Other**) with persisted **New / Read** badges, **Mark all read**, **Clear read**, **Restore Demo Alerts**, spoken playback controls, and an interactive **About Notification Access** privacy explainer with spoken narration.
- **4-Chapter Interactive Voice-Guided Tutorial**
  - Animated, interactive phone demonstrations with layered 3D parallax depth and spoken narration for *Send a Message*, *Listen to Messages*, *Notifications*, and *Tap and Speak*, plus a persistent **Reduced Motion** accessibility toggle.
- **Crash-Safe Local Persistence & Settings**
  - Persists native/outgoing languages, speech speed (**Slow / Normal / Fast**), reduced motion, tutorial status, notification read/cleared state, incoming message read state, recent demo contacts (**Jetpack DataStore** with automatic file-corruption recovery), and sent message history (**Room Database**).

---

## Technology Stack

- **Language:** Kotlin 2.4.21
- **UI Framework:** Jetpack Compose + Material Design 3
- **Navigation:** Navigation Compose (`androidx.navigation:navigation-compose`)
- **Voice Engine:** Native Android `SpeechRecognizer` & `TextToSpeech` (no external API keys)
- **Persistence:** Jetpack Preferences DataStore + Android Room (SQLite + KSP)
- **Testing:** JUnit 4 + Robolectric 4.16.1 + Kotlin Coroutines Test
- **Containerization:** Multi-stage Docker (`eclipse-temurin:21-jdk-jammy` + Android SDK 36 + `nginx:1.27-alpine`)

---

## Prerequisites

### For Local Android Development
- **Android Studio** (Meerkat / Narwhal or newer) **or** **JDK 17–21** + **Android SDK Platform 36** + **Gradle 9.3.1**
- An Android device or Android Emulator running **Android 7.0 (API 24) or higher**

### For Docker Launch
- **Docker** and **Docker Compose** (Docker Desktop on macOS/Windows or Docker Engine on Linux)

No API keys, Firebase accounts, or `.env` files are required for either setup.

---

## Docker Setup (One-Command Launch)

Because Maatalu is a native Android application, the included multi-stage Docker setup compiles the Android debug APK from source, runs the automated JVM + Robolectric test suite inside the container, and launches a local **Maatalu Build & Reviewer Portal** over HTTP.

1. Clone or download this repository and open a terminal in the project root.
2. Run:
   ```bash
   docker compose up --build
   ```
3. Once started, open your browser to:
   - **Reviewer Portal:** `http://localhost:8080`
   - **Direct Debug APK Download:** `http://localhost:8080/maatalu-debug.apk`
   - **Automated Gradle & Robolectric Test Report:** `http://localhost:8080/test-report/index.html`
   - **Container Healthcheck:** `http://localhost:8080/health`
4. Install the downloaded APK on any Android device or emulator:
   ```bash
   adb install -r maatalu-debug.apk
   ```
5. To stop the container:
   ```bash
   docker compose down
   ```

---

## Local Setup & Run Commands

### Option A: Android Studio (Recommended for Interactive Preview)
1. Open the project folder in **Android Studio**.
2. Wait for Gradle Sync to complete (no API keys or `.env` configuration needed).
3. Select an Android Emulator or connected Android device (API 24+).
4. Click **Run (`app`)**.

### Option B: Command Line (Gradle)
Ensure `ANDROID_SDK_ROOT` points to your Android SDK installation (with SDK 36) and `debug.keystore` is present (if missing, restore it from the committed base64 debug keystore: `base64 -d debug.keystore.base64 > debug.keystore`):

```bash
# Build the debug APK
gradle :app:assembleDebug

# Run all JVM unit tests and Robolectric Android tests
gradle :app:testDebugUnitTest

# Install on a connected Android device or running emulator
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

---

## Prototype Limitations & Simulated Functionality

Maatalu is intentionally transparent about what is simulated in this prototype so judges and users are never misled:

| Capability | Current Prototype Implementation | Future Production Integration |
| --- | --- | --- |
| **Outgoing Messages** | `SimulatedMessagingTransport` (clearly labeled *Prototype Simulation*; saves locally to Room history; does **not** send real WhatsApp or SMS messages) | Verified WhatsApp / SMS intent or messaging bridge |
| **Translation** | `SimulatedTranslationEngine` (offline multilingual phrase dictionary + keyword guidance across all 6 languages) | On-device ML Kit Translation or cloud translation service |
| **Contacts** | `DemoContactProvider` (5 localized sample family/doctor demo contacts; never reads real phone contacts) | Android `ContactsContract` (`READ_CONTACTS`) |
| **Incoming Messages** | `DemoIncomingMessageProvider` (predefined sample messages with 6-language translations & simple explanations) | Live message bridge / notification listener |
| **Notifications** | `DemoNotificationProvider` (demo alerts with persisted Read/Clear/Restore state & interactive access explainer) | Android `NotificationListenerService` |
| **Voice I/O** | Real native Android `SpeechRecognizer` & `TextToSpeech` (automatically falls back to the Manual Command Sheet & text input on devices/emulators without speech services) | Enhanced offline regional speech packs |

---

## Architecture Overview

```text
app/src/main/java/com/example/
├── domain/          # Core models (AppLanguage, SpeechSpeed, VoiceCommand) & swappable provider interfaces
├── localization/    # Complete 6-language string packs (Phases 1–3) & multilingual VoiceCommandParser
├── data/            # Jetpack DataStore (PreferencesRepository), Room DB (MaataluDatabase), & demo providers
├── voice/           # Native Android VoiceController (SpeechRecognizer + segmented Pause/Resume TTS)
├── viewmodel/       # MaataluViewModel managing UI state flows, navigation events, and duplicate-action guards
└── ui/
    ├── theme/       # 5-tier Blue & White Material 3 palette, typography, and shapes
    ├── components/  # FloatingGlassBottomNavigation, LargeVoiceMicButton, AudioControlStrip, fallback sheet
    └── screens/     # Splash, Onboarding, Home, SendMessage, ListenMessages, Notifications, History, Settings, Tutorial
```
