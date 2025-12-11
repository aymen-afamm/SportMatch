# MatchingSport - Android Sports Matching App

## Project Overview

MatchingSport is a comprehensive Android mobile application built with Kotlin that enables sports enthusiasts to discover matches and connect with others who share their sports interests. It's structured like a Tinder-style swipe interface but focused specifically on connecting people through sports activities.

**Status**: Phase 1 (Authentication & Foundation) - COMPLETE

## Architecture & Technology Stack

### Architecture Pattern
- **MVVM (Model-View-ViewModel)**: Clean separation of concerns with ViewModels managing UI state
- **Repository Pattern**: Data layer abstracts Firebase and Room operations
- **Dependency Injection**: Hilt for compile-time safe dependency management
- **Offline-First**: Room database for local caching with sync capabilities

### Core Technologies
- **Language**: Kotlin 2.0.21
- **Target Android**: API 26 (8.0) - 36 (14.0)
- **UI Framework**: Material Design 3 with AndroidX
- **Async Operations**: Kotlin Coroutines + Flow for reactive streams
- **State Management**: LiveData + Flow for UI reactivity
- **Navigation**: Navigation Component for fragment-based navigation

### Database & Storage
- **Local Database**: Room (SQLite) for offline caching
- **Cloud Database**: Firebase Firestore for real-time data sync
- **File Storage**: Firebase Storage for profile photos and chat images
- **Authentication**: Firebase Authentication (Email/Password + Google Sign-In ready)

### Background Services
- **Push Notifications**: Firebase Cloud Messaging (FCM)
- **Async Tasks**: Kotlin Coroutines in ViewModels
- **Offline Sync**: WorkManager for reliable background message syncing

### Image Handling
- **Library**: Coil for image loading and caching
- **Compression**: Built-in utilities for efficient image storage

## Project Structure

```
app/src/main/
├── java/com/example/matchingsport/
│   ├── data/
│   │   ├── models/              # Domain models
│   │   │   ├── User.kt
│   │   │   ├── Match.kt
│   │   │   ├── Message.kt
│   │   │   ├── UserLike.kt
│   │   │   └── AuthState.kt
│   │   ├── local/               # Room database & entities
│   │   │   ├── AppDatabase.kt
│   │   │   ├── entity/
│   │   │   │   ├── UserEntity.kt
│   │   │   │   ├── MatchEntity.kt
│   │   │   │   ├── MessageEntity.kt
│   │   │   │   └── UserLikeEntity.kt
│   │   │   └── dao/
│   │   │       ├── UserDao.kt
│   │   │       ├── MatchDao.kt
│   │   │       ├── MessageDao.kt
│   │   │       └── UserLikeDao.kt
│   │   └── repositories/        # Data access layer
│   │       └── AuthRepository.kt
│   ├── ui/
│   │   ├── fragments/           # UI screens
│   │   │   ├── SplashFragment.kt
│   │   │   ├── LoginFragment.kt
│   │   │   ├── SignUpFragment.kt
│   │   │   ├── AgeVerificationFragment.kt (Phase 2)
│   │   │   ├── PhotoUploadFragment.kt (Phase 2)
│   │   │   ├── DiscoveryFragment.kt (Phase 3)
│   │   │   ├── MatchesFragment.kt (Phase 4)
│   │   │   ├── ChatFragment.kt (Phase 5)
│   │   │   ├── ProfileFragment.kt (Phase 2)
│   │   │   └── SettingsFragment.kt (Phase 6)
│   │   └── viewmodels/          # MVVM ViewModels
│   │       └── AuthViewModel.kt
│   ├── di/                      # Hilt dependency injection
│   │   ├── FirebaseModule.kt
│   │   ├── DatabaseModule.kt
│   │   └── RepositoryModule.kt
│   ├── utils/                   # Utility classes
│   │   ├── Constants.kt
│   │   ├── ValidationUtil.kt
│   │   └── SessionManager.kt
│   ├── services/                # Background services (Phase 5-6)
│   └── MyApplication.kt         # Application class with Hilt
├── res/
│   ├── layout/
│   │   ├── activity_main.xml
│   │   ├── fragment_splash.xml
│   │   ├── fragment_login.xml
│   │   ├── fragment_signup.xml
│   │   └── [other fragments...]
│   ├── navigation/
│   │   └── nav_graph.xml       # Navigation routes
│   ├── values/
│   │   ├── strings.xml         # UI text
│   │   ├── colors.xml          # Material Design 3 colors
│   │   └── themes.xml          # Material Design 3 theme
│   └── [other resources...]
└── AndroidManifest.xml

build.gradle.kts                # App-level build config
gradle/libs.versions.toml       # Centralized dependency versions
```

## Phase 1: Authentication & Foundation - Implementation Details

### Completed Components

#### 1. **Data Models** (`data/models/`)
- `User.kt`: Complete user profile with location, preferences, and verification flags
- `Match.kt`: Represents mutual likes between users
- `Message.kt`: Chat messages with read/sync status
- `UserLike.kt`: Swipe actions (like/pass/super-like)
- `AuthState.kt`: Sealed class for authentication state management

#### 2. **Room Database** (`data/local/`)
- **AppDatabase.kt**: Singleton database instance with all DAOs
- **Entities**: Maps Firestore documents to local SQLite for offline caching
  - `UserEntity`: Cached user profiles
  - `MatchEntity`: Cached matches
  - `MessageEntity`: Cached messages with sync status
  - `UserLikeEntity`: Cached swipes with pending flag
- **DAOs**: CRUD operations with Flow for reactive updates

#### 3. **Firebase Integration** (`data/repositories/`)
- **AuthRepository**: Handles user authentication
  - Email/password registration and login
  - User profile creation on Firestore
  - Password reset email sending
  - Profile updates and data persistence

#### 4. **Dependency Injection** (`di/`)
- **FirebaseModule**: Provides singleton Firebase instances (Auth, Firestore, Storage)
- **DatabaseModule**: Provides Room database and all DAOs
- **RepositoryModule**: Provides repository instances

#### 5. **UI Layer** (`ui/fragments/` & `ui/viewmodels/`)
- **SplashFragment**: 2-second splash screen that routes based on auth state
- **LoginFragment**: Email/password login with validation and error handling
- **SignUpFragment**: Registration with password confirmation and terms acceptance
- **AuthViewModel**: Manages authentication state with LiveData observers
- **Placeholder Fragments**: Stubs for Phase 2-6 features (no-op implementations)

#### 6. **Navigation** (`res/navigation/`)
- Complete navigation graph with safe transitions
- Back stack management for auth flows
- Deep linking ready for push notifications

#### 7. **Utilities**
- **SessionManager**: Manages user session persistence (SharedPreferences)
- **ValidationUtil**: Email, password, name, age, distance validation
- **Constants**: App-wide constants (Firestore paths, limits, sports list)

#### 8. **UI Resources**
- **Material Design 3 Theme**: Updated colors with primary/secondary/tertiary palette
- **String Resources**: All UI text including error messages
- **Color Palette**: Sports-themed orange primary with modern Material colors

### Key Features Implemented

✅ **Firebase Authentication Setup**
- Email/password registration and login
- User profile document creation in Firestore
- Session persistence
- Firebase initialization in MyApplication

✅ **Offline-First Architecture**
- Room database with all entities and DAOs
- Local caching of user data
- Sync status tracking for offline operations

✅ **MVVM Architecture**
- AuthViewModel with LiveData state management
- Repository pattern for data access
- Dependency injection with Hilt

✅ **Input Validation**
- Email format validation
- Password strength checking (min 6 chars)
- Name validation (min 2 chars)
- Real-time error feedback

✅ **Navigation Flow**
- Splash → Auth/Verified User routing
- Safe fragment navigation with NavController
- Back stack management

✅ **Material Design 3**
- Modern UI components
- Consistent color theming
- Responsive layouts

## Build Configuration

### Dependencies Added (Phase 1)
```
// Hilt - Dependency Injection
com.google.dagger:hilt-android:2.50
com.google.dagger:hilt-compiler:2.50

// Room - Local Database
androidx.room:room-runtime:2.6.1
androidx.room:room-ktx:2.6.1
androidx.room:room-compiler:2.6.1

// Coroutines - Async Operations
org.jetbrains.kotlinx:kotlinx-coroutines-core:1.8.0
org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.0

// Lifecycle/LiveData - MVVM
androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0
androidx.lifecycle:lifecycle-runtime-ktx:2.7.0
androidx.lifecycle:lifecycle-livedata-ktx:2.7.0

// Navigation - Fragment Navigation
androidx.navigation:navigation-fragment-ktx:2.7.7
androidx.navigation:navigation-ui-ktx:2.7.7

// Firebase - BOM for version management
com.google.firebase:firebase-bom:34.6.0
com.google.firebase:firebase-auth-ktx
com.google.firebase:firebase-firestore-ktx
com.google.firebase:firebase-storage-ktx
com.google.firebase:firebase-messaging-ktx
com.google.firebase:firebase-analytics-ktx

// Google Play Services
com.google.android.gms:play-services-auth:20.7.0

// Image Loading
io.coil-kt:coil:2.6.0

// WorkManager - Background Tasks
androidx.work:work-runtime-ktx:2.9.1
```

### Permissions Added
```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.CAMERA" />
<uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE" />
<uses-permission android:name="android.permission.READ_MEDIA_IMAGES" />
<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
```

## Firebase Configuration Required

### Before Building:
1. **Create Firebase Project**
   - Go to https://console.firebase.google.com
   - Create new project (or use existing)
   - Enable Analytics (optional)

2. **Add Android App**
   - Register Android app with package name: `com.example.matchingsport`
   - Download `google-services.json` (already in project)
   - Ensure SHA-1 fingerprint is registered

3. **Enable Services**
   - **Authentication**: Enable Email/Password and Google Sign-In
   - **Firestore Database**: Create in production mode
   - **Storage**: Create for image uploads
   - **Cloud Messaging**: Enable for notifications

4. **Security Rules** (set in Firestore):
```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    // Users collection - only owner can read/write
    match /users/{userId} {
      allow read, write: if request.auth.uid == userId;
    }
    
    // Likes - owner can write, both users can read
    match /likes/{userId}/outgoing/{targetUserId} {
      allow write: if request.auth.uid == userId;
      allow read: if request.auth.uid == userId || request.auth.uid == targetUserId;
    }
    
    // Default deny all
    match /{document=**} {
      allow read, write: if false;
    }
  }
}
```

## Building & Running the App

### Prerequisites
- Android Studio Giraffe or newer
- Java 11 or higher
- Android SDK 26+

### Build Steps
```bash
# Clone repository
cd C:\Users\2023\MatchingSport

# Build debug APK
.\gradlew build

# Install on device/emulator
.\gradlew installDebug

# Run tests
.\gradlew test
```

### Run in Android Studio
1. Open project in Android Studio
2. Select emulator or connected device
3. Click "Run" or press Shift+F10
4. App will start at SplashFragment

## Testing Phase 1 Components

### Manual Testing Checklist
- [ ] **Splash Screen**: Appears for 2 seconds, transitions correctly
- [ ] **Login Flow**: 
  - Empty email → error message
  - Invalid email → error message
  - Valid email + weak password → error message
  - Valid credentials → navigates to age verification
- [ ] **Sign Up Flow**:
  - Short name → error message
  - Mismatched passwords → error message
  - Unchecked terms → error message
  - Valid input → creates user in Firebase, navigates to age verification
- [ ] **Navigation**: Back button works correctly in each screen
- [ ] **Session Persistence**: Login info saved after closing/reopening app

### Unit Test Examples (to be implemented in Phase testing)
```kotlin
// AuthViewModelTest
@Test
fun testLoginWithValidCredentials() { }

@Test
fun testRegistrationWithWeakPassword() { }

// ValidationUtilTest
@Test
fun testEmailValidation() { }

@Test
fun testPasswordValidation() { }
```

## Next Steps: Phase 2 - Profile Management

The foundation is now ready for Phase 2 implementation. Next phase will include:

1. **Age Verification Fragment**
   - Date picker for birth date
   - Auto-calculated age
   - Validation for 18+ requirement

2. **Photo Upload Fragment**
   - Multi-photo selection (up to 5)
   - Image compression before upload
   - Progress tracking
   - Firebase Storage integration

3. **Profile Management**
   - Bio text input
   - Gender selection (male/female/other)
   - Interested-in selection
   - Sports multi-select with searchable chips
   - Distance preference slider (1-100 km)
   - Age range sliders for preferences

4. **ProfileViewModel & ProfileRepository**
   - Firestore CRUD operations
   - Photo upload to Firebase Storage
   - Profile updates with sync status

5. **Settings**
   - Dark mode toggle
   - Notification preferences
   - Location sharing option

## Code Style & Best Practices

### Followed Conventions
- **Kotlin**: Official style guide with 4-space indentation
- **Naming**: Clear, descriptive names (UserEntity not UE)
- **Comments**: Javadoc-style for public functions
- **Error Handling**: Try-catch with user-friendly messages
- **Coroutines**: ViewModelScope for lifecycle-safe operations
- **LiveData**: Immutable (MutableLiveData private, LiveData public)

### Key Design Patterns
- **Repository Pattern**: Data access abstraction
- **ViewModel Pattern**: Lifecycle-aware UI state management
- **Single Responsibility**: Each class has one reason to change
- **Dependency Injection**: Hilt for loose coupling
- **Sealed Classes**: Type-safe state representation

## Known Limitations & TODOs

- [ ] Phase 2-6 fragments are placeholders (no functionality)
- [ ] No Google Sign-In UI yet (infrastructure ready)
- [ ] No offline message queuing yet (Phase 5)
- [ ] No push notifications yet (Phase 4+)
- [ ] No location services integration yet (Phase 2)
- [ ] No analytics tracking yet (Phase 6)
- [ ] No unit/UI tests yet (to be added in final testing phase)

## Support & Troubleshooting

### Build Errors
- **"Plugin with id 'com.google.dagger.hilt.android' not found"**: Make sure gradle/libs.versions.toml is updated and plugins are applied in build.gradle.kts
- **Firebase auth failing**: Verify google-services.json is in app/ directory and Firebase project is configured
- **Room compilation errors**: Ensure kapt(libs.hilt.compiler) and kapt(libs.room.compiler) are in dependencies

### Common Issues
- **Fragment doesn't inflate**: Check that layout file is in correct location and named correctly
- **Navigation not working**: Verify navigation graph has all required actions and destinations
- **DataBinding errors**: Clean build (./gradlew clean build) often resolves these

## Documentation References

- [Android Architecture Guide](https://developer.android.com/guide/architecture)
- [Hilt Documentation](https://dagger.dev/hilt/)
- [Room Database Guide](https://developer.android.com/training/data-storage/room)
- [Firebase Authentication](https://firebase.google.com/docs/auth)
- [Navigation Component](https://developer.android.com/guide/navigation)
- [Material Design 3](https://m3.material.io/)

---

**Phase 1 Completion Date**: December 9, 2025
**Next Phase Target**: Phase 2 (Profile Management)
**Estimated Timeline**: 2 weeks per phase

