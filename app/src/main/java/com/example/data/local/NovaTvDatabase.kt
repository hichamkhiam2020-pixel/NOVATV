package com.example.data.local

import android.content.Context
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
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Entity(
    tableName = "cached_channels",
    indices = [
        Index(value = ["isMorocco"]),
        Index(value = ["isArabic"]),
        Index(value = ["isBeinMena"]),
        Index(value = ["categoryKey"]),
        Index(value = ["countryCode"]),
        Index(value = ["language"]),
        Index(value = ["availability"]),
    ],
)
data class CachedChannelEntity(
    @PrimaryKey val id: String,
    val name: String,
    val logoUrl: String?,
    val streamUrl: String,
    val categoryKey: String,
    val rawGroupTitle: String,
    val countryCode: String,
    val countryName: String,
    val language: String,
    val isHttps: Boolean,
    val availability: String,
    val nameArabic: String? = null,
    val streamQuality: String? = null,
    val isMorocco: Boolean = false,
    val isArabic: Boolean = false,
    val isBeinMena: Boolean = false,
    val isOfficialBroadcaster: Boolean = false,
    val isAuthorizedForRedistribution: Boolean = false,
    val isVodOrDelayed: Boolean = false,
    val sportsSubCategory: String = "other",
    val arabicSubCategory: String = "entertainment",
    val rightsNote: String? = null,
    val officialWebUrl: String? = null,
    val officialAppPackage: String? = null,
    val sourceReferer: String? = null,
    val sourceUserAgent: String? = null,
    val lastCheckedMillis: Long = 0L,
    val liveProgramDateTimeMillis: Long? = null,
    val statusDetail: String? = null,
)

@Entity(tableName = "favorite_channels")
data class FavoriteChannelEntity(
    @PrimaryKey val id: String,
    val name: String,
    val logoUrl: String?,
    val streamUrl: String,
    val categoryKey: String,
    val rawGroupTitle: String,
    val countryCode: String,
    val countryName: String,
    val language: String,
    val isHttps: Boolean,
    val addedAtMillis: Long = System.currentTimeMillis(),
    val nameArabic: String? = null,
    val streamQuality: String? = null,
    val isMorocco: Boolean = false,
    val isArabic: Boolean = false,
    val isBeinMena: Boolean = false,
    val isOfficialBroadcaster: Boolean = false,
    val isAuthorizedForRedistribution: Boolean = false,
    val officialWebUrl: String? = null,
    val officialAppPackage: String? = null,
    val sourceReferer: String? = null,
    val sourceUserAgent: String? = null,
    val availability: String = "PLAYABLE_UNVERIFIED",
)

@Dao
interface ChannelDao {
    @Query("SELECT * FROM cached_channels")
    suspend fun getAllCached(): List<CachedChannelEntity>

    @Query("SELECT * FROM cached_channels LIMIT :limit OFFSET :offset")
    suspend fun getPage(limit: Int, offset: Int): List<CachedChannelEntity>

    @Query("DELETE FROM cached_channels")
    suspend fun clearCached()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<CachedChannelEntity>)

    @Transaction
    suspend fun replaceCatalogInBatches(items: List<CachedChannelEntity>, batchSize: Int = 500) {
        clearCached()
        items.chunked(batchSize).forEach { chunk ->
            insertAll(chunk)
        }
    }

    @Query(
        """
        UPDATE cached_channels
        SET availability = :availability,
            streamQuality = COALESCE(:streamQuality, streamQuality),
            isVodOrDelayed = :isVodOrDelayed,
            liveProgramDateTimeMillis = :liveProgramDateTimeMillis,
            statusDetail = :statusDetail,
            lastCheckedMillis = :checkedAtMillis
        WHERE id = :channelId
        """
    )
    suspend fun updateLiveStatus(
        channelId: String,
        availability: String,
        streamQuality: String?,
        isVodOrDelayed: Boolean,
        liveProgramDateTimeMillis: Long?,
        statusDetail: String?,
        checkedAtMillis: Long,
    )

    @Query("SELECT COUNT(*) FROM cached_channels")
    fun observeCachedCount(): Flow<Int>
}

@Dao
interface FavoriteChannelDao {
    @Query("SELECT * FROM favorite_channels ORDER BY addedAtMillis DESC")
    fun observeAll(): Flow<List<FavoriteChannelEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: FavoriteChannelEntity)

    @Query("DELETE FROM favorite_channels WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_channels WHERE id = :id)")
    suspend fun exists(id: String): Boolean
}

@Database(
    entities = [CachedChannelEntity::class, FavoriteChannelEntity::class],
    version = 3,
    exportSchema = false,
)
abstract class NovaTvDatabase : RoomDatabase() {
    abstract fun channelDao(): ChannelDao
    abstract fun favoriteChannelDao(): FavoriteChannelDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE cached_channels ADD COLUMN nameArabic TEXT")
                db.execSQL("ALTER TABLE cached_channels ADD COLUMN streamQuality TEXT")
                db.execSQL("ALTER TABLE cached_channels ADD COLUMN isMorocco INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE cached_channels ADD COLUMN isBeinMena INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE cached_channels ADD COLUMN isOfficialBroadcaster INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE cached_channels ADD COLUMN isVodOrDelayed INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE cached_channels ADD COLUMN officialWebUrl TEXT")
                db.execSQL("ALTER TABLE cached_channels ADD COLUMN officialAppPackage TEXT")
                db.execSQL("ALTER TABLE cached_channels ADD COLUMN sourceReferer TEXT")
                db.execSQL("ALTER TABLE cached_channels ADD COLUMN sourceUserAgent TEXT")
                db.execSQL("ALTER TABLE cached_channels ADD COLUMN lastCheckedMillis INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE cached_channels ADD COLUMN liveProgramDateTimeMillis INTEGER")
                db.execSQL("ALTER TABLE cached_channels ADD COLUMN statusDetail TEXT")

                db.execSQL("ALTER TABLE favorite_channels ADD COLUMN nameArabic TEXT")
                db.execSQL("ALTER TABLE favorite_channels ADD COLUMN streamQuality TEXT")
                db.execSQL("ALTER TABLE favorite_channels ADD COLUMN isMorocco INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE favorite_channels ADD COLUMN isBeinMena INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE favorite_channels ADD COLUMN isOfficialBroadcaster INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE favorite_channels ADD COLUMN officialWebUrl TEXT")
                db.execSQL("ALTER TABLE favorite_channels ADD COLUMN officialAppPackage TEXT")
                db.execSQL("ALTER TABLE favorite_channels ADD COLUMN sourceReferer TEXT")
                db.execSQL("ALTER TABLE favorite_channels ADD COLUMN sourceUserAgent TEXT")
                db.execSQL("ALTER TABLE favorite_channels ADD COLUMN availability TEXT NOT NULL DEFAULT 'UNVERIFIED'")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE cached_channels ADD COLUMN isArabic INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE cached_channels ADD COLUMN isAuthorizedForRedistribution INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE cached_channels ADD COLUMN sportsSubCategory TEXT NOT NULL DEFAULT 'other'")
                db.execSQL("ALTER TABLE cached_channels ADD COLUMN arabicSubCategory TEXT NOT NULL DEFAULT 'entertainment'")
                db.execSQL("ALTER TABLE cached_channels ADD COLUMN rightsNote TEXT")

                db.execSQL("ALTER TABLE favorite_channels ADD COLUMN isArabic INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE favorite_channels ADD COLUMN isAuthorizedForRedistribution INTEGER NOT NULL DEFAULT 0")

                db.execSQL("CREATE INDEX IF NOT EXISTS index_cached_channels_isMorocco ON cached_channels(isMorocco)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_cached_channels_isArabic ON cached_channels(isArabic)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_cached_channels_isBeinMena ON cached_channels(isBeinMena)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_cached_channels_categoryKey ON cached_channels(categoryKey)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_cached_channels_countryCode ON cached_channels(countryCode)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_cached_channels_language ON cached_channels(language)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_cached_channels_availability ON cached_channels(availability)")
            }
        }

        @Volatile
        private var INSTANCE: NovaTvDatabase? = null

        fun getInstance(context: Context): NovaTvDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NovaTvDatabase::class.java,
                    "novatv_database.db",
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
