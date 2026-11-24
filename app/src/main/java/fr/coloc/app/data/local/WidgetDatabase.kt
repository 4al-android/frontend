package fr.coloc.app.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "widget_cards")
internal class SavedWidgetCard(@PrimaryKey val kind: String, val session: String, val content: String)

@Dao
internal interface WidgetCardDao {
    @Query("SELECT * FROM widget_cards WHERE kind = :kind")
    fun observe(kind: String): Flow<SavedWidgetCard?>

    @Query("DELETE FROM widget_cards WHERE kind = :kind")
    suspend fun remove(kind: String)

    @Upsert
    suspend fun put(card: SavedWidgetCard)
}

@Database(entities = [SavedWidgetCard::class], version = 1, exportSchema = false)
internal abstract class WidgetDatabase : RoomDatabase() {
    abstract fun cards(): WidgetCardDao
}
