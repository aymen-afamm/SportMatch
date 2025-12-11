package com.example.matchingsport.utils

/**
 * Constants used throughout the MatchingSport app.
 */
object Constants {
    // Firebase Collections
    const val FIRESTORE_USERS_COLLECTION = "users"
    const val FIRESTORE_LIKES_COLLECTION = "likes"
    const val FIRESTORE_MATCHES_COLLECTION = "matches"
    const val FIRESTORE_CONVERSATIONS_COLLECTION = "conversations"
    const val FIRESTORE_MESSAGES_COLLECTION = "messages"
    const val FIRESTORE_REPORTS_COLLECTION = "reports"
    const val FIRESTORE_BLOCKS_COLLECTION = "blocks"

    // Subcollections
    const val FIRESTORE_OUTGOING_LIKES = "outgoing"
    const val FIRESTORE_INCOMING_LIKES = "incoming"
    const val FIRESTORE_BLOCKLIST = "blockedUsers"

    // Firebase Storage
    const val STORAGE_PROFILE_PHOTOS = "profile_photos"
    const val STORAGE_CHAT_IMAGES = "chat_images"

    // Age validation
    const val MIN_AGE = 18
    const val MAX_AGE = 100

    // Distance validation
    const val MIN_DISTANCE = 1
    const val MAX_DISTANCE = 100

    // Photo limits
    const val MAX_PROFILE_PHOTOS = 5
    const val MIN_PROFILE_PHOTOS = 1

    // Message limits
    const val MAX_MESSAGE_LENGTH = 5000
    const val MAX_BIO_LENGTH = 500

    // Sports categories
    val AVAILABLE_SPORTS = listOf(
        "Tennis", "Basketball", "Football", "Volleyball", "Badminton",
        "Cricket", "Handball", "Ice Hockey", "Skiing", "Snowboarding",
        "Swimming", "Cycling", "Running", "Hiking", "Climbing",
        "Martial Arts", "Yoga", "Pilates", "Gym", "Boxing",
        "Table Tennis", "Squash", "Rugby", "American Football",
        "Baseball", "Golf", "Bowling", "Skateboarding", "Surfing",
        "Windsurfing", "Kayaking", "Rock Climbing", "Parkour"
    )

    // Notification tags
    const val NOTIFICATION_MATCH = "match"
    const val NOTIFICATION_MESSAGE = "message"
    const val NOTIFICATION_LIKE = "like"

    // Time constants (milliseconds)
    const val UNDO_WINDOW_DURATION = 5000L // 5 seconds to undo swipe
    const val MESSAGE_SYNC_INTERVAL = 30000L // 30 seconds
    const val LOCATION_UPDATE_INTERVAL = 3600000L // 1 hour

    // Preferences
    const val PREF_DARK_MODE = "dark_mode"
    const val PREF_NOTIFICATIONS_ENABLED = "notifications_enabled"
    const val PREF_LOCATION_SHARING = "location_sharing"
}

