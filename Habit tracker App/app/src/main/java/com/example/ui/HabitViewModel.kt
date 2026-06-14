package com.example.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

enum class Screen {
    LOGIN,
    DASHBOARD,
    CALENDAR,
    ADD_HABIT
}

class HabitViewModel(application: Application) : AndroidViewModel(application) {

    private val sharedPrefs = application.getSharedPreferences("habit_tracker_prefs", Context.MODE_PRIVATE)
    private val database = AppDatabase.getDatabase(application)
    private val repository = HabitRepository(database.habitDao())

    // --- SCREEN STATE ---
    private val _currentScreen = MutableStateFlow(Screen.LOGIN)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    // --- AUTH STATE ---
    private val _currentUser = MutableStateFlow<String?>(null)
    val currentUser: StateFlow<String?> = _currentUser.asStateFlow()

    // UI Input fields for Login / Register
    var loginUsernameInput = MutableStateFlow("")
    var loginPasswordInput = MutableStateFlow("")
    var isLoginMode = MutableStateFlow(true) // Switch between Login and Register

    // Msg/Error UI States
    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _authSuccessMessage = MutableStateFlow<String?>(null)
    val authSuccessMessage: StateFlow<String?> = _authSuccessMessage.asStateFlow()

    init {
        // Recover user from session if present
        val savedUser = sharedPrefs.getString("currentUser", null)
        val isLoggedIn = sharedPrefs.getBoolean("loggedIn", false)
        if (isLoggedIn && savedUser != null) {
            _currentUser.value = savedUser
            _currentScreen.value = Screen.DASHBOARD
            viewModelScope.launch {
                repository.ensureDefaultHabitsExist(savedUser)
            }
        }
    }

    // --- RECTIVE DATA STREAMS FOR LOGGED IN USER ---
    @OptIn(ExperimentalCoroutinesApi::class)
    val habits: StateFlow<List<HabitEntity>> = _currentUser
        .flatMapLatest { user ->
            if (user != null) {
                repository.getHabitsFlow(user)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val completions: StateFlow<List<HabitCompletionEntity>> = _currentUser
        .flatMapLatest { user ->
            if (user != null) {
                repository.getAllCompletionsFlow(user)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- AUTH ACTIONS ---
    fun submitAuth() {
        val username = loginUsernameInput.value.trim()
        val password = loginPasswordInput.value.trim()
        _authError.value = null
        _authSuccessMessage.value = null

        if (username.isEmpty() || password.isEmpty()) {
            _authError.value = "Please fill all fields"
            return
        }

        viewModelScope.launch {
            if (isLoginMode.value) {
                // LOGIN LOGIC
                val existingUser = repository.getUserByUsername(username)
                if (existingUser != null && existingUser.passwordHash == password) {
                    sharedPrefs.edit()
                        .putBoolean("loggedIn", true)
                        .putString("currentUser", username)
                        .apply()

                    _currentUser.value = username
                    // Initialize default fixed habits
                    repository.ensureDefaultHabitsExist(username)
                    
                    _currentScreen.value = Screen.DASHBOARD
                    // Clear inputs
                    loginUsernameInput.value = ""
                    loginPasswordInput.value = ""
                } else {
                    _authError.value = "Invalid credentials"
                }
            } else {
                // REGISTER LOGIC
                val existingUser = repository.getUserByUsername(username)
                if (existingUser != null) {
                    _authError.value = "Username already exists"
                } else {
                    val newUser = UserEntity(username = username, passwordHash = password)
                    repository.insertUser(newUser)
                    
                    _authSuccessMessage.value = "Registered successfully! Now login."
                    isLoginMode.value = true
                    // Keep username filled for convenience
                    loginPasswordInput.value = ""
                }
            }
        }
    }

    fun logout() {
        sharedPrefs.edit()
            .putBoolean("loggedIn", false)
            .remove("currentUser")
            .apply()
        _currentUser.value = null
        _currentScreen.value = Screen.LOGIN
    }

    fun toggleAuthMode() {
        isLoginMode.value = !isLoginMode.value
        _authError.value = null
        _authSuccessMessage.value = null
    }

    // --- NAVIGATION ACTIONS ---
    fun navigateTo(screen: Screen) {
        if (_currentUser.value == null && screen != Screen.LOGIN) {
            _currentScreen.value = Screen.LOGIN
        } else {
            _currentScreen.value = screen
        }
    }

    // --- HABIT OPERATIONS ---
    var addHabitNameInput = MutableStateFlow("")
    var addHabitTypeSelection = MutableStateFlow("study") // Default select study

    fun addHabit() {
        val name = addHabitNameInput.value.trim()
        val type = addHabitTypeSelection.value
        val user = _currentUser.value ?: return

        if (name.isEmpty()) {
            return
        }

        viewModelScope.launch {
            val newHabit = HabitEntity(
                username = user,
                name = name,
                type = type,
                streak = 0,
                lastCompletedDate = null,
                isFixed = false
            )
            repository.saveHabit(newHabit)
            addHabitNameInput.value = ""
        }
    }

    fun deleteHabit(habit: HabitEntity) {
        if (habit.isFixed) return
        viewModelScope.launch {
            repository.deleteHabit(habit)
        }
    }

    fun editHabitName(habit: HabitEntity, newName: String) {
        if (habit.isFixed || newName.trim().isEmpty()) return
        viewModelScope.launch {
            val updated = habit.copy(name = newName.trim())
            repository.saveHabit(updated)
        }
    }

    fun markHabitDone(habitId: Int) {
        viewModelScope.launch {
            repository.markHabitDone(habitId)
        }
    }

    // --- CALENDAR SELECTION STATE ---
    private val dateFormatter = SimpleDateFormat("E MMM dd yyyy", Locale.US)
    private val _selectedDateStr = MutableStateFlow(dateFormatter.format(Calendar.getInstance().time))
    val selectedDateStr: StateFlow<String> = _selectedDateStr.asStateFlow()

    fun selectDate(dateStr: String) {
        _selectedDateStr.value = dateStr
    }

    // Compute calendar grid helper
    fun getCurrentMonthDays(): List<CalendarDayData> {
        val today = Calendar.getInstance()
        val year = today.get(Calendar.YEAR)
        val month = today.get(Calendar.MONTH) // 0-indexed

        val daysInMonthCal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val daysCount = daysInMonthCal.getActualMaximum(Calendar.DAY_OF_MONTH)

        val daysList = mutableListOf<CalendarDayData>()
        for (day in 1..daysCount) {
            val dayCal = Calendar.getInstance().apply {
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, month)
                set(Calendar.DAY_OF_MONTH, day)
            }
            val dateStr = dateFormatter.format(dayCal.time)
            daysList.add(CalendarDayData(day = day, dateString = dateStr))
        }
        return daysList
    }

    fun getTodayString(): String {
        return dateFormatter.format(Calendar.getInstance().time)
    }

    fun clearMessages() {
        _authError.value = null
        _authSuccessMessage.value = null
    }
}

data class CalendarDayData(
    val day: Int,
    val dateString: String
)
