package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.HabitEntity
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun HabitTrackerApp(viewModel: HabitViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = HabitLightBg,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentScreen) {
                Screen.LOGIN -> LoginScreen(viewModel = viewModel)
                else -> {
                    // Authenticated Layout: Header at top, Screen Content in middle
                    Column(modifier = Modifier.fillMaxSize()) {
                        HeaderComponent(
                            username = currentUser ?: "",
                            currentScreen = currentScreen,
                            onNavigateTo = { viewModel.navigateTo(it) },
                            onLogout = { viewModel.logout() }
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        ) {
                            when (currentScreen) {
                                Screen.DASHBOARD -> DashboardScreen(viewModel = viewModel)
                                Screen.CALENDAR -> CalendarScreen(viewModel = viewModel)
                                Screen.ADD_HABIT -> AddHabitScreen(viewModel = viewModel)
                                else -> {}
                            }
                        }
                    }
                }
            }
        }
    }
}

// ================= HEADER COMPONENT =================
@Composable
fun HeaderComponent(
    username: String,
    currentScreen: Screen,
    onNavigateTo: (Screen) -> Unit,
    onLogout: () -> Unit
) {
    Surface(
        color = HabitDarkBg,
        tonalElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🌿 Habit Tracker",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif,
                    modifier = Modifier.testTag("header_title")
                )

                Button(
                    onClick = onLogout,
                    colors = ButtonDefaults.buttonColors(containerColor = HabitRed),
                    shape = RoundedCornerShape(4.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .height(36.dp)
                        .testTag("logout_button")
                ) {
                    Text(
                        text = "Logout",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Navigation Links styled matching CSS (.header a)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val menuItems = listOf(
                    Triple("Home", Screen.DASHBOARD, "nav_home"),
                    Triple("Calendar", Screen.CALENDAR, "nav_calendar"),
                    Triple("Add Habit", Screen.ADD_HABIT, "nav_add")
                )

                menuItems.forEach { (label, screen, testTagStr) ->
                    val isActive = currentScreen == screen
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isActive) HabitGreen else Color.Transparent)
                            .clickable { onNavigateTo(screen) }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag(testTagStr),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

// ================= LOGIN SCREEN =================
@Composable
fun LoginScreen(viewModel: HabitViewModel) {
    val usernameText by viewModel.loginUsernameInput.collectAsStateWithLifecycle()
    val passwordText by viewModel.loginPasswordInput.collectAsStateWithLifecycle()
    val isLogin by viewModel.isLoginMode.collectAsStateWithLifecycle()
    val authError by viewModel.authError.collectAsStateWithLifecycle()
    val authSuccessMessage by viewModel.authSuccessMessage.collectAsStateWithLifecycle()

    val focusManager = LocalFocusManager.current

    // Aesthetic nature/green-earth linear grad background emulating the login visual theme
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0F172A),
                        Color(0xFF064E3B),
                        Color(0xFF022C22)
                    )
                )
            )
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.08f)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .widthIn(max = 340.dp)
                .fillMaxWidth()
                .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(16.dp))
                .testTag("login_card"),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = if (isLogin) "Habit Tracker" else "Register",
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif,
                    modifier = Modifier.testTag("form_title")
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Username input card style
                OutlinedTextField(
                    value = usernameText,
                    onValueChange = { viewModel.loginUsernameInput.value = it },
                    placeholder = { Text("Enter name", color = Color.White.copy(alpha = 0.6f)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = HabitGreen,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                        unfocusedPlaceholderColor = Color.White.copy(alpha = 0.6f),
                        focusedPlaceholderColor = Color.White.copy(alpha = 0.8f),
                        focusedContainerColor = Color.Black.copy(alpha = 0.2f),
                        unfocusedContainerColor = Color.Black.copy(alpha = 0.1f)
                    ),
                    shape = RoundedCornerShape(6.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("username_input")
                )

                // Password input card style
                OutlinedTextField(
                    value = passwordText,
                    onValueChange = { viewModel.loginPasswordInput.value = it },
                    placeholder = { Text("Enter password", color = Color.White.copy(alpha = 0.6f)) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = HabitGreen,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                        unfocusedPlaceholderColor = Color.White.copy(alpha = 0.6f),
                        focusedPlaceholderColor = Color.White.copy(alpha = 0.8f),
                        focusedContainerColor = Color.Black.copy(alpha = 0.2f),
                        unfocusedContainerColor = Color.Black.copy(alpha = 0.1f)
                    ),
                    shape = RoundedCornerShape(6.dp),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = {
                        focusManager.clearFocus()
                        viewModel.submitAuth()
                    }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("password_input")
                )

                // Auth states messages (Success/Error)
                if (authError != null) {
                    Text(
                        text = authError ?: "",
                        color = Color(0xFFFCA5A5),
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                if (authSuccessMessage != null) {
                    Text(
                        text = authSuccessMessage ?: "",
                        color = Color(0xFFA7F3D0),
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Submit Green Button
                Button(
                    onClick = {
                        focusManager.clearFocus()
                        viewModel.submitAuth()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = HabitGreen),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .testTag("auth_submit_btn")
                ) {
                    Text(
                        text = if (isLogin) "Login" else "Register",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Toggle Auth Mode Text
                Row(
                    modifier = Modifier.padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = if (isLogin) "Don't have an account? " else "Already have an account? ",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 13.sp
                    )

                    Text(
                        text = if (isLogin) "Register" else "Login",
                        color = HabitGreen,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable { viewModel.toggleAuthMode() }
                            .testTag("auth_toggle_link")
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Build better habits 🌱",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 11.sp,
                    letterSpacing = 0.5.sp
                )
            }
        }
    }
}

// ================= DASHBOARD SCREEN =================
@Composable
fun DashboardScreen(viewModel: HabitViewModel) {
    val habits by viewModel.habits.collectAsStateWithLifecycle()
    val username by viewModel.currentUser.collectAsStateWithLifecycle()

    val todayStr = viewModel.getTodayString()

    // Calculate dynamic stats
    val totalHabitsCount = habits.size
    val completedTodayCount = habits.count { it.lastCompletedDate == todayStr }
    val bestStreakValue = if (habits.isNotEmpty()) habits.maxOf { it.streak } else 0
    val progressPercent = if (totalHabitsCount > 0) {
        (completedTodayCount.toFloat() / totalHabitsCount * 100).toInt()
    } else {
        0
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
            .testTag("dashboard_root"),
        contentPadding = PaddingValues(vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Welcome
        item {
            Text(
                text = "Welcome, $username",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = HabitTextDark,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("welcome_text")
            )
        }

        // Stats section
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(15.dp)
            ) {
                // Total Habits Card
                StatsCard(
                    value = totalHabitsCount.toString(),
                    label = "Total Habits",
                    modifier = Modifier
                        .weight(1f)
                        .testTag("total_habits_stat")
                )
                // Completed Today Card
                StatsCard(
                    value = completedTodayCount.toString(),
                    label = "Completed Today",
                    modifier = Modifier
                        .weight(1f)
                        .testTag("completed_stat")
                )
                // Best Streak Card
                StatsCard(
                    value = bestStreakValue.toString(),
                    label = "Best Streak",
                    modifier = Modifier
                        .weight(1f)
                        .testTag("best_streak_stat")
                )
            }
        }

        // Progress display
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(10.dp))
                    .border(1.dp, HabitCardBorder, RoundedCornerShape(10.dp))
                    .padding(20.dp)
            ) {
                Text(
                    text = "Today's Progress",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = HabitTextDark
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Custom bar track
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(20.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE5E7EB))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(fraction = (progressPercent / 100f).coerceIn(0f, 1f))
                            .background(HabitGreen)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "$progressPercent% completed",
                    fontSize = 14.sp,
                    color = HabitGrayText,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.testTag("progress_text")
                )
            }
        }

        // Title Row
        item {
            Text(
                text = "Your Habits",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = HabitTextDark,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            )
        }

        // Habits Grid List
        if (habits.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "🌱 No habits tracked yet. Go to 'Add Habit' tab to create habits!",
                        color = HabitGrayText,
                        textAlign = TextAlign.Center,
                        fontSize = 14.sp
                    )
                }
            }
        } else {
            items(habits) { habit ->
                val isDoneToday = habit.lastCompletedDate == todayStr

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White, RoundedCornerShape(10.dp))
                        .border(1.dp, HabitCardBorder, RoundedCornerShape(10.dp))
                        .padding(15.dp)
                ) {
                    Column {
                        Text(
                            text = "${getIconEmoji(habit.type)} ${habit.name}",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = HabitTextDark
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "🔥 Streak: ${habit.streak}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = HabitGrayText
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { viewModel.markHabitDone(habit.id) },
                                enabled = !isDoneToday,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = HabitBlue,
                                    disabledContainerColor = Color(0xFF9CA3AF)
                                ),
                                shape = RoundedCornerShape(5.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Text(
                                    text = if (isDoneToday) "Checked Done" else "Done",
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            if (habit.isFixed) {
                                Button(
                                    onClick = {},
                                    enabled = false,
                                    colors = ButtonDefaults.buttonColors(
                                        disabledContainerColor = Color(0xFFD1D5DB),
                                        disabledContentColor = Color(0xFF4B5563)
                                    ),
                                    shape = RoundedCornerShape(5.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                    modifier = Modifier.height(36.dp)
                                ) {
                                    Text(
                                        text = "Fixed",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            } else {
                                Button(
                                    onClick = { viewModel.deleteHabit(habit) },
                                    colors = ButtonDefaults.buttonColors(containerColor = HabitRed),
                                    shape = RoundedCornerShape(5.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                    modifier = Modifier.height(36.dp)
                                ) {
                                    Text(
                                        text = "Delete",
                                        color = Color.White,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Healthy Tips Section
        item {
            Text(
                text = "Healthy Lifestyle Tips",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = HabitTextDark,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, bottom = 8.dp)
            )
        }

        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(15.dp)
            ) {
                // Tip 1: Diet
                InfoCardComponent(
                    emoji = "🥗",
                    title = "Healthy Diet",
                    description = "A balanced diet keeps your body strong and full of energy. Include fruits, vegetables, and enough water in your routine. Avoid junk food and sugary drinks as much as possible. Healthy eating improves both physical and mental well-being."
                )

                // Tip 2: Study
                InfoCardComponent(
                    emoji = "📚",
                    title = "Study",
                    description = "Studying regularly helps build discipline and confidence. Break your tasks into smaller goals to stay focused. Avoid distractions like mobile phones while studying. Consistency leads to long-term success and better results."
                )

                // Tip 3: Exercise
                InfoCardComponent(
                    emoji = "🏃",
                    title = "Exercise",
                    description = "Daily exercise keeps your body fit and active. Even 20–30 minutes of walking or stretching is helpful. It reduces stress and improves your mood. Staying active also boosts your overall health and energy."
                )

                // Tip 4: Screen Time
                InfoCardComponent(
                    emoji = "📵",
                    title = "Reduce Screen Time",
                    description = "Too much screen time can harm your eyes and sleep cycle. Try to limit unnecessary use of mobile and social media. Spend more time on productive or outdoor activities. Balanced screen usage improves focus and mental health."
                )
            }
        }

        // Footer block
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(HabitDarkBg)
                    .padding(vertical = 16.dp, horizontal = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "🌱 Stay Consistent | 🔥 Build Streaks | 🚀 Improve Daily",
                    color = Color.White,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun StatsCard(value: String, label: String, modifier: Modifier = Modifier) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
            .border(1.dp, HabitCardBorder, RoundedCornerShape(10.dp)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = value,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = HabitTextDark
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                fontSize = 12.sp,
                color = HabitGrayText,
                textAlign = TextAlign.Center,
                lineHeight = 14.sp
            )
        }
    }
}

@Composable
fun InfoCardComponent(emoji: String, title: String, description: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, HabitCardBorder, RoundedCornerShape(12.dp)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = emoji, fontSize = 24.sp)
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = HabitTextDark
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = description,
                fontSize = 14.sp,
                color = Color(0xFF4B5563),
                lineHeight = 20.sp
            )
        }
    }
}

// ================= CALENDAR SCREEN =================
@Composable
fun CalendarScreen(viewModel: HabitViewModel) {
    val habits by viewModel.habits.collectAsStateWithLifecycle()
    val completions by viewModel.completions.collectAsStateWithLifecycle()
    val selectedDateStr by viewModel.selectedDateStr.collectAsStateWithLifecycle()

    val currentMonthDays = remember { viewModel.getCurrentMonthDays() }
    val daysInMonth = currentMonthDays.size

    val activeDaysCount = remember(completions, currentMonthDays) {
        currentMonthDays.count { dayData ->
            completions.any { it.dateStr == dayData.dateString }
        }
    }

    val maxStreak = if (habits.isNotEmpty()) habits.maxOf { it.streak } else 0

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
            .testTag("calendar_root"),
        contentPadding = PaddingValues(vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            val today = Calendar.getInstance()
            val monthName = today.getDisplayName(Calendar.MONTH, Calendar.LONG, Locale.US)
            val year = today.get(Calendar.YEAR)

            Text(
                text = "📅 $monthName $year Calendar",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = HabitTextDark,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            )
        }

        // Calendar grid
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(12.dp))
                    .border(1.dp, HabitCardBorder, RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                // Week headers
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    val daysHeader = listOf("S", "M", "T", "W", "T", "F", "S")
                    daysHeader.forEach {
                        Text(
                            text = it,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = HabitGrayText,
                            modifier = Modifier.width(32.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Render Monthly Grid (Simple 7-column FlowRow or custom Row chunking)
                val chunkedDays = currentMonthDays.chunked(7)
                chunkedDays.forEach { rowDays ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        rowDays.forEach { dayData ->
                            val isCompleted = completions.any { it.dateStr == dayData.dateString }
                            val isSelected = selectedDateStr == dayData.dateString

                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(
                                        when {
                                            isCompleted -> HabitGreen
                                            else -> HabitRed
                                        }
                                    )
                                    .border(
                                        width = if (isSelected) 3.dp else 0.dp,
                                        color = if (isSelected) HabitTextDark else Color.Transparent,
                                        shape = RoundedCornerShape(6.dp)
                                    )
                                    .clickable { viewModel.selectDate(dayData.dateString) }
                                    .testTag("day_${dayData.day}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = dayData.day.toString(),
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Pad empty columns in final week
                        if (rowDays.size < 7) {
                            repeat(7 - rowDays.size) {
                                Spacer(modifier = Modifier.size(36.dp))
                            }
                        }
                    }
                }
            }
        }

        // Details Panel below
        item {
            val dateCompletions = completions.filter { it.dateStr == selectedDateStr }
            val completedHabitNames = if (dateCompletions.isNotEmpty()) {
                dateCompletions.mapNotNull { completion ->
                    habits.find { it.id == completion.habitId }?.name
                }.filter { it.isNotEmpty() }
            } else {
                emptyList()
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(10.dp))
                    .border(1.dp, HabitCardBorder, RoundedCornerShape(10.dp))
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = selectedDateStr,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = HabitTextDark,
                    modifier = Modifier.testTag("selected_date_label")
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = if (completedHabitNames.isNotEmpty()) {
                        "Completed: " + completedHabitNames.joinToString(", ")
                    } else {
                        "No habits completed"
                    },
                    fontSize = 15.sp,
                    color = HabitTextDark,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("day_status_info")
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "🔥 Best Streak: $maxStreak",
                    fontSize = 14.sp,
                    color = HabitGreenActive,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.testTag("best_streak_info")
                )
            }
        }

        // Stats Box Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(15.dp)
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, HabitCardBorder, RoundedCornerShape(10.dp)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = daysInMonth.toString(),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = HabitTextDark,
                            modifier = Modifier.testTag("total_days_tracked")
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Days Tracked",
                            fontSize = 12.sp,
                            color = HabitGrayText,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, HabitCardBorder, RoundedCornerShape(10.dp)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = activeDaysCount.toString(),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = HabitTextDark,
                            modifier = Modifier.testTag("active_days_tracked")
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Active Days",
                            fontSize = 12.sp,
                            color = HabitGrayText,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        // Footer block
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(HabitDarkBg)
                    .padding(vertical = 16.dp, horizontal = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "📅 Track daily progress | 🔥 Maintain streaks | 🌱 Stay consistent",
                    color = Color.White,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

// ================= ADD HABIT SCREEN =================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddHabitScreen(viewModel: HabitViewModel) {
    val habits by viewModel.habits.collectAsStateWithLifecycle()
    val newHabitName by viewModel.addHabitNameInput.collectAsStateWithLifecycle()
    val newHabitType by viewModel.addHabitTypeSelection.collectAsStateWithLifecycle()

    var showEditDialogForHabit by remember { mutableStateOf<HabitEntity?>(null) }
    var editDialogNameText by remember { mutableStateOf("") }

    val focusManager = LocalFocusManager.current

    // Display list containing only custom habit triggers so we don't overcrowd or edit default fixed ones
    val customHabits = remember(habits) { habits.filter { !it.isFixed } }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
            .testTag("add_habit_root"),
        contentPadding = PaddingValues(vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Text(
                text = "Manage Your Habits",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = HabitTextDark,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            )
        }

        // Add New Habit form section
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(10.dp))
                    .border(1.dp, HabitCardBorder, RoundedCornerShape(10.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Add New Habit",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = HabitTextDark
                )

                OutlinedTextField(
                    value = newHabitName,
                    onValueChange = { viewModel.addHabitNameInput.value = it },
                    placeholder = { Text("Enter habit name", color = HabitGrayText) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = HabitTextDark,
                        unfocusedTextColor = HabitTextDark,
                        focusedBorderColor = HabitGreen,
                        unfocusedBorderColor = HabitCardBorder,
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent
                    ),
                    shape = RoundedCornerShape(6.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = {
                        focusManager.clearFocus()
                        viewModel.addHabit()
                    }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_habit_name_input")
                )

                // Habit Type Dropdown Custom Select Simulation
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Category:",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = HabitTextDark,
                        modifier = Modifier.weight(1f)
                    )

                    val habitTypes = listOf(
                        "study" to "📚 Study",
                        "exercise" to "🏃 Exercise",
                        "diet" to "🥗 Diet",
                        "walk" to "🚶 Walk",
                        "custom" to "🌱 Custom"
                    )

                    var expanded by remember { mutableStateOf(false) }
                    val currentLabel = habitTypes.find { it.first == newHabitType }?.second ?: "🌱 Custom"

                    Box {
                        Button(
                            onClick = { expanded = true },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, HabitCardBorder),
                            shape = RoundedCornerShape(6.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("add_habit_type_select")
                        ) {
                            Text(text = currentLabel, color = HabitTextDark, fontSize = 14.sp)
                        }

                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false },
                            modifier = Modifier.background(Color.White)
                        ) {
                            habitTypes.forEach { (typeVal, label) ->
                                DropdownMenuItem(
                                    text = { Text(text = label, color = HabitTextDark) },
                                    onClick = {
                                        viewModel.addHabitTypeSelection.value = typeVal
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        focusManager.clearFocus()
                        viewModel.addHabit()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = HabitGreen),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .testTag("add_habit_submit_btn")
                ) {
                    Text(
                        text = "Add Habit",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Your Custom Habits List
        item {
            Text(
                text = "Your Custom Habits",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = HabitTextDark,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            )
        }

        if (customHabits.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "🌱 No custom habits created yet. Use the form above to add one!",
                        color = HabitGrayText,
                        textAlign = TextAlign.Center,
                        fontSize = 14.sp
                    )
                }
            }
        } else {
            items(customHabits) { habit ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White, RoundedCornerShape(10.dp))
                        .border(1.dp, HabitCardBorder, RoundedCornerShape(10.dp))
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${getIconEmoji(habit.type)} ${habit.name}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = HabitTextDark,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "🔥 Streak: ${habit.streak}",
                                fontSize = 13.sp,
                                color = HabitGrayText
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconButton(
                                onClick = {
                                    showEditDialogForHabit = habit
                                    editDialogNameText = habit.name
                                },
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(HabitBlue, RoundedCornerShape(5.dp))
                                    .testTag("edit_habit_btn_${habit.name}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit habit name",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            IconButton(
                                onClick = { viewModel.deleteHabit(habit) },
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(HabitRed, RoundedCornerShape(5.dp))
                                    .testTag("delete_habit_btn_${habit.name}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete habit",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Info component "Why Habit Tracking Matters"
        item {
            Text(
                text = "Why Habit Tracking Matters",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = HabitTextDark,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, bottom = 8.dp)
            )
        }

        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(15.dp)
            ) {
                // Info Card 1: Consistency
                InfoBlockComponent(
                    badge = "🔥 Build Consistency",
                    text = "Tracking habits daily builds discipline and consistency over time, helping you achieve long-term goals."
                )

                // Info Card 2: Measure Progress
                InfoBlockComponent(
                    badge = "📊 Measure Progress",
                    text = "Seeing your progress motivates you to stay committed and improve continuously."
                )

                // Info Card 3: Focus
                InfoBlockComponent(
                    badge = "🧠 Improve Focus",
                    text = "Tracking reduces distractions and helps you stay focused on what truly matters."
                )
            }
        }

        // Footer block
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(HabitDarkBg)
                    .padding(vertical = 16.dp, horizontal = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "🌱 Small habits → Big success | Stay disciplined 🚀",
                    color = Color.White,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }

    // Edit Custom Habit Dialog
    if (showEditDialogForHabit != null) {
        val habitToEdit = showEditDialogForHabit!!
        AlertDialog(
            onDismissRequest = { showEditDialogForHabit = null },
            title = {
                Text(
                    text = "Edit habit name:",
                    color = HabitTextDark,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                OutlinedTextField(
                    value = editDialogNameText,
                    onValueChange = { editDialogNameText = it },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = HabitTextDark,
                        unfocusedTextColor = HabitTextDark,
                        focusedBorderColor = HabitGreen,
                        unfocusedBorderColor = HabitCardBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_habit_dialog_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.editHabitName(habitToEdit, editDialogNameText)
                        showEditDialogForHabit = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = HabitGreen),
                    modifier = Modifier.testTag("edit_dialog_confirm_btn")
                ) {
                    Text("OK", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showEditDialogForHabit = null },
                    modifier = Modifier.testTag("edit_dialog_cancel_btn")
                ) {
                    Text("Cancel", color = HabitGrayText)
                }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(10.dp)
        )
    }
}

@Composable
fun InfoBlockComponent(badge: String, text: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, HabitCardBorder, RoundedCornerShape(12.dp)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Text(
                text = badge,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = HabitTextDark
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = text,
                fontSize = 14.sp,
                color = Color(0xFF4B5563),
                lineHeight = 20.sp
            )
        }
    }
}

// Map types to pretty emojis
fun getIconEmoji(type: String): String {
    val t = type.lowercase()
    return when {
        t.contains("study") -> "📚"
        t.contains("exercise") -> "🏃"
        t.contains("diet") -> "🥗"
        t.contains("walk") -> "🚶"
        else -> "🌱"
    }
}
