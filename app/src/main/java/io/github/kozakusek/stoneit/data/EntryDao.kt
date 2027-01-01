package io.github.kozakusek.stoneit.data

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import java.time.Instant
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

@Dao
interface EntryDao {
    /** The day of every recording that counts, once per recording. */
    @Query("SELECT habitDay FROM entry WHERE habitId = :habitId AND removedAt IS NULL ORDER BY habitDay")
    fun doneDays(habitId: Long): Flow<List<LocalDate>>

    /**
     * What Today needs for all habits at once: every recording that counts from [from] on,
     * and for each habit the last day before that.
     */
    @Query(
        "SELECT habitId, habitDay FROM entry WHERE removedAt IS NULL AND habitDay >= :from " +
            "UNION ALL " +
            "SELECT habitId, MAX(habitDay) AS habitDay FROM entry WHERE removedAt IS NULL AND habitDay < :from " +
            "GROUP BY habitId",
    )
    fun doneSince(from: LocalDate): Flow<List<DoneDay>>

    /** Includes removed entries, which stay in place with "Put back". */
    @Query("SELECT * FROM entry WHERE habitDay = :day ORDER BY instant, id")
    fun onDay(day: LocalDate): Flow<List<Entry>>

    @Query("SELECT * FROM entry WHERE id = :id")
    suspend fun find(id: Long): Entry?

    @Insert
    suspend fun insert(entry: Entry): Long

    @Query(
        "UPDATE entry SET instant = :instant, offsetSeconds = :offsetSeconds, habitDay = :habitDay, " +
            "changedAt = :now WHERE id = :id",
    )
    suspend fun move(id: Long, instant: Instant, offsetSeconds: Int, habitDay: LocalDate, now: Instant)

    @Query("UPDATE entry SET note = :note, changedAt = :now WHERE id = :id")
    suspend fun setNote(id: Long, note: String?, now: Instant)

    @Query("UPDATE entry SET removedAt = :now WHERE id = :id AND removedAt IS NULL")
    suspend fun remove(id: Long, now: Instant)

    @Query("UPDATE entry SET removedAt = NULL WHERE id = :id")
    suspend fun putBack(id: Long)

    @Query("DELETE FROM entry WHERE removedAt <= :before")
    suspend fun deleteRemoved(before: Instant): Int
}

/** One recording of a habit, by its day. */
data class DoneDay(val habitId: Long, val habitDay: LocalDate)
