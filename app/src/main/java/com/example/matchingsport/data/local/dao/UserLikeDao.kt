package com.example.matchingsport.data.local.dao

import androidx.room.*
import com.example.matchingsport.data.local.entity.UserLikeEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for UserLike entities.
 * Provides methods for CRUD operations on cached swipe/like data.
 */
@Dao
interface UserLikeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserLike(userLike: UserLikeEntity)

    @Query("SELECT * FROM user_likes WHERE userId = :userId AND targetUserId = :targetUserId")
    suspend fun getUserLike(userId: String, targetUserId: String): UserLikeEntity?

    @Query("SELECT * FROM user_likes WHERE userId = :userId ORDER BY timestamp DESC")
    fun getUserLikes(userId: String): Flow<List<UserLikeEntity>>

    @Query("SELECT * FROM user_likes WHERE syncStatus = 'pending' ORDER BY timestamp ASC")
    suspend fun getPendingLikes(): List<UserLikeEntity>

    @Update
    suspend fun updateUserLike(userLike: UserLikeEntity)

    @Delete
    suspend fun deleteUserLike(userLike: UserLikeEntity)

    @Query("DELETE FROM user_likes WHERE userId = :userId AND targetUserId = :targetUserId")
    suspend fun deleteUserLikeByTarget(userId: String, targetUserId: String)
}

