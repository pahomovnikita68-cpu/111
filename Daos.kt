package ru.bmz.zayavki.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RequestDao {
    @Query("SELECT * FROM requests WHERE (:status IS NULL OR status = :status) ORDER BY createdAt DESC")
    fun observe(status: String?): Flow<List<Request>>

    @Query("SELECT * FROM requests WHERE id = :id")
    fun observeById(id: Long): Flow<Request?>

    @Query("SELECT status, COUNT(*) AS count FROM requests GROUP BY status")
    fun observeStats(): Flow<List<StatusCount>>

    @Insert
    suspend fun insert(request: Request): Long

    @Query("UPDATE requests SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String)

    @Query("SELECT status FROM requests WHERE id = :id")
    suspend fun getStatus(id: Long): String?

    @Query("DELETE FROM requests WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("DELETE FROM requests")
    suspend fun clear()
}

@Dao
interface StatusHistoryDao {
    @Insert
    suspend fun insert(item: StatusHistory)

    @Query("SELECT * FROM status_history WHERE requestId = :id ORDER BY changedAt DESC, id DESC")
    fun observe(id: Long): Flow<List<StatusHistory>>
}

@Dao
interface CommentDao {
    @Insert
    suspend fun insert(item: Comment)

    @Query("SELECT * FROM comments WHERE requestId = :id ORDER BY createdAt DESC, id DESC")
    fun observe(id: Long): Flow<List<Comment>>
}
