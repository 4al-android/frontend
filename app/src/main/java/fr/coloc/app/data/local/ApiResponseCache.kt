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

@Entity(tableName = "api_response_cache", primaryKeys = ["sessionId", "url"])
internal data class CachedApiResponse(
    val sessionId: String,
    val url: String,
    val contentType: String?,
    val body: ByteArray,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is CachedApiResponse) return false
        return sessionId == other.sessionId &&
            url == other.url &&
            contentType == other.contentType &&
            body.contentEquals(other.body)
    }

    override fun hashCode(): Int {
        var result = sessionId.hashCode()
        result = 31 * result + url.hashCode()
        result = 31 * result + (contentType?.hashCode() ?: 0)
        result = 31 * result + body.contentHashCode()
        return result
    }
}

@Dao
internal interface CachedApiResponseDao {
    @Query("SELECT * FROM api_response_cache WHERE sessionId = :sessionId AND url = :url LIMIT 1")
    suspend fun find(sessionId: String, url: String): CachedApiResponse?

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
    suspend fun find(sessionId: String, url: String): CachedApiResponse? = dao.find(sessionId, url)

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
