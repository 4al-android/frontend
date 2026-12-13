package fr.coloc.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ColocationEntity::class,
        MemberEntity::class,
        FridgeItemEntity::class,
        ShoppingItemEntity::class,
        TaskEntity::class,
        MessageEntity::class,
        MessageReadEntity::class,
        NotificationEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
internal abstract class ColocDatabase : RoomDatabase() {
    abstract fun colocations(): ColocationDao
    abstract fun fridge(): FridgeDao
    abstract fun shopping(): ShoppingDao
    abstract fun tasks(): TaskDao
    abstract fun messages(): MessageDao
    abstract fun notifications(): NotificationDao

    companion object {
        fun create(context: Context): ColocDatabase =
            Room.databaseBuilder(context.applicationContext, ColocDatabase::class.java, "coloc-cache.db")
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()
    }
}
