package com.example.matchingsport.data.local.dao

import androidx.room.*
import com.example.matchingsport.data.local.entity.MessageEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for Message entities.
 * Provides methods for CRUD operations on cached message data.
 */
@Dao
interface MessageDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity)

    @Query("SELECT * FROM messages WHERE messageId = :messageId")
    suspend fun getMessageById(messageId: String): MessageEntity?

    @Query("SELECT * FROM messages WHERE matchId = :matchId ORDER BY timestamp ASC")
    fun getMessagesByMatchId(matchId: String): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages WHERE matchId = :matchId AND syncStatus = 'pending' ORDER BY timestamp ASC")
    suspend fun getPendingMessages(matchId: String): List<MessageEntity>

    @Update
    suspend fun updateMessage(message: MessageEntity)

    @Delete
    suspend fun deleteMessage(message: MessageEntity)

    @Query("DELETE FROM messages WHERE matchId = :matchId")
    suspend fun deleteMessagesByMatchId(matchId: String)
}

