package com.example.matchingsport.data.local.dao

import androidx.room.*
import com.example.matchingsport.data.local.entity.MatchEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for Match entities.
 * Provides methods for CRUD operations on cached match data.
 */
@Dao
interface MatchDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatch(match: MatchEntity)

    @Query("SELECT * FROM matches WHERE matchId = :matchId")
    suspend fun getMatchById(matchId: String): MatchEntity?

    @Query("SELECT * FROM matches ORDER BY lastMessageTime DESC")
    fun getAllMatches(): Flow<List<MatchEntity>>

    @Update
    suspend fun updateMatch(match: MatchEntity)

    @Delete
    suspend fun deleteMatch(match: MatchEntity)

    @Query("DELETE FROM matches WHERE matchId = :matchId")
    suspend fun deleteMatchById(matchId: String)
}

