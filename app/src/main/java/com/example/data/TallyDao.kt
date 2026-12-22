package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface TallyDao {

  @Query("SELECT * FROM tally_counts ORDER BY gender DESC, sortOrder ASC")
  fun observeAllCounts(): Flow<List<TallyCountEntity>>

  @Query("SELECT * FROM tally_logs ORDER BY id DESC LIMIT 200")
  fun observeRecentLogs(): Flow<List<TallyLogEntity>>

  @Query("SELECT * FROM tally_counts WHERE id = :id LIMIT 1")
  suspend fun getCountById(id: String): TallyCountEntity?

  @Query("SELECT COUNT(*) FROM tally_counts")
  suspend fun getBracketCount(): Int

  @Query("SELECT SUM(count) FROM tally_counts")
  suspend fun getGrandTotal(): Int?

  @Query("SELECT * FROM tally_logs ORDER BY id DESC LIMIT 1")
  suspend fun getLatestLog(): TallyLogEntity?

  @Query("SELECT * FROM tally_logs WHERE id = :id LIMIT 1")
  suspend fun getLogById(id: Long): TallyLogEntity?

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertCountsIgnore(entities: List<TallyCountEntity>)

  @Query("UPDATE tally_counts SET count = :newCount, updatedAt = :updatedAt WHERE id = :id")
  suspend fun updateCount(id: String, newCount: Int, updatedAt: Long)

  @Query("UPDATE tally_counts SET count = 0, updatedAt = :updatedAt")
  suspend fun zeroAllCounts(updatedAt: Long)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertLog(log: TallyLogEntity): Long

  @Query("DELETE FROM tally_logs WHERE id = :id")
  suspend fun deleteLogById(id: Long)

  @Query("DELETE FROM tally_logs")
  suspend fun clearAllLogs()

  @Transaction
  suspend fun seedIfNeeded(defaults: List<TallyCountEntity>) {
    insertCountsIgnore(defaults)
  }

  @Transaction
  suspend fun applyDelta(
    gender: Gender,
    bracket: AgeBracket,
    delta: Int,
    source: LogSource,
    note: String,
    timestamp: Long = System.currentTimeMillis(),
  ): TallyCountEntity? {
    val id = BracketTally.idFor(gender, bracket)
    val current = getCountById(id) ?: return null
    val previous = current.count
    val next = (previous + delta).coerceAtLeast(0)
    val actualDelta = next - previous
    if (actualDelta == 0 && source != LogSource.SET_EXACT) return current
    updateCount(id, next, timestamp)
    insertLog(
      TallyLogEntity(
        gender = gender.dbKey,
        bracketKey = bracket.key,
        delta = actualDelta,
        previousCount = previous,
        newCount = next,
        source = source.dbKey,
        note = note,
        timestamp = timestamp,
      )
    )
    return current.copy(count = next, updatedAt = timestamp)
  }

  @Transaction
  suspend fun setExact(
    gender: Gender,
    bracket: AgeBracket,
    exactCount: Int,
    source: LogSource,
    note: String,
    timestamp: Long = System.currentTimeMillis(),
  ): TallyCountEntity? {
    val id = BracketTally.idFor(gender, bracket)
    val current = getCountById(id) ?: return null
    val previous = current.count
    val next = exactCount.coerceAtLeast(0)
    if (previous == next && source != LogSource.RESET_BRACKET) return current
    updateCount(id, next, timestamp)
    insertLog(
      TallyLogEntity(
        gender = gender.dbKey,
        bracketKey = bracket.key,
        delta = next - previous,
        previousCount = previous,
        newCount = next,
        source = source.dbKey,
        note = note,
        timestamp = timestamp,
      )
    )
    return current.copy(count = next, updatedAt = timestamp)
  }

  @Transaction
  suspend fun resetAllWithLog(timestamp: Long = System.currentTimeMillis()): Int {
    val previousTotal = getGrandTotal() ?: 0
    if (previousTotal == 0) return 0
    zeroAllCounts(timestamp)
    insertLog(
      TallyLogEntity(
        gender = "ALL",
        bracketKey = "ALL",
        delta = -previousTotal,
        previousCount = previousTotal,
        newCount = 0,
        source = LogSource.RESET_ALL.dbKey,
        note = "Cleared all 16 brackets",
        timestamp = timestamp,
      )
    )
    return previousTotal
  }

  @Transaction
  suspend fun undoLogEntry(logId: Long, timestamp: Long = System.currentTimeMillis()): LogEntry? {
    val log = getLogById(logId) ?: return null
    if (log.gender == "ALL" || log.source == LogSource.RESET_ALL.dbKey || log.source == LogSource.UNDO.dbKey) {
      return null
    }
    val gender = Gender.fromKey(log.gender)
    val bracket = AgeBracket.fromKey(log.bracketKey)
    val id = BracketTally.idFor(gender, bracket)
    val current = getCountById(id) ?: return null
    val restored = (current.count - log.delta).coerceAtLeast(0)
    val actualDelta = restored - current.count
    updateCount(id, restored, timestamp)
    deleteLogById(logId)
    return LogEntry(
      id = log.id,
      gender = gender,
      bracket = bracket,
      delta = actualDelta,
      previousCount = current.count,
      newCount = restored,
      source = LogSource.fromKey(log.source),
      note = log.note,
      timestamp = timestamp,
      canUndo = false,
    )
  }
}
