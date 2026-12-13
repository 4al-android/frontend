package fr.coloc.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert

@Dao
internal interface ColocationDao {
    @Query("SELECT * FROM colocations LIMIT 1")
    suspend fun active(): ColocationEntity?

    @Query("SELECT * FROM colocations WHERE id = :id")
    suspend fun find(id: String): ColocationEntity?

    @Query("DELETE FROM colocations")
    suspend fun clear()

    @Query("DELETE FROM colocations WHERE id != :id")
    suspend fun deleteOthers(id: String)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(colocation: ColocationEntity)

    @Query("UPDATE colocations SET name = :name, myUserId = :myUserId WHERE id = :id")
    suspend fun updateIdentity(id: String, name: String, myUserId: String?)

    @Upsert
    suspend fun upsert(colocation: ColocationEntity)

    @Transaction
    suspend fun saveActive(id: String, name: String, myUserId: String?) {
        deleteOthers(id)
        insertIgnore(ColocationEntity(id, name, myUserId))
        updateIdentity(id, name, myUserId)
    }

    @Query("SELECT * FROM members WHERE colocationId = :colocationId ORDER BY firstName")
    suspend fun members(colocationId: String): List<MemberEntity>

    @Query("DELETE FROM members WHERE colocationId = :colocationId")
    suspend fun deleteMembers(colocationId: String)

    @Insert
    suspend fun insertMembers(members: List<MemberEntity>)

    @Transaction
    suspend fun replaceMembers(colocationId: String, members: List<MemberEntity>) {
        deleteMembers(colocationId)
        insertMembers(members)
    }
}

@Dao
internal interface FridgeDao {
    @Query("SELECT * FROM fridge_items WHERE colocationId = :colocationId")
    suspend fun items(colocationId: String): List<FridgeItemEntity>

    @Query("DELETE FROM fridge_items WHERE colocationId = :colocationId")
    suspend fun deleteAll(colocationId: String)

    @Upsert
    suspend fun upsert(items: List<FridgeItemEntity>)

    @Query("UPDATE fridge_items SET quantity = :quantity WHERE id = :id")
    suspend fun setQuantity(id: String, quantity: Int)

    @Query("DELETE FROM fridge_items WHERE id = :id")
    suspend fun delete(id: String)

    @Transaction
    suspend fun replaceAll(colocationId: String, items: List<FridgeItemEntity>) {
        deleteAll(colocationId)
        upsert(items)
    }
}

@Dao
internal interface ShoppingDao {
    @Query("SELECT * FROM shopping_items WHERE colocationId = :colocationId AND status = 'to_buy'")
    suspend fun toBuy(colocationId: String): List<ShoppingItemEntity>

    @Query("DELETE FROM shopping_items WHERE colocationId = :colocationId")
    suspend fun deleteAll(colocationId: String)

    @Upsert
    suspend fun upsert(items: List<ShoppingItemEntity>)

    @Query("DELETE FROM shopping_items WHERE id IN (:ids)")
    suspend fun delete(ids: List<String>)

    @Transaction
    suspend fun replaceAll(colocationId: String, items: List<ShoppingItemEntity>) {
        deleteAll(colocationId)
        upsert(items)
    }
}

@Dao
internal interface TaskDao {
    @Query("SELECT * FROM tasks WHERE colocationId = :colocationId AND dueAt >= :from AND dueAt < :to ORDER BY dueAt")
    suspend fun between(colocationId: String, from: String, to: String): List<TaskEntity>

    @Query(
        "SELECT * FROM tasks WHERE colocationId = :colocationId AND status IN ('done', 'skipped') " +
            "ORDER BY completedAt DESC",
    )
    suspend fun history(colocationId: String): List<TaskEntity>

    @Query("DELETE FROM tasks WHERE colocationId = :colocationId AND dueAt >= :from AND dueAt < :to")
    suspend fun deleteBetween(colocationId: String, from: String, to: String)

    @Upsert
    suspend fun upsert(tasks: List<TaskEntity>)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun delete(id: String)

    @Transaction
    suspend fun replaceBetween(colocationId: String, from: String, to: String, tasks: List<TaskEntity>) {
        deleteBetween(colocationId, from, to)
        upsert(tasks)
    }
}

@Dao
internal interface MessageDao {
    @Query("SELECT * FROM messages WHERE colocationId = :colocationId ORDER BY createdAt")
    suspend fun messages(colocationId: String): List<MessageEntity>

    @Query(
        "SELECT message_reads.* FROM message_reads JOIN messages ON messages.id = message_reads.messageId " +
            "WHERE messages.colocationId = :colocationId",
    )
    suspend fun reads(colocationId: String): List<MessageReadEntity>

    @Upsert
    suspend fun upsertMessages(messages: List<MessageEntity>)

    @Query("DELETE FROM message_reads WHERE messageId IN (:messageIds)")
    suspend fun deleteReads(messageIds: List<String>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertReads(reads: List<MessageReadEntity>)

    @Query("UPDATE messages SET deleted = 1, content = NULL WHERE id = :id")
    suspend fun markDeleted(id: String)

    @Transaction
    suspend fun save(messages: List<MessageEntity>, reads: List<MessageReadEntity>) {
        upsertMessages(messages)
        deleteReads(messages.map { it.id })
        insertReads(reads)
    }
}

@Dao
internal interface NotificationDao {
    @Query("SELECT * FROM notifications ORDER BY createdAt DESC")
    suspend fun all(): List<NotificationEntity>

    @Query("DELETE FROM notifications")
    suspend fun deleteAll()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(notifications: List<NotificationEntity>)

    @Query("UPDATE notifications SET readAt = :readAt WHERE id = :id AND readAt IS NULL")
    suspend fun markRead(id: String, readAt: String)

    @Query("UPDATE notifications SET readAt = :readAt WHERE readAt IS NULL")
    suspend fun markAllRead(readAt: String)

    @Transaction
    suspend fun replaceAll(notifications: List<NotificationEntity>) {
        deleteAll()
        insert(notifications)
    }
}
