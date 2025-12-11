# Phase 2: User Profile Management - Implementation Guide

## Overview
Phase 2 focuses on completing user profiles after authentication. Users will provide:
- Age verification (date of birth)
- Profile photos (1-5 images)
- Bio and sports interests
- Gender and dating preferences
- Location and distance preferences

**Estimated Duration**: 2.5 weeks
**Dependencies**: Phase 1 (completed)

## Architecture Components to Implement

### Data Models
```
data/models/
├── UserProfile.kt (extended User model with all fields)
└── SportCategory.kt (enum for sport types)
```

### Repositories
```
data/repositories/
├── ProfileRepository.kt (Firestore CRUD + sync)
└── FirebaseStorageRepository.kt (photo upload/delete)
```

### Room Entities
```
data/local/entity/
└── UserProfileEntity.kt
```

### ViewModels
```
ui/viewmodels/
└── ProfileViewModel.kt (manage form state, validation, uploads)
```

### Fragments
```
ui/fragments/
├── AgeVerificationFragment.kt
├── PhotoUploadFragment.kt
├── EditProfileFragment.kt (Phase 2 extended)
├── SportsListFragment.kt
└── EditPreferencesFragment.kt
```

### Services
```
services/
└── ProfileSyncService.kt (WorkManager task for offline sync)
```

### Utilities
```
utils/
├── ImageCompressionUtil.kt
└── LocationUtil.kt (get current location)
```

## Detailed Implementation Plan

### 1. Age Verification Fragment

**File**: `AgeVerificationFragment.kt`

```kotlin
// Key features:
- MaterialDatePicker for birth date selection
- Real-time age calculation and display
- Validation: age >= 18
- Next button to navigate to photo upload
- Error message for underage users
```

**Layout**: `fragment_age_verification.xml`
- Large date picker button
- Display calculated age
- Next button
- Back button

### 2. Photo Upload Fragment

**File**: `PhotoUploadFragment.kt`

```kotlin
// Key features:
- Gallery picker using ActivityResultContracts
- Camera capture option
- Multi-select (up to 5 photos)
- Preview grid with delete option
- Upload progress indicator
- Compression before upload (70-80% quality)
- Firebase Storage path: /profile_photos/{userId}/{photoId}.jpg
- Validation: at least 1 photo required
```

**Layout**: `fragment_photo_upload.xml`
- "Add Photo" button (gallery/camera options)
- RecyclerView preview grid
- Upload progress indicator
- Next button

### 3. Profile Completion Fragment

**File**: `EditProfileFragment.kt`

```kotlin
// Key features:
- Bio text input (max 500 chars, char counter)
- Gender selection (radio buttons: male/female/other)
- Interested-in selection (radio buttons: male/female/both)
- Sports multi-select with search (scrollable chips)
- Next button → EditPreferencesFragment
```

**Layout**: `fragment_edit_profile.xml`
- TextInputLayout for bio with counter
- RadioGroup for gender
- RadioGroup for interestedIn
- RecyclerView for searchable sports chips
- Next button

### 4. Preferences Fragment

**File**: `EditPreferencesFragment.kt`

```kotlin
// Key features:
- Age range sliders (18-100, min <= max validation)
- Distance slider (1-100 km)
- Preferred sports multi-select (chips)
- Enable/disable location sharing toggle
- Complete button → DiscoveryFragment
```

**Layout**: `fragment_edit_preferences.xml`
- RangeSlider for age min/max
- Slider for distance
- Chips for sports preferences
- Switch for location sharing
- Complete button

### 5. ProfileViewModel

```kotlin
// State data class
data class ProfileState(
    val isLoading: Boolean = false,
    val bio: String = "",
    val gender: String = "",
    val interestedIn: String = "",
    val selectedSports: List<String> = emptyList(),
    val photos: List<Uri> = emptyList(),
    val uploadProgress: Int = 0,
    val error: String? = null,
    val success: Boolean = false
)

// Key functions:
- updateBio(text: String)
- setGender(gender: String)
- setInterestedIn(interestedIn: String)
- addSport(sport: String)
- removeSport(sport: String)
- addPhoto(uri: Uri)
- removePhoto(uri: Uri)
- uploadPhotos() // compress + upload to Firebase Storage
- saveProfile() // save all data to Firestore
- validateProfile(): Boolean
```

### 6. FirebaseStorageRepository

```kotlin
// Key functions:
suspend fun uploadProfilePhoto(
    userId: String,
    photo: Uri,
    onProgress: (Int) -> Unit
): String // returns download URL

suspend fun deleteProfilePhoto(
    userId: String,
    photoId: String
): Boolean

// Private helper:
private fun compressImage(uri: Uri, quality: Int): ByteArray
```

### 7. ProfileRepository

```kotlin
// Key functions:
suspend fun saveUserProfile(user: User): Boolean
suspend fun getUserProfile(userId: String): User?
suspend fun updateUserProfile(user: User): Boolean
suspend fun addProfilePhoto(userId: String, photoUrl: String): Boolean
suspend fun removeProfilePhoto(userId: String, photoId: String): Boolean

// Firestore operations:
- Update /users/{userId} document
- Manage photos array
- Set isProfileComplete flag when all fields filled
```

### 8. ImageCompressionUtil

```kotlin
object ImageCompressionUtil {
    fun compressImage(
        context: Context,
        uri: Uri,
        quality: Int = 80,
        maxWidth: Int = 1080,
        maxHeight: Int = 1080
    ): File
}
```

## Navigation Flow (Phase 2)

```
LoginFragment/SignUpFragment
    ↓
AgeVerificationFragment (date picker)
    ↓
PhotoUploadFragment (multi-photo + compression)
    ↓
EditProfileFragment (bio + gender + sports)
    ↓
EditPreferencesFragment (age range + distance)
    ↓
DiscoveryFragment (Phase 3)
```

## Key Implementation Details

### Photo Handling Strategy
1. User selects photo from gallery
2. App compresses image immediately (80% quality, max 1080px)
3. Show preview in grid
4. On "Next", compress all photos and upload to Firebase Storage
5. Store photo URLs in Firestore /users/{userId}.photos array
6. Save FirebaseStorageRepository handles retries

### Validation Checklist
- Age >= 18 (calculated from birthDate)
- At least 1 photo uploaded
- Bio not empty
- Gender selected
- InterestedIn selected
- At least 1 sport selected
- Valid age range (min <= max)
- Valid distance (1-100)

### Firestore Structure (Update)
```
users/{userId}
├── uid: string
├── email: string
├── name: string
├── dateOfBirth: timestamp
├── age: number (auto-calculated)
├── bio: string
├── gender: string (male/female/other)
├── interestedIn: string (male/female/both)
├── sports: array<string>
├── photos: array<string> (Firebase Storage URLs)
├── latitude: number
├── longitude: number
├── preferenceAgeMin: number
├── preferenceAgeMax: number
├── preferenceDistanceMax: number
├── preferredSports: array<string>
├── isPhotoVerified: boolean
├── isProfileComplete: boolean
└── ... (other fields)
```

### Error Handling
- Network errors during photo upload → queue in Room, sync later
- Invalid input → show specific error message
- Firebase quota exceeded → show retry button
- Location permission denied → allow skip

## Testing Checklist (Phase 2)

### Manual Testing
- [ ] Age picker works, shows calculated age
- [ ] Age validation: blocks users under 18
- [ ] Photo picker (gallery + camera) works
- [ ] Compression reduces file size significantly
- [ ] Multi-select sports works with search filter
- [ ] Age/distance range validation works
- [ ] All data persists if user navigates back
- [ ] Profile complete in Firestore when done
- [ ] Photos visible in app after upload

### Unit Tests
```kotlin
// ProfileViewModelTest
test_validateAge_underAge_returnsError()
test_validateAge_validAge_succeeds()
test_validatePhotos_lessThanOne_returnsError()
test_validatePhotos_multipleFilled_succeeds()

// ImageCompressionUtilTest
test_compressImage_reducesSizeSignificantly()
test_compressImage_maintainsAspectRatio()

// FirebaseStorageRepositoryTest
test_uploadPhoto_successReturnsUrl()
test_uploadPhoto_failureReturnsEmpty()
```

## Dependencies to Add (Phase 2)

Already in Phase 1, but used here:
- Coil (image loading/caching)
- Firebase Storage
- Coroutines

New to add if not present:
- Material Date Picker: `com.google.android.material:material:1.13.0` (already included)
- Material Slider: included in Material Design 3
- Image compression: no external dependency (use Android's Bitmap utilities)

## Security Considerations

1. **Storage Rules**: Only users can write to their own profile photos
   ```javascript
   match /profile_photos/{userId}/{document=**} {
     allow read: if true; // public read
     allow write: if request.auth.uid == userId;
   }
   ```

2. **Photo Verification**: Flag photos as verified after ML Kit moderation (Phase 2+)

3. **Location Privacy**: Only share if user enables toggle

4. **Data Validation**: Server-side Firestore rules validate profile completeness

## Implementation Order

1. **Step 1**: Create ProfileViewModel and ProfileState
2. **Step 2**: Implement AgeVerificationFragment + validation
3. **Step 3**: Implement PhotoUploadFragment + compression
4. **Step 4**: Implement ImageCompressionUtil
5. **Step 5**: Implement FirebaseStorageRepository
6. **Step 6**: Implement ProfileRepository
7. **Step 7**: Implement EditProfileFragment
8. **Step 8**: Implement EditPreferencesFragment
9. **Step 9**: Connect all fragments in navigation graph
10. **Step 10**: Update SplashFragment to check isProfileComplete
11. **Step 11**: Add offline sync service (WorkManager task)
12. **Step 12**: Testing and refinement

## Performance Optimization Notes

- Lazy load photos in grid (RecyclerView with pagination)
- Compress photos on background thread
- Cache age calculation
- Debounce sports search filter (300ms)
- Batch photo uploads if multiple selected

## Accessibility Features

- Proper label associations for all inputs
- Color contrast meets WCAG AA standards
- Content descriptions for images
- Error messages clearly linked to fields
- Large touch targets (48dp minimum)

## Success Criteria

- All users must complete full profile before accessing discovery
- Photos upload reliably even on poor network
- Age/distance validation prevents invalid data
- Smooth transitions between profile screens
- Profile data syncs to Firestore correctly
- Offline mode saves profile locally for sync later

---

**Ready for Phase 2 implementation after Phase 1 is complete.**

