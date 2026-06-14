package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {

    // --- USER MANAGEMENT ---
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserEntity)

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun getUserByUsername(username: String): UserEntity?


    // --- HABIT MANAGEMENT ---
    @Query("SELECT * FROM habits WHERE username = :username ORDER BY isFixed DESC, id ASC")
    fun getHabitsFlow(username: String): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habits WHERE username = :username ORDER BY isFixed DESC, id ASC")
    suspend fun getHabits(username: String): List<HabitEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateHabit(habit: HabitEntity): Long

    @Delete
    suspend fun deleteHabit(habit: HabitEntity)

    @Query("DELETE FROM habits WHERE id = :habitId")
    suspend fun deleteHabitById(habitId: Int)

    @Query("SELECT * FROM habits WHERE id = :id LIMIT 1")
    suspend fun getHabitById(id: Int): HabitEntity?


    // --- COMPLETION TRACKING ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompletion(completion: HabitCompletionEntity)

    @Query("DELETE FROM habit_completions WHERE habitId = :habitId AND dateStr = :dateStr")
    suspend fun deleteCompletion(habitId: Int, dateStr: String)

    @Query("DELETE FROM habit_completions WHERE habitId = :habitId")
    suspend fun deleteCompletionsForHabit(habitId: Int)

    @Query("SELECT * FROM habit_completions WHERE username = :username")
    fun getAllCompletionsFlow(username: String): Flow<List<HabitCompletionEntity>>

    @Query("SELECT * FROM habit_completions WHERE username = :username")
    suspend fun getAllCompletions(username: String): List<HabitCompletionEntity>

    @Query("SELECT * FROM habit_completions WHERE username = :username AND dateStr = :dateStr")
    fun getCompletionsForDateFlow(username: String, dateStr: String): Flow<List<HabitCompletionEntity>>
}
