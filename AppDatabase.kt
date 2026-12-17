package ru.bmz.zayavki.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [Request::class, StatusHistory::class, Comment::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun requestDao(): RequestDao
    abstract fun historyDao(): StatusHistoryDao
    abstract fun commentDao(): CommentDao
}
