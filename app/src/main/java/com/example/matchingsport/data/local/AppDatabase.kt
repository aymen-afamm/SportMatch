package com.example.matchingsport.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.matchingsport.data.local.dao.*
import com.example.matchingsport.data.local.entity.*

/**
 * Room database class for MatchingSport app.
 * Manages all local SQLite database operations for offline-first functionality.
 *
 * Entities:
 * - UserEntity: Cached user profiles
 * - MatchEntity: Cached matches
 * - MessageEntity: Cached messages
 * - UserLikeEntity: Cached swipe/like actions
 */
@Database(
    entities = [
        UserEntity::class,
        MatchEntity::class,
        MessageEntity::class,
        UserLikeEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun matchDao(): MatchDao
    abstract fun messageDao(): MessageDao
    abstract fun userLikeDao(): UserLikeDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        /**
         * Gets the singleton instance of AppDatabase.
         * Creates the database if it doesn't exist.
         */
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "matchingsport_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}

