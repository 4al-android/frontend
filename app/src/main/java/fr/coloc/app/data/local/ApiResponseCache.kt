package fr.coloc.app.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

@Entity(tableName = "api_response_cache", primaryKeys = ["sessionId", "url"])
internal data class CachedApiResponse(
    val sessionId: String,
    val url: String,
    val contentType: String?,
    val body: ByteArray,
)

@Dao
internal interface CachedApiResponseDao {
    @Query("SELECT * FROM api_response_cache WHERE sessionId = :sessionId AND url = :url LIMIT 1")
    fun observe(sessionId: String, url: String): Flow<CachedApiResponse?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(response: CachedApiResponse)

    @Query("DELETE FROM api_response_cache WHERE sessionId = :sessionId")
    suspend fun deleteSession(sessionId: String)
}

@Database(entities = [CachedApiResponse::class], version = 1, exportSchema = false)
internal abstract class ColocDatabase : RoomDatabase() {
    abstract fun cachedApiResponseDao(): CachedApiResponseDao

    companion object {
        fun create(context: Context): ColocDatabase =
            Room.databaseBuilder(context.applicationContext, ColocDatabase::class.java, "coloc-cache.db").build()
    }
}

internal class ApiResponseCacheRepository(private val dao: CachedApiResponseDao) {
    suspend fun find(sessionId: String, url: String): CachedApiResponse? = dao.observe(sessionId, url).first()

    suspend fun save(sessionId: String, url: String, contentType: String?, body: ByteArray) {
        dao.upsert(
            CachedApiResponse(
                sessionId = sessionId,
                url = url,
                contentType = contentType,
                body = body,
            ),
        )
    }

    suspend fun clearSession(sessionId: String) = dao.deleteSession(sessionId)
}
