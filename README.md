# Maatalu

**Your phone, in your language.**

Maatalu is a calm, voice-first **native Android** accessibility application built with **Kotlin** and **Jetpack Compose** to help elderly users and people who struggle with English, small text, typing, or smartphone navigation use their phone independently.

> **No AI & Zero API Keys Required to Build or Launch:** Maatalu uses zero AI services, zero paid APIs, and zero `.env` secrets. Voice input/output relies on native Android `SpeechRecognizer` and `TextToSpeech`, local storage uses Jetpack DataStore and Room SQLite, and Demo Mode works completely offline even without Firebase credentials.

---

## Problem & Solution

Millions of older adults and regional-language speakers own smartphones yet depend on family members to read English messages, interpret app notifications, type replies, or navigate dense settings menus.

Maatalu turns everyday communication into a calm, large-print, voice-guided experience across **6 Indian & global languages**:
- **English**
- **Telugu (`తెలుగు`)**
- **Hindi (`हिन्दी`)**
- **Tamil (`தமிழ்`)**
- **Kannada (`ಕನ್ನಡ`)**
- **Malayalam (`മലയാളം`)**

---

## Implemented Features (Phases 1–7)

1. **Animated Splash & Multilingual Language Onboarding**
   - Calm `M` monogram splash screen followed by 2-step native language and outgoing message language selection.
   - Immediately updates UI labels, buttons, tutorials, legal documents, permission guides, and spoken prompts in the chosen language and persists preferences locally.
2. **Authentication, Mandatory Privacy Consent & Offline Demo Mode**
   - Requires explicit acceptance of both **Privacy Policy** and **Terms & Conditions** checkboxes (with readable & spoken document dialogs) before proceeding.
   - Supports **Continue with Google** via Jetpack Credential Manager (`GetSignInWithGoogleOption`) + Firebase Authentication (no email/password or anonymous auth).
   - Provides a clearly labeled **Continue in Demo Mode (Local Prototype)** option for offline use without a Google account or Firebase setup.
3. **4-Chapter Interactive Voice-Guided Tutorial**
   - Animated demonstrations with spoken narration for *Send a Message*, *Listen to Messages*, *Notifications*, and *Tap and Speak*, plus a persistent **Reduced Motion** accessibility toggle.
4. **Native-Language Permission Onboarding & Live Status Dashboard**
   - Visual step-by-step animated guides and real Android OS checks for **Microphone**, **Speech Recognition**, **Notifications / Notification Access**, **Contacts**, and **Text-to-Speech**, with honest *Granted / Not granted / Available / Unavailable / Requires Android Settings* states and safe skip/fallback paths.
5. **Voice-First Home Screen & Frosted Glass Navigation**
   - Consistent Blue & White visual design with frosted translucent bottom navigation (**Home**, **Messages**, **Alerts**) and a separate circular **Microphone** button.
   - Multilingual rule-based voice commands (*"Send a message"*, *"Send a message to Lakshmi"*, *"Read my latest message"*, *"Read notifications"*, *"Read and speak"*, *"What does this mean?"*, *"Speak slower"*, *"Repeat that"*, *"Go home"*, *"Go back"*, *"Help me"*) with a **Manual Command & Quick-Button Sheet** fallback whenever speech recognition or microphone access is unavailable.
6. **Read & Speak (Phase 7 — Native Android TTS & Rule-Based Commands, No AI)**
   - Dedicated accessible screen to paste, type, or dictate editable text before reading aloud.
   - Native Android `TextToSpeech` playback controls: **Read Aloud**, **Pause**, **Resume**, **Repeat**, **Stop**, and **Clear Text**, with an animated waveform indicator and long-text chunking (`Part X of Y`).
   - Honest device language voice checking across all 6 languages: **never silently switches to an unrelated language voice**; displays missing-voice guidance and selectable installed device voice alternatives.
   - Rule-based voice commands (*"Read this"*, *"Pause"*, *"Resume"*, *"Repeat"*, *"Stop reading"*, *"Clear text"* plus regional equivalents) with visible tap-button fallbacks.
7. **Simulated Send-Message Workflow & History**
   - Step-by-step contact picker, voice/text compose, simulated offline translation preview, audio review, confirmation dialog, duplicate-send guard, expandable simulated conversations, and persisted Room message history.
8. **Demo Incoming Messages & Notification Center**
   - Sample incoming messages with 6-language translations, tone badges, simple explanations, Pause/Resume/Replay/Read Slowly audio controls, and one-tap reply.
   - Categorized demo notifications (**All**, **Messages**, **Calls**, **Other**) with persisted Read/Clear/Restore state and spoken notification-access privacy explainer.
9. **Settings & Crash-Safe Local Persistence**
   - Live language switching, speech speed (**Slow / Normal / Fast**), Reduced Motion toggle, Replay Tutorial, Permission Status & Guide, Privacy/Terms viewer, and Sign Out / Switch Mode.
   - Persisted via Jetpack DataStore (with corruption handler) and Room SQLite.

---

## Technology Stack

- **Platform:** Native Android (`minSdk 24` / Android 7.0 to `targetSdk 36` / Android 16)
- **Language:** Kotlin 2.4.21
- **UI Framework:** Jetpack Compose + Material Design 3
- **Navigation:** Navigation Compose (`androidx.navigation:navigation-compose`)
- **Voice Engine:** Native Android `SpeechRecognizer` & `TextToSpeech` (no AI, no external voice APIs)
- **Authentication:** Firebase Authentication + Jetpack Credential Manager (`GetSignInWithGoogleOption`) + offline Demo Mode
- **Local Persistence:** Jetpack Preferences DataStore + Android Room (SQLite + KSP)
- **Testing:** JUnit 4 + Robolectric 4.16.1 + Kotlin Coroutines Test
- **Containerization:** Multi-stage Docker (`eclipse-temurin:21-jdk-jammy` + Android SDK 36/36.1 + `nginx:1.27-alpine`)

---

## Installation & Local Run Instructions

### Prerequisites
- **Android Studio** (Meerkat / Narwhal or newer) **or** **JDK 17–21** + **Android SDK Platform 36 / 36.1** + **Gradle 9.3.1**
- An Android device or Android Emulator running **Android 7.0 (API 24)+**

### Option A: Android Studio (Recommended)
1. Clone the repository and open the root folder in **Android Studio**.
2. Wait for Gradle Sync to finish (no `.env` or API keys are required).
3. Select a connected Android device or Emulator and click **Run (`app`)**.

### Option B: Command Line (Gradle)
Ensure `ANDROID_SDK_ROOT` is set (with SDK `platforms;android-36.1` and `build-tools;36.0.0`). If `debug.keystore` does not exist yet, restore the included debug keystore:

```bash
base64 -d debug.keystore.base64 > debug.keystore
```

Then build and test:

```bash
# Run all JVM unit tests and Robolectric tests
gradle :app:testDebugUnitTest

# Assemble debug APK
gradle :app:assembleDebug

# Install onto a connected Android device (e.g., Realme / Pixel) or emulator
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

---

## Docker Setup & Commands

Because Maatalu is a native Android app (not a web app), the multi-stage `Dockerfile` and `docker-compose.yml` compile the Android debug APK from source, run the full JVM + Robolectric test suite inside Docker, and launch a local HTTP **Build & Reviewer Portal** serving the compiled APK and HTML test report.

```bash
# Build APK, run automated tests, and start the portal on port 8080
docker compose up --build

# Stop and remove the container
docker compose down
```

Once running, open:
- **Reviewer Portal:** `http://localhost:8080`
- **Download Debug APK:** `http://localhost:8080/maatalu-debug.apk`
- **Automated Test Report:** `http://localhost:8080/test-report/index.html`
- **Healthcheck:** `http://localhost:8080/health`

No `.env` file, API keys, or external containers are required to run Docker.

---

## Configuration Requirements

- **API Keys / `.env`:** None required. `.env.example` contains only a commented template placeholder and is not required to build or run Maatalu.
- **Google Sign-In (Optional):**
  - The repository includes `app/google-services.json` scoped strictly to `com.aistudio.maatalu.kwrxqv` (containing only public Firebase client identifiers, no private server secrets) signed with the repository's debug SHA-1 fingerprint.
  - If you build with a different keystore or remove `app/google-services.json`, `app/build.gradle.kts` (`MissingGoogleServicesStrategy.WARN`) still compiles cleanly; **Continue with Google** will honestly report that Google Sign-In is not configured, and **Demo Mode (Local Prototype)** works offline.
  - To enable Google Sign-In with your own Firebase project, place your own `app/google-services.json` in `app/` and register your signing SHA-1/SHA-256 fingerprint in Firebase Console with the Google Sign-In provider enabled.

---

## Real vs. Simulated vs. Unsupported Functionality

Maatalu is intentionally transparent about what runs natively versus what is simulated in this prototype:

| Feature | Classification | Honest Behavior & Notes |
| --- | --- | --- |
| **Multilingual UI & Onboarding (6 Languages)** | **Real** | Native Compose UI strings & instant switching across English, Telugu, Hindi, Tamil, Kannada, and Malayalam. |
| **Privacy Consent & Local Persistence** | **Real** | Mandatory Privacy Policy & Terms checkboxes persisted in DataStore; sent history persisted in Room SQLite. |
| **Google Sign-In & Demo Mode** | **Real (Google) + Local Demo Mode** | Real Jetpack Credential Manager + Firebase Auth when configured with matching SHA-1 & Google Play Services; honest fallback to Demo Mode otherwise. |
| **Permission Inspection & Runtime Prompts** | **Real** | Real `RECORD_AUDIO`, `POST_NOTIFICATIONS` (API 33+), `READ_CONTACTS` prompts, real `NotificationManagerCompat` checks, and Android Settings intents. Never reports ungranted permissions as granted. |
| **Voice Input (`SpeechRecognizer`)** | **Real (Device-Dependent)** | Native Android `SpeechRecognizer`. On devices/emulators lacking Google Speech Services, shows honest notice and opens manual fallback controls. |
| **Read & Speak (`TextToSpeech` + Rule-Based Commands)** | **Real (Device-Voice-Dependent)** | Native Android `TextToSpeech` with Read Aloud, Pause, Resume, Repeat, Stop, and long-text chunking. Never silently switches to another language when a regional voice pack is not installed. |
| **Outgoing Messages & Translation** | **Simulated (Demo)** | `SimulatedMessagingTransport` & `SimulatedTranslationEngine` run offline locally and save to Room history; **do not** send real SMS or WhatsApp messages. |
| **Contacts, Incoming Messages & Notifications** | **Simulated (Demo)** | Uses built-in localized demo datasets (`DemoContactProvider`, `DemoIncomingMessageProvider`, `DemoNotificationProvider`). Does **not** read live device contacts or live third-party app notifications. |
| **AI / Cloud LLMs / Cloud Voice Synthesis** | **Unsupported (Not Used)** | Intentionally excluded by Stage 2 specification. |

---

## Known Limitations & Physical Device Notes (Realme / Android)

- **Regional TTS Voices:** Hearing Telugu, Hindi, Tamil, Kannada, or Malayalam aloud depends on having the corresponding voice pack installed in **Android Settings → Accessibility / System → Text-to-Speech output → Speech Recognition & Synthesis from Google**. Maatalu detects missing voices honestly and refreshes automatically when you return from Settings.
- **OEM Battery & Background Restrictions (e.g., Realme UI / ColorOS):** Speech recognition and Google Play Services Credential Manager require an active Google account and unblocked Google Speech Services on physical devices.
- **No Live Messaging or Live Notification Listener Service:** Outgoing messages, incoming inbox samples, contacts, and notifications remain in clearly labeled local simulation mode in Stage 2.

---

## Architecture Overview

```text
app/src/main/java/com/example/
├── auth/            # GoogleAuthController (Credential Manager + Firebase Auth)
├── data/            # Jetpack DataStore (PreferencesRepository), Room DB (MaataluDatabase), & demo providers
├── domain/          # Core models (AppLanguage, SpeechSpeed, VoiceCommand, PermissionSnapshot) & interfaces
├── localization/    # 6-language string packs (Phases 1–7), VoiceCommandParser, ReadSpeakCommandParser
├── permissions/     # PermissionStatusChecker (live Android OS capability & permission inspection)
├── viewmodel/       # MaataluViewModel (UI state flows, strict Read & Speak actions, navigation events)
├── voice/           # VoiceController (native SpeechRecognizer + strict/chunked TextToSpeech)
└── ui/
    ├── theme/       # 5-tier Blue & White Material 3 palette, typography, and shapes
    ├── components/  # FloatingGlassBottomNavigation, LargeVoiceMicButton, PermissionAnimatedGuide, fallbacks
    └── screens/     # Splash, Onboarding, AuthConsent, Tutorial, PermissionOnboarding, Home, ReadSpeak,
                     # SendMessage, ListenMessages, Notifications, History, Settings
```
