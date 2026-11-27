# Multi-Account Login Implementation Plan with Firebase & Isolated Local Databases

Implement a complete authentication and multi-account storage architecture for the MediAssist app using Firebase Auth (Email/Password, Phone Login, Google Sign-In) and fully isolated, durable account-scoped Room databases.

## User Review Required

> [!IMPORTANT]
> **Firebase Project Setup:** You will need a `google-services.json` file from your Firebase Console placed in the `app/` directory of the project, with Authentication enabled for **Email/Password**, **Phone Number**, and **Google Sign-In**.

> [!IMPORTANT]
> **Google Sign-In SHA-1:** For Google Sign-In to work on real devices or debug builds, ensure your debug/release SHA-1 fingerprint is registered in your Firebase Console project settings.

## Open Questions

- None. The architecture cleanly separates authentication state from account-scoped local data repositories (`medassist_${uid}.db`).

## Proposed Changes

### Authentication & Session Management

#### [NEW] [AuthManager.kt](file:///C:/Users/aparn/AndroidStudioProjects/MediReminder1/app/src/main/java/com/medassist/AuthManager.kt)
- Manages Firebase Auth instances, Google Sign-In client integration, Email/Password sign-in/up/forgot password, and Phone login flows.
- Manages local persistence of logged-in accounts list for fast multi-account switching.

#### [NEW] [LoginScreen.kt](file:///C:/Users/aparn/AndroidStudioProjects/MediReminder1/app/src/main/java/com/medassist/LoginScreen.kt)
- Implements the UI matching the provided Welcome Back design (Email, Password, Login button, Use Phone Login, Sign in with Google, Forgot Password, Sign Up toggle).

### Data Isolation & Persistence

#### [NEW] [AccountRepository.kt](file:///C:/Users/aparn/AndroidStudioProjects/MediReminder1/app/src/main/java/com/medassist/AccountRepository.kt)
- Manages account-scoped SQLite database instances via Room (`medassist_${uid}.db`) ensuring strict data isolation, consistency, and durability per user account.

#### [MODIFY] [MainActivity.kt](file:///C:/Users/aparn/AndroidStudioProjects/MediReminder1/app/src/main/java/com/medassist/MainActivity.kt)
- Wire up authentication state checks on startup: if not logged in, show `LoginScreen`; if logged in, load the active user's isolated data repository and display the main app dashboard with multi-account switching support.

## Verification Plan

### Automated Tests
- Build project via `./gradlew assembleDebug` to verify compilation and syntax correctness of Firebase SDK integration and Room database builders.

### Manual Verification
- Deploy app to an emulator or physical device.
- Test Email/Password sign up and login.
- Test switching between multiple accounts and verifying that medicine lists and reminder histories remain strictly isolated per account.
