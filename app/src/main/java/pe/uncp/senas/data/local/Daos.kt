package pe.uncp.senas.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(user: UserEntity): Long

    @Update
    suspend fun update(user: UserEntity)

    @Query("SELECT * FROM users WHERE dni = :dni LIMIT 1")
    suspend fun findByDni(dni: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun findById(id: Long): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<UserEntity?>

    @Query("UPDATE users SET totalXp = totalXp + :delta WHERE id = :userId")
    suspend fun addXp(userId: Long, delta: Int)

    @Query("UPDATE users SET fullName = :fullName WHERE id = :userId")
    suspend fun updateFullName(userId: Long, fullName: String)
}

@Dao
interface HistoryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: TranslationHistoryEntity): Long

    @Query("SELECT * FROM translation_history WHERE userId = :userId ORDER BY createdAtMs DESC")
    fun observeAll(userId: Long): Flow<List<TranslationHistoryEntity>>

    @Query("SELECT * FROM translation_history WHERE userId = :userId AND isFavorite = 1 ORDER BY createdAtMs DESC")
    fun observeFavorites(userId: Long): Flow<List<TranslationHistoryEntity>>

    @Query("SELECT COUNT(*) FROM translation_history WHERE userId = :userId")
    suspend fun countForUser(userId: Long): Int

    @Query("UPDATE translation_history SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun setFavorite(id: Long, isFavorite: Boolean)

    @Query("DELETE FROM translation_history WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM translation_history WHERE userId = :userId AND isFavorite = 0")
    suspend fun clearNonFavorites(userId: Long)
}

@Dao
interface PracticeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: PracticeSessionEntity): Long

    @Query("SELECT * FROM practice_sessions WHERE userId = :userId ORDER BY completedAtMs DESC LIMIT :limit")
    fun observeRecentSessions(userId: Long, limit: Int = 20): Flow<List<PracticeSessionEntity>>

    @Query("SELECT * FROM practice_sessions WHERE userId = :userId ORDER BY completedAtMs DESC")
    fun observeAllSessions(userId: Long): Flow<List<PracticeSessionEntity>>

    @Query("SELECT * FROM letter_mastery WHERE userId = :userId")
    fun observeLetterMastery(userId: Long): Flow<List<LetterMasteryEntity>>

    @Query("SELECT * FROM letter_mastery WHERE userId = :userId AND letter = :letter LIMIT 1")
    suspend fun getLetterMastery(userId: Long, letter: String): LetterMasteryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLetterMastery(mastery: LetterMasteryEntity)
}

@Dao
interface ActivityDayDao {
    @Query("SELECT * FROM activity_days WHERE userId = :userId ORDER BY epochDay DESC")
    fun observeActivityDays(userId: Long): Flow<List<ActivityDayEntity>>

    @Query("SELECT * FROM activity_days WHERE userId = :userId AND epochDay = :epochDay LIMIT 1")
    suspend fun getDay(userId: Long, epochDay: Long): ActivityDayEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDay(day: ActivityDayEntity)
}
