package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tally_counts")
data class TallyCountEntity(
  @PrimaryKey val id: String,
  val gender: String,
  val bracketKey: String,
  val sortOrder: Int,
  val count: Int,
  val updatedAt: Long,
)

@Entity(tableName = "tally_logs")
data class TallyLogEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val gender: String,
  val bracketKey: String,
  val delta: Int,
  val previousCount: Int,
  val newCount: Int,
  val source: String,
  val note: String = "",
  val timestamp: Long = System.currentTimeMillis(),
)
