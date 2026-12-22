package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities = [TallyCountEntity::class, TallyLogEntity::class],
  version = 1,
  exportSchema = false,
)
abstract class TallyDatabase : RoomDatabase() {
  abstract fun tallyDao(): TallyDao

  companion object {
    @Volatile
    private var instance: TallyDatabase? = null

    fun getInstance(context: Context): TallyDatabase {
      return instance ?: synchronized(this) {
        instance ?: Room.databaseBuilder(
          context.applicationContext,
          TallyDatabase::class.java,
          "demo_tally.db",
        ).build().also { instance = it }
      }
    }
  }
}
