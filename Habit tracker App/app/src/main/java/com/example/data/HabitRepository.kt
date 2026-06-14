package com.example.data

import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class HabitRepository(private val habitDao: HabitDao) {

    // --- DATE UTILS INTERNAL TO REPO OR SHARED ---
    private val dateFormatter = SimpleDateFormat("E MMM dd yyyy", Locale.US)

    private fun getTodayDateString(): String {
        return dateFormatter.format(Calendar.getInstance().time)
    }

    private fun getYesterdayDateString(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DATE, -1)
        return dateFormatter.format(cal.time)
    }

    // --- USER ACTIONS ---
    suspend fun insertUser(user: UserEntity) {
        habitDao.insertUser(user)
    }

    suspend fun getUserByUsername(username: String): UserEntity? {
        return habitDao.getUserByUsername(username)
    }

    // --- HABITS ---
    fun getHabitsFlow(username: String): Flow<List<HabitEntity>> {
        return habitDao.getHabitsFlow(username)
    }

    suspend fun getHabits(username: String): List<HabitEntity> {
        return habitDao.getHabits(username)
    }

    suspend fun saveHabit(habit: HabitEntity): Long {
        return habitDao.insertOrUpdateHabit(habit)
    }

    suspend fun deleteHabit(habit: HabitEntity) {
        // Also delete completions for this habit
        habitDao.deleteCompletionsForHabit(habit.id)
        habitDao.deleteHabit(habit)
    }

    // --- COMPLETIONS ---
    fun getAllCompletionsFlow(username: String): Flow<List<HabitCompletionEntity>> {
        return habitDao.getAllCompletionsFlow(username)
    }

    suspend fun getAllCompletions(username: String): List<HabitCompletionEntity> {
        return habitDao.getAllCompletions(username)
    }

    fun getCompletionsForDateFlow(username: String, dateStr: String): Flow<List<HabitCompletionEntity>> {
        return habitDao.getCompletionsForDateFlow(username, dateStr)
    }

    // --- MAIN HABIT ACTION: MARK DONE ---
    suspend fun markHabitDone(habitId: Int): Boolean {
        val habit = habitDao.getHabitById(habitId) ?: return false
        val todayStr = getTodayDateString()
        val yesterdayStr = getYesterdayDateString()

        // If already completed today, don't do anything
        if (habit.lastCompletedDate == todayStr) {
            return false
        }

        // Calculate streak
        val newStreak = if (habit.lastCompletedDate == yesterdayStr) {
            habit.streak + 1
        } else {
            1
        }

        // Update habit
        val updatedHabit = habit.copy(
            streak = newStreak,
            lastCompletedDate = todayStr
        )
        habitDao.insertOrUpdateHabit(updatedHabit)

        // Add history completion record
        val completion = HabitCompletionEntity(
            habitId = habitId,
            username = habit.username,
            dateStr = todayStr
        )
        habitDao.insertCompletion(completion)
        return true
    }

    // --- INITIALIZE FIXED HABITS FOR NEW USER ---
    suspend fun ensureDefaultHabitsExist(username: String) {
        val existing = habitDao.getHabits(username)
        
        // Define default fixed habits (from JS: Healthy Diet, Study, Exercise, Daily Walk)
        val defaultFixedHabits = listOf(
            "Healthy Diet" to "diet",
            "Study" to "study",
            "Exercise" to "exercise",
            "Daily Walk" to "walk"
        )

        for ((name, type) in defaultFixedHabits) {
            val exists = existing.any { it.name.equals(name, ignoreCase = true) }
            if (!exists) {
                val newFixedHabit = HabitEntity(
                    username = username,
                    name = name,
                    type = type,
                    streak = 0,
                    lastCompletedDate = null,
                    isFixed = true
                )
                habitDao.insertOrUpdateHabit(newFixedHabit)
            }
        }
    }
}
