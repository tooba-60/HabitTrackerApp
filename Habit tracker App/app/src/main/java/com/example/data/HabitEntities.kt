package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val username: String,
    val passwordHash: String // We can store simple password plain or hash
)

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val name: String,
    val type: String, // study, exercise, diet, walk, custom
    val streak: Int = 0,
    val lastCompletedDate: String? = null, // "E MMM dd yyyy" format string
    val isFixed: Boolean = false
)

@Entity(tableName = "habit_completions")
data class HabitCompletionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val habitId: Int,
    val username: String,
    val dateStr: String // "E MMM dd yyyy" format string
)
