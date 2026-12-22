package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TallyRepository(private val dao: TallyDao) {

  val counts: Flow<List<BracketTally>> = dao.observeAllCounts().map { list ->
    list.map { entity ->
      BracketTally(
        id = entity.id,
        gender = Gender.fromKey(entity.gender),
        bracket = AgeBracket.fromKey(entity.bracketKey),
        count = entity.count,
        updatedAt = entity.updatedAt,
      )
    }
  }

  val logs: Flow<List<LogEntry>> = dao.observeRecentLogs().map { list ->
    list.map { entity ->
      val isAll = entity.gender == "ALL" || entity.bracketKey == "ALL"
      val source = LogSource.fromKey(entity.source)
      LogEntry(
        id = entity.id,
        gender = if (isAll) null else Gender.fromKey(entity.gender),
        bracket = if (isAll) null else AgeBracket.fromKey(entity.bracketKey),
        delta = entity.delta,
        previousCount = entity.previousCount,
        newCount = entity.newCount,
        source = source,
        note = entity.note,
        timestamp = entity.timestamp,
        canUndo = !isAll && source != LogSource.RESET_ALL && source != LogSource.UNDO,
      )
    }
  }

  suspend fun ensureSeeded() {
    val now = System.currentTimeMillis()
    val defaults = buildList {
      Gender.entries.forEach { gender ->
        AgeBracket.entries.forEach { bracket ->
          add(
            TallyCountEntity(
              id = BracketTally.idFor(gender, bracket),
              gender = gender.dbKey,
              bracketKey = bracket.key,
              sortOrder = bracket.sortOrder,
              count = 0,
              updatedAt = now,
            )
          )
        }
      }
    }
    dao.seedIfNeeded(defaults)
  }

  suspend fun adjustByDelta(
    gender: Gender,
    bracket: AgeBracket,
    delta: Int,
    source: LogSource,
    note: String = "",
  ): Int? {
    return dao.applyDelta(gender, bracket, delta, source, note.trim())?.count
  }

  suspend fun setExact(
    gender: Gender,
    bracket: AgeBracket,
    exactCount: Int,
    source: LogSource = LogSource.SET_EXACT,
    note: String = "",
  ): Int? {
    return dao.setExact(gender, bracket, exactCount, source, note.trim())?.count
  }

  suspend fun resetBracket(gender: Gender, bracket: AgeBracket): Int? {
    return dao.setExact(
      gender = gender,
      bracket = bracket,
      exactCount = 0,
      source = LogSource.RESET_BRACKET,
      note = "Reset to 0",
    )?.count
  }

  suspend fun resetAll(): Int = dao.resetAllWithLog()

  suspend fun undoLog(logId: Long): LogEntry? = dao.undoLogEntry(logId)

  suspend fun undoLatest(): LogEntry? {
    val latest = dao.getLatestLog() ?: return null
    if (latest.gender == "ALL" || latest.source == LogSource.RESET_ALL.dbKey) return null
    return dao.undoLogEntry(latest.id)
  }

  suspend fun clearLogs() {
    dao.clearAllLogs()
  }

  companion object {
    fun buildSummary(counts: List<BracketTally>): DemographicSummary {
      val map = counts.associateBy { it.id }
      var maleTotal = 0
      var femaleTotal = 0
      var maxSingle = 0
      var largestCount = 0
      var largestLabel = "—"

      val rows = AgeBracket.entries.map { bracket ->
        val m = map[BracketTally.idFor(Gender.MALE, bracket)]?.count ?: 0
        val f = map[BracketTally.idFor(Gender.FEMALE, bracket)]?.count ?: 0
        maleTotal += m
        femaleTotal += f
        if (m > maxSingle) maxSingle = m
        if (f > maxSingle) maxSingle = f
        if (m > largestCount) {
          largestCount = m
          largestLabel = "M ${bracket.label}"
        }
        if (f > largestCount) {
          largestCount = f
          largestLabel = "F ${bracket.label}"
        }
        BracketRowSummary(bracket = bracket, maleCount = m, femaleCount = f)
      }

      return DemographicSummary(
        grandTotal = maleTotal + femaleTotal,
        maleTotal = maleTotal,
        femaleTotal = femaleTotal,
        maxBracketSingleGender = maxSingle,
        rows = rows,
        largestGroupLabel = if (largestCount > 0) largestLabel else "—",
      )
    }

    fun formatShareText(summary: DemographicSummary): String {
      val dateText = SimpleDateFormat("MMM d, yyyy • h:mm a", Locale.getDefault()).format(Date())
      return buildString {
        appendLine("DemoTally — Demographic Summary")
        appendLine(dateText)
        appendLine()
        appendLine(
          "Total: ${summary.grandTotal} | Male: ${summary.maleTotal} (${
            String.format(Locale.US, "%.1f", summary.malePercent)
          }%) | Female: ${summary.femaleTotal} (${
            String.format(Locale.US, "%.1f", summary.femalePercent)
          }%)"
        )
        appendLine()
        appendLine("Age Bracket, Male, Female, Total, Share%")
        summary.rows.forEach { row ->
          val pct = if (summary.grandTotal == 0) 0f
          else (row.total.toFloat() / summary.grandTotal.toFloat()) * 100f
          appendLine(
            "${row.bracket.label}, ${row.maleCount}, ${row.femaleCount}, ${row.total}, ${
              String.format(Locale.US, "%.1f", pct)
            }%"
          )
        }
      }
    }
  }
}
