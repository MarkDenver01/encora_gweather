package io.dev.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import io.dev.data.local.entity.WeatherHistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WeatherHistoryDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(data: WeatherHistoryEntity)

    @Query("SELECT * FROM weather_history ORDER BY fetchedAtEpochSec DESC")
    fun observeAll(): Flow<List<WeatherHistoryEntity>>
}