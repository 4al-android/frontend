package fr.coloc.app.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "colocations")
internal data class ColocationEntity(
    @PrimaryKey val id: String,
    val name: String,
    val myUserId: String?,
    val addressLine: String = "",
    val postalCode: String = "",
    val city: String = "",
    val inviteCode: String = "",
    val isPublic: Boolean = false,
    val membersCount: Int = 0,
    val tasksPerWeek: Int = 0,
    val expensesMonthCents: Long = 0,
)

@Entity(
    tableName = "members",
    primaryKeys = ["colocationId", "userId"],
    foreignKeys = [ForeignKey(ColocationEntity::class, ["id"], ["colocationId"], onDelete = ForeignKey.CASCADE)],
)
internal data class MemberEntity(
    val colocationId: String,
    val userId: String,
    val firstName: String,
    val roomLabel: String?,
    val presence: String?,
    val avatarUrl: String?,
)

@Entity(
    tableName = "fridge_items",
    foreignKeys = [ForeignKey(ColocationEntity::class, ["id"], ["colocationId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("colocationId")],
)
internal data class FridgeItemEntity(
    @PrimaryKey val id: String,
    val colocationId: String,
    val name: String,
    val category: String,
    val quantity: Int,
    val unit: String,
    val ownerId: String?,
    val ownerName: String?,
    val daysLeft: Int?,
    val lowStock: Boolean,
)

@Entity(
    tableName = "shopping_items",
    foreignKeys = [ForeignKey(ColocationEntity::class, ["id"], ["colocationId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("colocationId")],
)
internal data class ShoppingItemEntity(
    @PrimaryKey val id: String,
    val colocationId: String,
    val name: String,
    val category: String,
    val quantity: String,
    val unit: String,
    val status: String,
    val estimatedPriceCents: Int?,
    val addedByName: String,
    val addedByAvatarUrl: String?,
)

@Entity(
    tableName = "tasks",
    foreignKeys = [ForeignKey(ColocationEntity::class, ["id"], ["colocationId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("colocationId"), Index("dueAt")],
)
internal data class TaskEntity(
    @PrimaryKey val id: String,
    val colocationId: String,
    val title: String,
    val icon: String?,
    val dueAt: String,
    val dueLabel: String,
    val status: String,
    val completedAt: String?,
    val assigneeId: String,
    val assigneeName: String,
    val estimatedMinutes: Int?,
    val recurrenceLabel: String?,
)

@Entity(
    tableName = "messages",
    foreignKeys = [ForeignKey(ColocationEntity::class, ["id"], ["colocationId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("colocationId", "createdAt")],
)
internal data class MessageEntity(
    @PrimaryKey val id: String,
    val colocationId: String,
    val type: String,
    val senderId: String?,
    val senderName: String?,
    val senderAvatarUrl: String?,
    val content: String?,
    val createdAt: String,
    val attachmentUrl: String?,
    val sharedSummary: String?,
    val replyExcerpt: String?,
    val edited: Boolean,
    val deleted: Boolean,
)

@Entity(
    tableName = "message_reads",
    primaryKeys = ["messageId", "userId"],
    foreignKeys = [ForeignKey(MessageEntity::class, ["id"], ["messageId"], onDelete = ForeignKey.CASCADE)],
)
internal data class MessageReadEntity(
    val messageId: String,
    val userId: String,
)

@Entity(tableName = "notifications", indices = [Index("createdAt")])
internal data class NotificationEntity(
    @PrimaryKey val id: String,
    val type: String,
    val title: String,
    val body: String,
    val createdAt: String,
    val readAt: String?,
)
