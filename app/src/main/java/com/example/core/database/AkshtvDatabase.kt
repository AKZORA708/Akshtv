package com.example.core.database

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.domain.model.AccessType
import com.example.domain.model.MediaKind
import com.example.domain.model.OttContent
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "cached_content")
data class CachedContentEntity(
    @PrimaryKey val id: String,
    val bucket: String,
    val title: String,
    val description: String,
    val mediaType: String,
    val posterUrl: String?,
    val backdropUrl: String?,
    val streamUrl: String?,
    val releaseYear: Int,
    val rating: Double,
    val ratingSource: String,
    val accessType: String,
    val cachedAt: Long = System.currentTimeMillis()
) {
    fun toOttContent(): OttContent = OttContent(
        id = id,
        title = title,
        description = description,
        mediaType = MediaKind.safeParse(mediaType),
        posterUrl = posterUrl,
        backdropUrl = backdropUrl,
        streamUrl = streamUrl,
        releaseYear = releaseYear,
        rating = rating,
        ratingSource = ratingSource,
        accessType = AccessType.safeParse(accessType),
        rightsVerifiedFree = accessType == "FREE" && !streamUrl.isNullOrBlank()
    )
}

@Entity(tableName = "search_history")
data class SearchHistoryEntity(
    @PrimaryKey val query: String,
    val searchedAt: Long = System.currentTimeMillis()
)

@Dao
interface AkshtvDao {
    @Query("SELECT * FROM cached_content WHERE bucket = :bucket ORDER BY cachedAt DESC")
    fun observeByBucket(bucket: String): Flow<List<CachedContentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<CachedContentEntity>)

    @Query("DELETE FROM cached_content WHERE bucket = :bucket")
    suspend fun clearBucket(bucket: String)

    @Query("SELECT * FROM search_history ORDER BY searchedAt DESC LIMIT 12")
    fun observeSearchHistory(): Flow<List<SearchHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSearchQuery(entry: SearchHistoryEntity)

    @Query("DELETE FROM search_history WHERE query = :query")
    suspend fun deleteSearchQuery(query: String)

    @Query("DELETE FROM search_history")
    suspend fun clearSearchHistory()
}

@Database(
    entities = [CachedContentEntity::class, SearchHistoryEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AkshtvDatabase : RoomDatabase() {
    abstract fun dao(): AkshtvDao

    companion object {
        @Volatile
        private var instance: AkshtvDatabase? = null

        fun getInstance(context: Context): AkshtvDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AkshtvDatabase::class.java,
                    "akshtv_cache.db"
                ).fallbackToDestructiveMigration(dropAllTables = true).build().also { instance = it }
            }
    }
}
