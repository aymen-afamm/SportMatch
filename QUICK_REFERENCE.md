# MatchingSport - Quick Reference Guide

## 📱 App Overview
A Tinder-like sports matching app built with Kotlin, MVVM, Firebase, and Material Design 3.

## 🎯 Current Status
- **Phase 1**: ✅ Authentication & Foundation
- **Phase 2**: ✅ User Profile Management  
- **Phase 3**: 🔄 Swipe/Discovery (NEXT)

## 🏗️ Architecture
```
UI Layer (Fragments + ViewModels)
    ↓
Hilt Dependency Injection
    ↓
Repository Layer (Data Abstraction)
    ↓
Firebase (Firestore, Auth, Storage, FCM) + Room (Local DB)
```

## 📁 Project Structure
```
app/src/main/java/com/example/matchingsport/
├── data/
│   ├── models/          # Domain objects (User, Match, Message, etc.)
│   ├── local/           # Room database (AppDatabase, Entities, DAOs)
│   └── repositories/    # Firebase & data access (AuthRepository, ProfileRepository, etc.)
├── ui/
│   ├── fragments/       # Screen implementations (Login, Profile, Discovery, etc.)
│   ├── viewmodels/      # State management (AuthViewModel, ProfileViewModel, etc.)
│   └── adapters/        # RecyclerView adapters (PhotoPreviewAdapter, etc.)
├── di/                  # Hilt modules (FirebaseModule, DatabaseModule, etc.)
└── utils/               # Utilities (Constants, ValidationUtil, ImageCompressionUtil, etc.)
```

## 🔑 Key Classes

### Phase 1 (Authentication)
| Class | Purpose | Location |
|-------|---------|----------|
| AuthRepository | Firebase Auth operations | data/repositories/ |
| AuthViewModel | Auth state management | ui/viewmodels/ |
| LoginFragment | Login UI | ui/fragments/ |
| SignUpFragment | Registration UI | ui/fragments/ |

### Phase 2 (Profile Management)
| Class | Purpose | Location |
|-------|---------|----------|
| ProfileViewModel | Profile state management | ui/viewmodels/ |
| ProfileRepository | Firestore profile CRUD | data/repositories/ |
| FirebaseStorageRepository | Photo upload/delete | data/repositories/ |
| ImageCompressionUtil | Image compression | utils/ |
| AgeVerificationFragment | Age picker UI | ui/fragments/ |
| PhotoUploadFragment | Photo upload UI | ui/fragments/ |
| EditProfileFragment | Bio/gender/sports UI | ui/fragments/ |
| EditPreferencesFragment | Age/distance/prefs UI | ui/fragments/ |
| PhotoPreviewAdapter | Photo grid adapter | ui/adapters/ |

## 📊 Data Models

### User (data/models/User.kt)
```kotlin
data class User(
    val uid: String,
    val name: String,
    val age: Int,
    val bio: String,
    val gender: String,              // "male", "female", "other"
    val interestedIn: String,        // "male", "female", "both"
    val sports: List<String>,        // ["tennis", "basketball", ...]
    val photos: List<String>,        // Firebase Storage URLs
    val preferenceAgeMin: Int,
    val preferenceAgeMax: Int,
    val preferenceDistanceMax: Int,
    // ... more fields
)
```

### ProfileState (data/models/ProfileState.kt)
```kotlin
data class ProfileState(
    val isLoading: Boolean,
    val bio: String,
    val gender: String,
    val selectedSports: List<String>,
    val photos: List<Uri>,
    val uploadProgress: Int,
    val error: String?,
    val success: Boolean,
    // ... more fields
)
```

## 🔄 Navigation Flow

```
SplashFragment (2 sec delay)
    ├─ If authenticated & profile complete → DiscoveryFragment (Phase 3)
    ├─ If authenticated & profile incomplete → AgeVerificationFragment
    └─ If not authenticated → LoginFragment
    
    LoginFragment
        ├─ Email/password login → AgeVerificationFragment
        └─ "Sign Up" link → SignUpFragment
    
    SignUpFragment
        ├─ Register → AgeVerificationFragment
        └─ "Login" link → LoginFragment
    
    AgeVerificationFragment (Step 1/5)
        └─ Select birth date (18+ required) → PhotoUploadFragment
    
    PhotoUploadFragment (Step 2/5)
        └─ Select 1-5 photos → EditProfileFragment
    
    EditProfileFragment (Step 3/5)
        └─ Bio + Gender + Interested In + Sports → EditPreferencesFragment
    
    EditPreferencesFragment (Step 4/5)
        └─ Age range + Distance + Preferred sports + Location sharing → DiscoveryFragment (Phase 3)
```

## 🎨 UI Theme

### Colors
- **Primary**: #FF6B35 (Orange) - Main brand color
- **Secondary**: #00A6A6 (Teal) - Accent
- **Error**: #B3261E (Red) - Errors
- **Background**: #FFFBFE (Light) - Light theme

### Components
- Material Design 3
- Rounded corners (12dp radius)
- Large touch targets (48dp+)
- Clear typography hierarchy

## 🔐 Firebase Setup

### Firestore Collections
```
users/{userId}
├── uid, email, name
├── dateOfBirth, age
├── bio, gender, interestedIn
├── sports[], photos[]
├── latitude, longitude
├── preferenceAgeMin, preferenceAgeMax, preferenceDistanceMax
├── preferredSports[]
├── isProfileComplete, isPhotoVerified
└── createdAt, lastActive

[Phases 3-6 collections: likes, matches, messages, reports, blocks]
```

### Storage Paths
```
profile_photos/{userId}/{photoId}.jpg
chat_images/{matchId}/{messageId}.jpg  [Phase 5]
```

## 🛠️ Common Development Tasks

### Add a New Fragment
1. Create `MyNewFragment.kt` in `ui/fragments/`
2. Create layout `fragment_my_new.xml` in `res/layout/`
3. Add fragment to `res/navigation/nav_graph.xml`
4. Add navigation action with `app:destination`

### Add a New ViewModel
1. Create `MyViewModel.kt` in `ui/viewmodels/`
2. Annotate with `@HiltViewModel`
3. Inject dependencies in constructor
4. Use `viewModel by viewModels()` in Fragment

### Add a New Repository
1. Create `MyRepository.kt` in `data/repositories/`
2. Annotate with `@Inject constructor`
3. Register in `di/RepositoryModule.kt`
4. Inject in ViewModel

### Update Firestore Data
```kotlin
// In repository
firestore.collection("users")
    .document(userId)
    .update(mapOf("fieldName" to value))
    .await()
```

## 📚 Key Utilities

### ValidationUtil
```kotlin
ValidationUtil.isValidEmail(email)
ValidationUtil.isValidPassword(password)  // min 6 chars
ValidationUtil.isValidAge(age)            // 18-100
ValidationUtil.isValidDistance(distance)  // 1-100 km
```

### ImageCompressionUtil
```kotlin
val compressedFile = ImageCompressionUtil.compressImage(
    context,
    photoUri,
    quality = 80,
    maxWidth = 1080,
    maxHeight = 1080
)
```

### Constants
```kotlin
Constants.MAX_PROFILE_PHOTOS      // 5
Constants.MAX_BIO_LENGTH          // 500
Constants.AVAILABLE_SPORTS        // List of 30+ sports
Constants.MIN_AGE                 // 18
Constants.MAX_DISTANCE            // 100 km
```

## 🧪 Testing

### Unit Tests to Add
```kotlin
@Test fun validateAge_under18_returnsFalse()
@Test fun validateAge_18plus_returnsTrue()
@Test fun compressImage_reducesSizeBy70percent()
@Test fun uploadPhoto_success_returnsUrl()
```

### Manual Testing
- [ ] Age picker shows/calculates correctly
- [ ] Photos upload with progress
- [ ] All fields validated before save
- [ ] Data appears in Firestore
- [ ] Photos in Firebase Storage
- [ ] Back button preserves state

## 🚀 Building & Running

```bash
# Build
./gradlew build

# Run on device
./gradlew installDebug
adb shell am start -n com.example.matchingsport/.MainActivity

# Run tests
./gradlew test

# Debug
./gradlew assembleDebug
# Open in Android Studio debugger
```

## 📝 Important Files

### Configuration
- `build.gradle.kts` - App dependencies
- `gradle/libs.versions.toml` - Dependency versions
- `app/google-services.json` - Firebase config
- `AndroidManifest.xml` - Permissions, app config

### Documentation
- `README.md` - Phase 1 overview
- `PHASE_2_PLAN.md` - Phase 2 detailed planning
- `PHASE_2_COMPLETE.md` - Phase 2 completion report
- `PROJECT_STATUS.md` - Overall project status

### Navigation
- `res/navigation/nav_graph.xml` - Fragment routes

### Theme
- `res/values/colors.xml` - Color definitions
- `res/values/strings.xml` - UI text
- `res/values/themes.xml` - Material Design 3 theme

## 🔍 Debugging Tips

### Check Firebase Connection
```kotlin
// In any fragment/activity
FirebaseFirestore.getInstance().collection("test").document("test")
    .set(mapOf("test" to "data"))
    .addOnSuccessListener { Log.d("Firebase", "Connected") }
    .addOnFailureListener { e -> Log.e("Firebase", "Error: ${e.message}") }
```

### View Room Database
- Open Device File Explorer in Android Studio
- Navigate to `/data/data/com.example.matchingsport/databases/`
- Download .db file
- Open with SQLite viewer

### Monitor Firestore
- Open Firebase Console
- Go to Firestore Database
- Browse collections in real-time
- Watch for read/write operations

## 📞 Common Errors & Solutions

| Error | Solution |
|-------|----------|
| "Plugin not found: hilt" | Run `./gradlew sync` |
| "google-services.json not found" | Ensure file in `app/` |
| "Firebase not initialized" | Check `MyApplication.kt` has `@HiltAndroidApp` |
| "Photo upload fails" | Check Firebase Storage rules |
| "Age validation fails" | Ensure birthDate is in milliseconds |

## 🎓 Learning Resources

### Key Concepts
- MVVM Architecture: [Android Guide](https://developer.android.com/guide/architecture)
- Hilt DI: [Dagger Hilt](https://dagger.dev/hilt/)
- Firebase: [Firebase Docs](https://firebase.google.com/docs)
- Coroutines: [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-overview.html)
- Room: [Room Database](https://developer.android.com/training/data-storage/room)

### Tools
- Android Studio: Latest Giraffe+
- Firebase Console: console.firebase.google.com
- Firestore Emulator: For local testing

## 📱 Device Requirements

- **Minimum SDK**: API 26 (Android 8.0)
- **Target SDK**: API 36 (Android 14.0)
- **Recommended**: API 30+ for best features
- **RAM**: 2GB minimum
- **Storage**: 50MB

## 🎯 Next Phase (Phase 3)

See `PHASE_2_PLAN.md` for Phase 3 details:
- Card stack interface (swipe)
- Smart suggestions algorithm
- Swipe gestures and animations
- Profile preview on long-press
- Undo swipe functionality

---

**Last Updated**: December 9, 2025
**Current Phase**: Phase 2 Complete ✅
**Next Phase**: Phase 3 Swipe/Discovery 🔄

