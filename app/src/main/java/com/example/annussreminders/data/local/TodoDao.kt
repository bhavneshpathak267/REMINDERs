package com.example.annussreminders.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TodoDao {
    @Query("SELECT * FROM todos ORDER BY createdAt DESC")
    fun getAllTodos(): Flow<List<TodoEntity>>

    @Query("SELECT * FROM todos WHERE id = :id LIMIT 1")
    fun getTodoById(id: String): TodoEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun upsertTodo(todo: TodoEntity)

    @Query("DELETE FROM todos WHERE id = :id")
    fun deleteTodoById(id: String)

    @Query("SELECT COUNT(*) FROM todos WHERE isDone = 0")
    fun getPendingTodosCount(): Flow<Int>
}
