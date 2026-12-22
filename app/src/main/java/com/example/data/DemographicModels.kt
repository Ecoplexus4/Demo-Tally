package com.example.data

enum class Gender(val dbKey: String, val label: String) {
  MALE("MALE", "Male"),
  FEMALE("FEMALE", "Female");

  companion object {
    fun fromKey(key: String): Gender =
      entries.firstOrNull { it.dbKey == key } ?: MALE
  }
}

enum class AgeBracket(
  val key: String,
  val label: String,
  val sortOrder: Int,
) {
  AGE_0_4("0_4", "0-4", 0),
  AGE_5_14("5_14", "5-14", 1),
  AGE_15_24("15_24", "15-24", 2),
  AGE_25_34("25_34", "25-34", 3),
  AGE_35_44("35_44", "35-44", 4),
  AGE_45_54("45_54", "45-54", 5),
  AGE_55_64("55_64", "55-64", 6),
  AGE_65_PLUS("65_PLUS", "65+", 7);

  companion object {
    fun fromKey(key: String): AgeBracket =
      entries.firstOrNull { it.key == key } ?: AGE_0_4
  }
}

enum class LogSource(val dbKey: String) {
  TAP("TAP"),
  MANUAL_ADD("MANUAL_ADD"),
  MANUAL_REMOVE("MANUAL_REMOVE"),
  SET_EXACT("SET_EXACT"),
  RESET_BRACKET("RESET_BRACKET"),
  RESET_ALL("RESET_ALL"),
  UNDO("UNDO");

  val isManual: Boolean
    get() = this == MANUAL_ADD || this == MANUAL_REMOVE || this == SET_EXACT || this == RESET_BRACKET || this == RESET_ALL

  companion object {
    fun fromKey(key: String): LogSource =
      entries.firstOrNull { it.dbKey == key } ?: TAP
  }
}

data class BracketTally(
  val id: String,
  val gender: Gender,
  val bracket: AgeBracket,
  val count: Int,
  val updatedAt: Long,
) {
  companion object {
    fun idFor(gender: Gender, bracket: AgeBracket): String = "${gender.dbKey}_${bracket.key}"
  }
}

data class LogEntry(
  val id: Long,
  val gender: Gender?,
  val bracket: AgeBracket?,
  val delta: Int,
  val previousCount: Int,
  val newCount: Int,
  val source: LogSource,
  val note: String,
  val timestamp: Long,
  val canUndo: Boolean,
)

data class BracketRowSummary(
  val bracket: AgeBracket,
  val maleCount: Int,
  val femaleCount: Int,
) {
  val total: Int get() = maleCount + femaleCount
}

data class DemographicSummary(
  val grandTotal: Int = 0,
  val maleTotal: Int = 0,
  val femaleTotal: Int = 0,
  val maxBracketSingleGender: Int = 0,
  val rows: List<BracketRowSummary> = AgeBracket.entries.map { BracketRowSummary(it, 0, 0) },
  val largestGroupLabel: String = "—",
) {
  val malePercent: Float
    get() = if (grandTotal == 0) 0f else (maleTotal.toFloat() / grandTotal.toFloat()) * 100f

  val femalePercent: Float
    get() = if (grandTotal == 0) 0f else (femaleTotal.toFloat() / grandTotal.toFloat()) * 100f
}
