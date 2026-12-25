package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ProfileEntity::class,
        DailyStepsEntity::class,
        AchievementEntity::class,
        SettingEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SteppyDatabase : RoomDatabase() {
    abstract fun steppyDao(): SteppyDao

    companion object {
        @Volatile
        private var INSTANCE: SteppyDatabase? = null

        fun getInstance(context: Context): SteppyDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SteppyDatabase::class.java,
                    "steppybara.db"
                ).build().also { INSTANCE = it }
            }
    }
}
