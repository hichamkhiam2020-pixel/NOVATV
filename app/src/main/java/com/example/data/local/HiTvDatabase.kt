package com.example.data.local

import android.content.Context
import androidx.paging.PagingSource
import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import com.example.data.model.ChannelItem
import com.example.data.model.CountrySummary
import com.example.data.model.MovieItem
import com.example.data.model.RecentlyWatchedItem
import kotlinx.coroutines.flow.Flow

@Entity(
    tableName = "channels",
    indices = [
        Index(value = ["enabled", "sortOrder"]),
        Index(value = ["enabled", "streamStatus", "sortOrder"]),
        Index(value = ["enabled", "country", "streamStatus", "sortOrder"]),
        Index(value = ["enabled", "category", "sortOrder"]),
        Index(value = ["enabled", "isPopular"]),
        Index(value = ["enabled", "broadcasterGroup"]),
        Index(value = ["name"]),
        Index(value = ["searchKey"]),
    ],
)
data class ChannelEntity(
    @PrimaryKey val id: String,
    val name: String,
    val logo: String,
    val country: String,
    val category: String,
    val streamType: String,
    val url: String,
    val enabled: Boolean,
    val broadcasterGroup: String,
    val isPopular: Boolean,
    val isPaidAuthRequired: Boolean,
    val streamStatus: String,
    val searchKey: String,
    val sortOrder: Int,
)

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val channelId: String,
    val addedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "recently_watched")
data class RecentlyWatchedEntity(
    @PrimaryKey val id: String,
    val name: String,
    val logo: String,
    val category: String,
    val streamType: String,
    val url: String,
    val isMovie: Boolean,
    val watchedAt: Long = System.currentTimeMillis(),
) {
    fun toModel(): RecentlyWatchedItem = RecentlyWatchedItem(
        id = id,
        name = name,
        logo = logo,
        category = category,
        streamType = streamType,
        url = url,
        isMovie = isMovie,
        watchedAt = watchedAt,
    )
}

@Entity(
    tableName = "movies",
    indices = [
        Index(value = ["region"]),
        Index(value = ["genre"]),
    ],
)
data class MovieEntity(
    @PrimaryKey val id: String,
    val title: String,
    val titleAr: String,
    val posterUrl: String,
    val genre: String,
    val region: String,
    val year: Int,
    val durationMin: Int,
    val rating: String,
    val synopsisAr: String,
    val synopsisFr: String,
    val streamUrl: String,
    val streamType: String,
    val isFeatured: Boolean,
    val isTestPreview: Boolean,
) {
    fun toModel(): MovieItem = MovieItem(
        id = id,
        title = title,
        titleAr = titleAr,
        posterUrl = posterUrl,
        genre = genre,
        region = region,
        year = year,
        durationMin = durationMin,
        rating = rating,
        synopsisAr = synopsisAr,
        synopsisFr = synopsisFr,
        streamUrl = streamUrl,
        streamType = streamType,
        isFeatured = isFeatured,
        isTestPreview = isTestPreview,
    )
}

data class ChannelDbRow(
    val id: String,
    val name: String,
    val logo: String,
    val country: String,
    val category: String,
    val streamType: String,
    val url: String,
    val enabled: Boolean,
    val broadcasterGroup: String,
    val isPopular: Boolean,
    val isPaidAuthRequired: Boolean,
    val streamStatus: String,
    @ColumnInfo(name = "isFavorite") val isFavorite: Boolean,
) {
    fun toModel(): ChannelItem = ChannelItem(
        id = id,
        name = name,
        logo = logo,
        country = country,
        category = category,
        streamType = streamType,
        url = url,
        enabled = enabled,
        isFavorite = isFavorite,
        broadcasterGroup = broadcasterGroup,
        isPopular = isPopular,
        isPaidAuthRequired = isPaidAuthRequired,
        streamStatus = streamStatus,
    )
}

data class CategoryCountRow(
    val category: String,
    val channelCount: Int,
)

@Dao
interface HiTvChannelDao {

    @Query(
        """
        SELECT c.id, c.name, c.logo, c.country, c.category, c.streamType, c.url, c.enabled,
               c.broadcasterGroup, c.isPopular, c.isPaidAuthRequired, c.streamStatus,
               CASE WHEN f.channelId IS NOT NULL THEN 1 ELSE 0 END AS isFavorite
        FROM channels c
        LEFT JOIN favorites f ON f.channelId = c.id
        WHERE c.enabled = 1
          AND (:hideBroken = 0 OR c.streamStatus != 'UNAVAILABLE')
          AND (:country IS NULL OR LOWER(c.country) = LOWER(:country))
          AND (:category IS NULL OR LOWER(c.category) = LOWER(:category))
          AND (:favoritesOnly = 0 OR f.channelId IS NOT NULL)
          AND (:query IS NULL OR c.searchKey LIKE '%' || :query || '%')
        ORDER BY
          CASE WHEN LOWER(c.country) IN ('morocco', 'maroc', 'المغرب', 'ma') THEN 0 ELSE 1 END,
          CASE WHEN UPPER(c.broadcasterGroup) = 'SNRT' THEN 0 ELSE 1 END,
          CASE WHEN c.streamStatus = 'VERIFIED_LIVE' THEN 0 WHEN c.streamStatus = 'NOT_CONFIGURED' THEN 1 ELSE 2 END,
          c.sortOrder ASC,
          c.name COLLATE NOCASE ASC
        """
    )
    fun pagingChannels(
        country: String?,
        category: String?,
        favoritesOnly: Boolean,
        hideBroken: Boolean,
        query: String?,
    ): PagingSource<Int, ChannelDbRow>

    @Query(
        """
        SELECT c.id, c.name, c.logo, c.country, c.category, c.streamType, c.url, c.enabled,
               c.broadcasterGroup, c.isPopular, c.isPaidAuthRequired, c.streamStatus,
               CASE WHEN f.channelId IS NOT NULL THEN 1 ELSE 0 END AS isFavorite
        FROM channels c
        LEFT JOIN favorites f ON f.channelId = c.id
        WHERE c.enabled = 1
          AND c.streamStatus != 'UNAVAILABLE'
          AND LOWER(c.country) IN ('morocco', 'maroc', 'المغرب', 'ma')
        ORDER BY
          CASE WHEN UPPER(c.broadcasterGroup) = 'SNRT' THEN 0 ELSE 1 END,
          CASE WHEN c.streamStatus = 'VERIFIED_LIVE' THEN 0 WHEN c.url != '' THEN 1 ELSE 2 END,
          c.sortOrder ASC
        LIMIT 30
        """
    )
    fun observeMoroccoChannels(): Flow<List<ChannelDbRow>>

    @Query(
        """
        SELECT c.id, c.name, c.logo, c.country, c.category, c.streamType, c.url, c.enabled,
               c.broadcasterGroup, c.isPopular, c.isPaidAuthRequired, c.streamStatus,
               CASE WHEN f.channelId IS NOT NULL THEN 1 ELSE 0 END AS isFavorite
        FROM channels c
        LEFT JOIN favorites f ON f.channelId = c.id
        WHERE c.enabled = 1 AND c.streamStatus != 'UNAVAILABLE' AND c.isPopular = 1
        ORDER BY c.sortOrder ASC
        LIMIT 20
        """
    )
    fun observePopularChannels(): Flow<List<ChannelDbRow>>

    @Query(
        """
        SELECT c.id, c.name, c.logo, c.country, c.category, c.streamType, c.url, c.enabled,
               c.broadcasterGroup, c.isPopular, c.isPaidAuthRequired, c.streamStatus,
               CASE WHEN f.channelId IS NOT NULL THEN 1 ELSE 0 END AS isFavorite
        FROM channels c
        LEFT JOIN favorites f ON f.channelId = c.id
        WHERE c.enabled = 1 AND c.streamStatus != 'UNAVAILABLE' AND LOWER(c.category) = LOWER(:category)
        ORDER BY
          CASE WHEN c.streamStatus = 'VERIFIED_LIVE' THEN 0 WHEN c.url != '' THEN 1 ELSE 2 END,
          c.sortOrder ASC
        LIMIT 25
        """
    )
    fun observeByCategory(category: String): Flow<List<ChannelDbRow>>

    @Query(
        """
        SELECT c.id, c.name, c.logo, c.country, c.category, c.streamType, c.url, c.enabled,
               c.broadcasterGroup, c.isPopular, c.isPaidAuthRequired, c.streamStatus,
               CASE WHEN f.channelId IS NOT NULL THEN 1 ELSE 0 END AS isFavorite
        FROM channels c
        LEFT JOIN favorites f ON f.channelId = c.id
        WHERE c.enabled = 1 AND c.streamStatus != 'UNAVAILABLE' AND c.url != ''
        ORDER BY
          CASE WHEN c.streamStatus = 'VERIFIED_LIVE' THEN 0 ELSE 1 END,
          c.sortOrder ASC
        LIMIT 12
        """
    )
    fun observePlayableChannels(): Flow<List<ChannelDbRow>>

    @Query(
        """
        SELECT country, COUNT(*) AS channelCount
        FROM channels
        WHERE enabled = 1 AND streamStatus != 'UNAVAILABLE' AND country != ''
        GROUP BY country
        ORDER BY
          CASE
            WHEN LOWER(country) IN ('morocco', 'maroc', 'المغرب', 'ma') THEN 0
            WHEN LOWER(country) = 'france' THEN 1
            WHEN LOWER(country) = 'germany' THEN 2
            WHEN LOWER(country) = 'spain' THEN 3
            ELSE 4
          END,
          channelCount DESC,
          country COLLATE NOCASE ASC
        """
    )
    fun observeCountries(): Flow<List<CountrySummary>>

    @Query(
        """
        SELECT category, COUNT(*) AS channelCount
        FROM channels
        WHERE enabled = 1 AND streamStatus != 'UNAVAILABLE'
        GROUP BY category
        """
    )
    fun observeCategoryCounts(): Flow<List<CategoryCountRow>>

    @Query("SELECT COUNT(*) FROM channels WHERE enabled = 1 AND streamStatus != 'UNAVAILABLE'")
    fun observeEnabledCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM channels WHERE enabled = 1 AND streamStatus = 'UNAVAILABLE'")
    fun observeBrokenCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM channels")
    suspend fun getTotalRowCount(): Int

    @Query("SELECT id FROM channels WHERE enabled = 1 AND streamStatus != 'UNAVAILABLE' ORDER BY sortOrder ASC LIMIT 500")
    suspend fun getOrderedChannelIds(): List<String>

    @Query(
        """
        SELECT c.id, c.name, c.logo, c.country, c.category, c.streamType, c.url, c.enabled,
               c.broadcasterGroup, c.isPopular, c.isPaidAuthRequired, c.streamStatus,
               CASE WHEN f.channelId IS NOT NULL THEN 1 ELSE 0 END AS isFavorite
        FROM channels c
        LEFT JOIN favorites f ON f.channelId = c.id
        WHERE c.id = :id
        LIMIT 1
        """
    )
    fun observeChannelById(id: String): Flow<ChannelDbRow?>

    @Query("UPDATE channels SET streamStatus = :status WHERE id = :channelId")
    suspend fun updateChannelStatus(channelId: String, status: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChannel(channel: ChannelEntity)

    @Query("DELETE FROM channels WHERE id = :channelId")
    suspend fun deleteChannelById(channelId: String)

    @Query("DELETE FROM channels WHERE streamStatus = 'UNAVAILABLE'")
    suspend fun deleteBrokenChannels(): Int

    @Query(
        """
        SELECT * FROM channels
        WHERE enabled = 1 AND url != ''
          AND (:country IS NULL OR LOWER(country) = LOWER(:country))
          AND streamStatus != 'UNAVAILABLE'
        ORDER BY
          CASE WHEN LOWER(country) IN ('morocco', 'maroc', 'المغرب', 'ma') THEN 0 ELSE 1 END,
          CASE WHEN streamStatus = 'NOT_CONFIGURED' THEN 0 ELSE 1 END,
          sortOrder ASC
        LIMIT :maxCount
        """
    )
    suspend fun getChannelsWithUrls(country: String? = null, maxCount: Int = 60): List<ChannelEntity>

    @Query(
        """
        SELECT * FROM channels
        WHERE enabled = 1 AND url != '' AND streamStatus = 'UNAVAILABLE'
        ORDER BY sortOrder ASC
        LIMIT :maxCount
        """
    )
    suspend fun getBrokenChannels(maxCount: Int = 60): List<ChannelEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBatch(items: List<ChannelEntity>)

    @Transaction
    suspend fun insertBatchInChunks(items: List<ChannelEntity>, batchSize: Int = 400) {
        var idx = 0
        while (idx < items.size) {
            val end = minOf(idx + batchSize, items.size)
            insertBatch(items.subList(idx, end))
            idx = end
        }
    }

    @Query("DELETE FROM channels")
    suspend fun deleteAllChannels()

    @Transaction
    suspend fun replaceAllChannels(items: List<ChannelEntity>, batchSize: Int = 400) {
        deleteAllChannels()
        var idx = 0
        while (idx < items.size) {
            val end = minOf(idx + batchSize, items.size)
            insertBatch(items.subList(idx, end))
            idx = end
        }
    }
}

@Dao
interface HiTvFavoriteDao {
    @Query("SELECT COUNT(*) FROM favorites")
    fun observeFavoriteCount(): Flow<Int>

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE channelId = :channelId)")
    suspend fun isFavorite(channelId: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(entity: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE channelId = :channelId")
    suspend fun removeFavorite(channelId: String)

    @Transaction
    suspend fun toggleFavorite(channelId: String) {
        if (isFavorite(channelId)) removeFavorite(channelId) else addFavorite(FavoriteEntity(channelId))
    }
}

@Dao
interface RecentlyWatchedDao {
    @Query("SELECT * FROM recently_watched ORDER BY watchedAt DESC LIMIT 15")
    fun observeRecent(): Flow<List<RecentlyWatchedEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun record(item: RecentlyWatchedEntity)
}

@Dao
interface MovieDao {
    @Query("SELECT * FROM movies ORDER BY isFeatured DESC, year DESC")
    fun observeAll(): Flow<List<MovieEntity>>

    @Query("SELECT * FROM movies WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<MovieEntity?>

    @Query("SELECT COUNT(*) FROM movies")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<MovieEntity>)
}

@Database(
    entities = [
        ChannelEntity::class,
        FavoriteEntity::class,
        RecentlyWatchedEntity::class,
        MovieEntity::class,
    ],
    version = 3,
    exportSchema = false,
)
abstract class HiTvDatabase : RoomDatabase() {
    abstract fun channelDao(): HiTvChannelDao
    abstract fun favoriteDao(): HiTvFavoriteDao
    abstract fun recentlyWatchedDao(): RecentlyWatchedDao
    abstract fun movieDao(): MovieDao

    companion object {
        @Volatile
        private var INSTANCE: HiTvDatabase? = null

        fun getInstance(context: Context): HiTvDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    HiTvDatabase::class.java,
                    "hitv_catalog.db",
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
