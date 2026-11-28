# 💊 MedAssist — AI-Powered Smart Medication & Caregiver Assistant

[![Android](https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose%20%2F%20Material%203-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![ML Kit](https://img.shields.io/badge/AI-Google%20ML%20Kit%20OCR-FF6F00?style=for-the-badge&logo=google&logoColor=white)](https://developers.google.com/ml-kit)
[![Firebase](https://img.shields.io/badge/Backend-Firebase%20Firestore%20%26%20FCM-FFCA28?style=for-the-badge&logo=firebase&logoColor=black)](https://firebase.google.com/)

**MedAssist** is a modern, native Android application designed to simplify prescription management, improve medication adherence, and bridge the gap between patients and caregivers. Built with **Kotlin**, **Jetpack Compose (Material 3)**, **Google ML Kit OCR**, and **Gemini AI**, MedAssist turns paper prescriptions into automated reminders, provides AI-driven pharmacotherapy information, and allows caregivers to monitor patient dose adherence in real time.

---

## 🌟 Key Features

### 📷 1. AI OCR Prescription & Label Scanner
* **OCR Text Recognition**: Capture physical prescriptions or medicine container labels using the camera or gallery.
* **Smart Prescription NLP Parser**: Automatically extracts medicine name, dosage strength (e.g., *650 mg*, *500 mg*), formulation (Pills, Syrup, Drops, Inhaler, Injection, Powder), meal instructions (*Before food*, *After food*, *With food*), and dosing frequency.
* **Multi-Medicine Candidate Selection**: Select and save multiple prescribed drugs simultaneously from a single scanned sheet.

### 🤖 2. MedAssist AI Pharmacotherapy Assistant
* **Personalized AI Guidance**: Powered by the Gemini Flash API with offline clinical knowledge fallbacks and OpenFDA/RxNorm database lookup.
* **Drug Information**: Ask questions regarding medication uses, mechanism of action, side effects, food/drug interactions, and missed-dose instructions.
* **Quick Ask Chips**: One-tap quick prompts for all active saved prescriptions.

### 👥 3. Patient & Caregiver Dual-Role Monitoring
* **Patient Mode**: Personalized scheduling, spoken alarms, stock tracking, and refill alerts.
* **Caregiver Mode**: Link with patients via unique shareable pairing codes to monitor real-time adherence stats, receive skipped-dose alerts, trigger direct phone/SMS contact, or export adherence reports.

### 🔔 4. Voice Reminders & Full-Screen Alarms
* **Text-To-Speech (TTS) Voice Alerts**: Speaks medication details out loud (*"Time to take 1 Dolo 650mg after food"*).
* **Full-Screen Lock Screen Alarm**: High-priority alarm screen bypassing lock screens for critical doses, featuring snooze options and one-tap dose completion.
* **Exact Alarms**: Precision background scheduling powered by Android `AlarmManager` and exact alarm permissions.

### 📊 5. 7-Day Adherence Analytics & Health Journal
* **Adherence Score**: Real-time weekly percentage completion rating with progress bars and daily timeline chips.
* **Interactive History Cards**: Expandable daily breakdowns displaying specific medicine names taken, skipped, or pending.
* **Smart Health Insights**: Clinical feedback based on weekly adherence performance.

### 📦 6. Live Stock Inventory & Refill Forecasts
* **Inventory Deduction**: Automatically decrements pill counts as doses are marked taken.
* **Low Stock Alerts**: Early warnings and refill forecasts when inventory drops below threshold limits.

### 🎨 7. Modern Jetpack Compose Material 3 Design
* **Smooth Light/Dark Theme Transition**: Real-time theme toggling with smooth color scheme crossfading (`animateColorScheme`).
* **Multilingual Support**: Available in English, Hindi (हिंदी), and Punjabi (ਪੰਜਾਬੀ).

---

## 🛠️ Tech Stack & Architecture

* **Language**: Kotlin 2.2.10
* **UI Framework**: Jetpack Compose + Material 3
* **Build System**: Android Gradle Plugin (AGP) / Gradle 8.13
* **AI & Machine Learning**: 
  * Google ML Kit Text Recognition (`play-services-mlkit-text-recognition`)
  * Google Gemini API (`generativelanguage.googleapis.com`)
* **Backend & Cloud Sync**:
  * Cloud Firestore (`firebase-firestore-ktx`)
  * Firebase Authentication (`firebase-auth-ktx`)
  * Firebase Cloud Messaging (`firebase-messaging-ktx`)
* **Data Storage**: Encrypted SharedPreferences / DataStore + Gson Serialization
* **Device APIs**: CameraX / Activity Result Contracts, AlarmManager, TextToSpeech (TTS), FileProvider

---

## 🚀 Getting Started

### Prerequisites
* **Android Studio**: Ladybug or newer
* **JDK**: Version 17
* **Minimum SDK**: API 24 (Android 7.0)
* **Target SDK**: API 35 / 37 (Android 15+)

### Setup Instructions

1. **Clone the Repository**:
   ```bash
   git clone https://github.com/your-username/MedAssist.git
   cd MedAssist/android
   ```

2. **Configure API Keys**:
   Add your Google Gemini API key to `local.properties` in the root project directory:
   ```properties
   GEMINI_API_KEY=your_gemini_api_key_here
   ```

3. **Firebase Configuration** *(Optional for Cloud Sync)*:
   Place your project's `google-services.json` file inside the `app/` directory:
   ```text
   app/google-services.json
   ```

4. **Build & Run**:
   Open the project in **Android Studio**, let Gradle sync dependencies, and press **Run (Shift + F10)** on an emulator or connected device.

---

## 📁 Project Structure

```text
com.medassist
├── MainActivity.kt               # Main Activity, Root Navigation & TopBar Header
├── Medicine.kt                   # Medicine Data Models & Enums (MedForm, FrequencyType)
├── DataManager.kt                # Local Persistence & Inventory Storage
├── AuthManager.kt                # Firebase Authentication & Multi-Account Session Manager
├── FirestoreSyncManager.kt       # Real-Time Firestore Cloud Database Sync
├── OcrTextRecognizer.kt          # Google ML Kit OCR Engine
├── PrescriptionNlpProcessor.kt   # NLP Parsing Rules for Dosage & Frequency
├── GeminiVisionApiClient.kt     # Multimodal Prescription Analysis Client
├── MedicineChatService.kt        # Gemini AI Assistant & Clinical Knowledge Base
├── VoiceReminderManager.kt       # Android TTS Spoken Reminder Engine
├── AlarmScheduler.kt             # Exact AlarmManager Scheduler
├── AlarmReceiver.kt              # BroadcastReceiver for Scheduled Doses & Boot Completion
├── AlarmActivity.kt              # Full-Screen High-Priority Lockscreen Alarm Overlay
├── CaregiverAlertManager.kt      # SMS & FCM Missed-Dose Notification Manager
├── MedicineForm.kt               # Add / Edit Prescription Form & Camera/Gallery Scanner
├── MedicineListScreen.kt         # Prescription Inventory & Stock Management List
├── HistoryScreen.kt              # 7-Day Adherence Analytics & Daily Journal
├── MedicineChatScreen.kt         # MedAssist AI Interactive Pharmacotherapy Chat
├── ProfileScreen.kt              # User Profile & Emergency Contact Setup
├── SettingsScreen.kt             # Regional Language & Preference Controls
└── ui/theme/                     # Material 3 Color Schemes, Typography & Shapes
```

---

## ⚠️ Safety Disclaimer

MedAssist is an educational tool and reminder assistant. AI extraction and chat responses are for informational purposes only and should never replace professional medical advice, diagnosis, or treatment. Always verify medicine details against your official doctor prescription before taking or scheduling medications.

---

## 📄 License

Distributed under the MIT License. See `LICENSE` for more information.
