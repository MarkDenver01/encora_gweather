package io.dev.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import io.dev.data.local.dao.SessionDao
import io.dev.data.local.dao.UserDao
import io.dev.data.local.dao.WeatherHistoryDao
import io.dev.data.local.entity.SessionEntity
import io.dev.data.local.entity.UserEntity
import io.dev.data.local.entity.WeatherHistoryEntity

@Database(
    entities = [WeatherHistoryEntity::class,
        UserEntity::class,
        SessionEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun weatherHistoryDao(): WeatherHistoryDao

    abstract fun userDao(): UserDao
    abstract fun sessionDao(): SessionDao
}