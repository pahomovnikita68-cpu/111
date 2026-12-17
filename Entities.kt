package ru.bmz.zayavki.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "requests")
data class Request(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val category: String,
    val priority: Int,
    val department: String,
    val status: String = "Новая",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "status_history",
    foreignKeys = [ForeignKey(
        entity = Request::class,
        parentColumns = ["id"],
        childColumns = ["requestId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("requestId")]
)
data class StatusHistory(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val requestId: Long,
    val status: String,
    val changedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "comments",
    foreignKeys = [ForeignKey(
        entity = Request::class,
        parentColumns = ["id"],
        childColumns = ["requestId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("requestId")]
)
data class Comment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val requestId: Long,
    val text: String,
    val createdAt: Long = System.currentTimeMillis()
)

data class StatusCount(val status: String, val count: Int)
