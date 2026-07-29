package com.kardeiro.appdisabler.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.kardeiro.appdisabler.data.db.dao.ProfileDao
import com.kardeiro.appdisabler.data.db.entity.ProfileAppEntity
import com.kardeiro.appdisabler.data.db.entity.ProfileEntity

@Database(
    entities = [ProfileEntity::class, ProfileAppEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun profileDao(): ProfileDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "app_disabler.db"
                ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
            }
        }
    }
}
