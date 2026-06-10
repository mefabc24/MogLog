package com.leet.moglog.ui

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.ImageDecoder
import android.graphics.drawable.AnimatedImageDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.widget.ImageView
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import androidx.room.Room
import com.leet.moglog.chat.AiChatRepository.Companion.ROLE_ASSISTANT
import com.leet.moglog.chat.AiChatRepository.Companion.ROLE_USER
import com.leet.moglog.chat.AiChatSession
import com.leet.moglog.chat.AiChatRepository
import com.leet.moglog.common.enums.Equipment
import com.leet.moglog.exercise.Exercise
import com.leet.moglog.exercise.ExerciseFilterService
import com.leet.moglog.exercise.ExerciseRepository
import com.leet.moglog.exercise.enums.Difficulty
import com.leet.moglog.exercise.enums.MuscleRegion
import com.leet.moglog.infrastructure.ai.AiChatTurn
import com.leet.moglog.infrastructure.ai.AiService
import com.leet.moglog.infrastructure.database.AppDatabase
import com.leet.moglog.infrastructure.json.JsonService
import com.leet.moglog.onboarding.OnboardingService
import com.leet.moglog.profile.TrainingProfile
import com.leet.moglog.profile.TrainingProfileRepository
import com.leet.moglog.profile.enums.FitnessLevel
import com.leet.moglog.profile.enums.PrimaryGoal
import com.leet.moglog.profile.enums.TrainingFocus
import com.leet.moglog.profile.enums.TrainingLocation
import com.leet.moglog.profile.enums.TrainingStyle
import com.leet.moglog.user.UserProfile
import com.leet.moglog.user.UserProfileRepository
import com.leet.moglog.user.enums.Gender
import com.leet.moglog.workout.Workout
import com.leet.moglog.workout.WorkoutLog
import com.leet.moglog.workout.WorkoutLogRepository
import com.leet.moglog.workout.WorkoutPlan
import com.leet.moglog.workout.WorkoutPlanGenerator
import com.leet.moglog.workout.WorkoutPlanRepository
import com.leet.moglog.workout.WorkoutTemplateRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.time.DayOfWeek
import java.nio.ByteBuffer
import java.util.UUID
import kotlin.math.ceil

private val Background = Color(0xFF090909)
private val Surface = Color(0xFF1D1D1F)
private val SurfaceSoft = Color(0xFF2A2A2D)
private val Primary = Color(0xFFE22B2F)
private val PrimaryDark = Color(0xFF8D1E22)
private val PrimarySoft = Color(0xFF3B1618)
private val TextPrimary = Color(0xFFF5F5F5)
private val TextMuted = Color(0xFF9C9CA3)
private val Accent = Color(0xFFFFC6C8)
private val Border = Color(0xFF343438)
private val Danger = Color(0xFFFF7777)

class MogLogServices(context: Context) {
    private val appContext = context.applicationContext
    val database: AppDatabase = Room.databaseBuilder(
        appContext,
        AppDatabase::class.java,
        "moglog.db"
    ).fallbackToDestructiveMigration(true).build()

    val userRepository = UserProfileRepository(database.userProfileDao())
    val trainingProfileRepository = TrainingProfileRepository(database.trainingProfileDao())
    val workoutPlanRepository = WorkoutPlanRepository(database.workoutPlanDao())
    val workoutLogRepository = WorkoutLogRepository(database.workoutLogDao())
    val workoutTemplateRepository = WorkoutTemplateRepository()
    val workoutPlanGenerator = WorkoutPlanGenerator(workoutTemplateRepository)
    val onboardingService = OnboardingService(
        userRepository,
        trainingProfileRepository,
        workoutPlanRepository,
        workoutPlanGenerator
    )
    val exerciseRepository = ExerciseRepository(JsonService(appContext))
    val exerciseFilterService = ExerciseFilterService()
    val aiChatRepository = AiChatRepository(database.aiChatDao())
    val aiService = AiService()
}

private enum class Destination(
    val label: String,
    val navLabel: String,
    val icon: ImageVector
) {
    Dashboard("Dashboard", "Dash", Icons.Filled.Home),
    Workouts("Train", "Train", Icons.Filled.FitnessCenter),
    Library("Intel", "Intel", Icons.Filled.Search),
    Ai("Coach", "Coach", Icons.Filled.Chat),
    Profile("Profile", "Profile", Icons.Filled.Person)
}

private data class ActiveState(
    val user: UserProfile? = null,
    val profile: TrainingProfile? = null,
    val plan: WorkoutPlan? = null,
    val logs: List<WorkoutLog> = emptyList(),
    val error: String? = null
)

@Composable
fun MogLogApp() {
    val context = LocalContext.current
    val services = remember(context) { MogLogServices(context) }
    var destination by remember { mutableStateOf(Destination.Dashboard) }
    var refreshKey by remember { mutableIntStateOf(0) }
    var libraryResetRequest by remember { mutableIntStateOf(0) }
    var profileOnboardingRequest by remember { mutableIntStateOf(0) }

    fun openOnboarding() {
        profileOnboardingRequest++
        destination = Destination.Profile
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Background,
        bottomBar = {
            BottomNavigationBar(
                selected = destination,
                onSelected = { selectedDestination ->
                    if (selectedDestination == Destination.Library && destination == Destination.Library) {
                        libraryResetRequest++
                    }
                    destination = selectedDestination
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (destination) {
                Destination.Dashboard -> DashboardScreen(
                    services = services,
                    refreshKey = refreshKey,
                    onOpen = { destination = it },
                    onOpenOnboarding = ::openOnboarding
                )
                Destination.Workouts -> WorkoutsScreen(
                    services = services,
                    refreshKey = refreshKey,
                    onChanged = { refreshKey++ },
                    onOpenOnboarding = ::openOnboarding
                )
                Destination.Library -> LibraryScreen(
                    services = services,
                    resetRequest = libraryResetRequest
                )
                Destination.Ai -> AiScreen(services)
                Destination.Profile -> ProfileScreen(
                    services = services,
                    refreshKey = refreshKey,
                    onboardingRequest = profileOnboardingRequest
                )
            }
        }
    }
}

@Composable
private fun BottomNavigationBar(
    selected: Destination,
    onSelected: (Destination) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Surface)
            .border(BorderStroke(1.dp, Border))
            .navigationBarsPadding()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Destination.entries.forEach { destination ->
            val active = destination == selected
            val backgroundColor by animateColorAsState(
                targetValue = if (active) Primary else Color.Transparent,
                animationSpec = tween(180),
                label = "tab-background"
            )
            val contentColor by animateColorAsState(
                targetValue = if (active) Color.White else TextMuted,
                animationSpec = tween(180),
                label = "tab-content"
            )
            val tabScale by animateFloatAsState(
                targetValue = if (active) 1.04f else 1f,
                animationSpec = tween(180),
                label = "tab-scale"
            )
            TextButton(
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .graphicsLayer {
                        scaleX = tabScale
                        scaleY = tabScale
                    }
                    .background(backgroundColor),
                colors = ButtonDefaults.textButtonColors(
                    contentColor = contentColor
                ),
                onClick = { onSelected(destination) }
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = destination.icon,
                        contentDescription = destination.label,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = destination.navLabel.uppercase(),
                        maxLines = 1,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun AppScreen(
    modifier: Modifier = Modifier,
    scrollState: ScrollState? = null,
    footer: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScopeAlias.() -> Unit
) {
    val resolvedScrollState = scrollState ?: rememberScrollState()
    var entered by remember { mutableStateOf(false) }
    val introAlpha by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(420),
        label = "screen-intro-alpha"
    )
    val introOffset by animateFloatAsState(
        targetValue = if (entered) 0f else 16f,
        animationSpec = tween(420),
        label = "screen-intro-offset"
    )

    LaunchedEffect(Unit) {
        entered = true
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(Background, Color(0xFF171111), Background)
                )
            )
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(resolvedScrollState)
                .padding(horizontal = 20.dp)
                .padding(top = 12.dp, bottom = 24.dp)
                .graphicsLayer {
                    alpha = introAlpha
                    translationY = introOffset
                },
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            AppHeader()
            ColumnScopeAlias.content()
        }

        footer?.let {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xE0101010), Color(0xC2171111))
                        )
                    )
                    .border(BorderStroke(1.dp, Border))
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                it()
            }
        }
    }
}

private object ColumnScopeAlias

@Composable
private fun AppHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(
            imageVector = Icons.Filled.Menu,
            contentDescription = "Menu",
            tint = Primary,
            modifier = Modifier.size(22.dp)
        )
        Text(
            modifier = Modifier.weight(1f),
            text = "MOG LOG",
            color = Primary,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
        )
        Row(
            modifier = Modifier
                .height(34.dp)
                .clip(RoundedCornerShape(2.dp))
                .border(BorderStroke(2.dp, Border), RoundedCornerShape(2.dp))
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xB82A2A2A), Color(0x75141414))
                    )
                )
                .padding(horizontal = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Security,
                contentDescription = "Secure",
                tint = Primary,
                modifier = Modifier.size(17.dp)
            )
            Text(
                text = "AES",
                color = TextMuted,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black)
            )
        }
    }
}

@Composable
private fun Hero(kicker: String, title: String, subtitle: String? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .fillMaxHeight()
                .background(Primary)
        )
        Column(
            modifier = Modifier.padding(start = 14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = kicker.uppercase(),
                color = Accent,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black)
            )
            Text(
                text = title.uppercase(),
                color = TextPrimary,
                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Black)
            )
            subtitle?.let {
                Text(
                    text = it,
                    color = TextMuted,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

@Composable
private fun FeatureCard(
    title: String,
    description: String,
    badge: String,
    footer: String? = null,
    onClick: (() -> Unit)? = null
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(2.dp))
            .then(if (onClick == null) Modifier else Modifier.clickable(onClick = onClick))
            .background(
                Brush.linearGradient(
                    colorStops = arrayOf(
                        0f to Color(0x942A2A2A),
                        0.58f to Color(0x571E1E1E),
                        1f to Color(0x2E101010)
                    )
                )
            )
            .border(BorderStroke(1.dp, Border), RoundedCornerShape(2.dp))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    modifier = Modifier.weight(1f),
                    text = title.uppercase(),
                    color = TextPrimary,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                )
                Badge(text = badge)
            }
            Text(
                text = description,
                color = TextMuted,
                style = MaterialTheme.typography.bodyMedium
            )
            footer?.let {
                Text(
                    text = it.uppercase(),
                    color = TextMuted,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold)
                )
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(2.dp)
                .background(Primary)
        )
    }
}

@Composable
private fun Badge(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(2.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xE05A181B), Color(0x9E300E10))
                )
            )
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(
            text = text.replace('_', ' ').uppercase(),
            color = Primary,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
        )
    }
}

@Composable
private fun PrimaryButton(
    text: String,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    TextButton(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(if (enabled) Primary else PrimarySoft),
        enabled = enabled,
        colors = ButtonDefaults.textButtonColors(
            contentColor = Color.White,
            disabledContentColor = TextMuted
        ),
        onClick = onClick
    ) {
        Text(text.uppercase(), fontWeight = FontWeight.Black)
    }
}

private suspend fun loadActiveState(services: MogLogServices): ActiveState {
    return try {
        val user = services.userRepository.getAll().firstOrNull()
        val profile = user?.activeTrainingProfileId?.let {
            services.trainingProfileRepository.getById(it)
        }
        val plan = profile?.let {
            services.workoutPlanRepository.getByTrainingProfileId(it.id)
        }
        val logs = plan?.let {
            services.workoutLogRepository.listForPlan(it.id)
        } ?: emptyList()
        ActiveState(user = user, profile = profile, plan = plan, logs = logs)
    } catch (error: Exception) {
        ActiveState(error = error.message ?: "Could not load app state.")
    }
}

@Composable
private fun DashboardScreen(
    services: MogLogServices,
    refreshKey: Int,
    onOpen: (Destination) -> Unit,
    onOpenOnboarding: () -> Unit
) {
    var state by remember { mutableStateOf(ActiveState()) }

    LaunchedEffect(refreshKey) {
        state = withContext(Dispatchers.IO) { loadActiveState(services) }
    }

    val plan = state.plan
    val totalSessions = plan?.workouts?.size?.coerceAtLeast(1) ?: 1
    val completedThisCycle = if (plan == null) 0 else state.logs.size % totalSessions
    val progressPercent = if (plan == null) 0 else (completedThisCycle * 100) / totalSessions
    val cycleNumber = if (plan == null) 0 else state.logs.size / totalSessions + 1
    val nextWorkout = plan?.workouts?.getOrNull(completedThisCycle)
    val lastLog = state.logs.maxByOrNull { it.completedAtEpochMillis }
    val averageCompletion = state.logs
        .filter { it.totalSets > 0 }
        .takeIf { it.isNotEmpty() }
        ?.let { logs -> logs.sumOf { it.completionPercent() } / logs.size }
    val pulse = rememberInfiniteTransition(label = "dashboard-pulse")
    val progressScale by pulse.animateFloat(
        initialValue = 1f,
        targetValue = 1.035f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1700),
            repeatMode = RepeatMode.Reverse
        ),
        label = "progress-scale"
    )
    val progressGlowAlpha by pulse.animateFloat(
        initialValue = 0.18f,
        targetValue = 0.42f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1700),
            repeatMode = RepeatMode.Reverse
        ),
        label = "progress-glow"
    )

    AppScreen {
        Hero(
            kicker = "Active Objective",
            title = "OP:\n${state.profile?.primaryGoal?.name?.replace('_', ' ') ?: "MOG LOG"}"
        )

        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(164.dp)
                    .graphicsLayer {
                        scaleX = progressScale
                        scaleY = progressScale
                    }
                    .clip(RoundedCornerShape(90.dp))
                    .background(Primary.copy(alpha = progressGlowAlpha))
            )
            Column(
                modifier = Modifier
                    .size(150.dp)
                    .graphicsLayer {
                        scaleX = progressScale
                        scaleY = progressScale
                    }
                    .clip(RoundedCornerShape(90.dp))
                    .border(BorderStroke(10.dp, Primary), RoundedCornerShape(90.dp))
                    .background(Color(0x70101010)),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("$progressPercent%", color = TextPrimary, style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black))
                Text("COMPLETE", color = TextMuted, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black))
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(
                modifier = Modifier.weight(1f),
                label = "Phase",
                value = plan?.split?.name?.replace('_', ' ') ?: "SETUP"
            )
            StatCard(
                modifier = Modifier.weight(1f),
                label = "Cycle",
                value = "WEEK\n${cycleNumber.toString().padStart(2, '0')}"
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(
                modifier = Modifier.weight(1f),
                label = "Logged",
                value = state.logs.size.toString().padStart(2, '0')
            )
            StatCard(
                modifier = Modifier.weight(1f),
                label = "Avg Done",
                value = averageCompletion?.let { "$it%" } ?: "N/A"
            )
        }

        FeatureCard(
            title = "Next Assignment",
            description = state.error ?: if (nextWorkout != null) {
                "${nextWorkout.name}: ${nextWorkout.exercises.size} exercises queued."
            } else {
                "Run onboarding to generate your first adaptive plan."
            },
            badge = if (state.error != null) "Error" else if (nextWorkout != null) "Live" else "Setup",
            onClick = {
                if (nextWorkout == null) onOpenOnboarding() else onOpen(Destination.Workouts)
            }
        )

        FeatureCard(
            title = "Training Consistency",
            description = lastLog?.let { log ->
                "Last logged: ${log.workoutName} at ${log.completedAtLabel()} / ${log.summaryLabel()}."
            } ?: "No completed sessions yet. Log a workout to unlock history, completion, and duration trends.",
            badge = if (lastLog == null) "New" else lastLog.durationLabel()
        )

        PrimaryButton(
            text = if (nextWorkout == null) "Generate Plan" else "Open Training Split",
            onClick = { if (nextWorkout == null) onOpenOnboarding() else onOpen(Destination.Workouts) }
        )

        listOf(
            DashboardFeature("Biometric Intake", "Recalibrate goals, frequency, duration, and focus bias.", "Setup", null),
            DashboardFeature("Training Split", "Run the generated plan and log completed sessions.", "Train", Destination.Workouts),
            DashboardFeature("Exercise Intel", "Search movement data, muscles, equipment, and difficulty.", "Intel", Destination.Library),
            DashboardFeature("Neural Coach", "Ask the fitness-only assistant for concise training guidance.", "Coach", Destination.Ai),
            DashboardFeature("Progress Profile", "Review saved calibration and active plan state.", "PR", Destination.Profile)
        ).forEach { feature ->
            FeatureCard(
                title = feature.title,
                description = feature.description,
                badge = feature.badge,
                onClick = {
                    feature.destination?.let(onOpen) ?: onOpenOnboarding()
                }
            )
        }
    }
}

private data class DashboardFeature(
    val title: String,
    val description: String,
    val badge: String,
    val destination: Destination?
)

private enum class TrainingSection(val label: String) {
    Plan("Plan"),
    Log("Log")
}

private enum class ActiveTrainingSection(val label: String) {
    Exercise("Exercise"),
    Coach("Coach"),
    List("List")
}

@Composable
private fun StatCard(modifier: Modifier = Modifier, label: String, value: String) {
    Column(
        modifier = modifier
            .height(86.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(
                Brush.linearGradient(
                    listOf(SurfaceSoft.copy(alpha = 0.58f), Surface.copy(alpha = 0.3f))
                )
            )
            .border(BorderStroke(1.dp, Border), RoundedCornerShape(2.dp))
            .padding(14.dp)
    ) {
        Text(label.uppercase(), color = TextMuted, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black))
        Text(value.uppercase(), color = TextPrimary, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black))
    }
}

@Composable
private fun WorkoutsScreen(
    services: MogLogServices,
    refreshKey: Int,
    onChanged: () -> Unit,
    onOpenOnboarding: () -> Unit
) {
    var state by remember { mutableStateOf(ActiveState()) }
    var isLoading by remember { mutableStateOf(false) }
    var selectedWorkoutIndex by remember { mutableIntStateOf(0) }
    var selectedExercise by remember { mutableStateOf<Exercise?>(null) }
    var workoutStarted by remember { mutableStateOf(false) }
    var sessionRunKey by remember { mutableIntStateOf(0) }
    var currentExerciseIndex by remember { mutableIntStateOf(0) }
    var restRemainingSeconds by remember { mutableIntStateOf(0) }
    var restTimerRunning by remember { mutableStateOf(false) }
    var workoutPaused by remember { mutableStateOf(false) }
    var workoutElapsedSeconds by remember { mutableIntStateOf(0) }
    var exerciseElapsedSeconds by remember { mutableIntStateOf(0) }
    var trainingSection by remember { mutableStateOf(TrainingSection.Plan) }
    var activeTrainingSection by remember { mutableStateOf(ActiveTrainingSection.Exercise) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(refreshKey) {
        state = withContext(Dispatchers.IO) { loadActiveState(services) }
    }

    val fallbackTemplate = services.workoutTemplateRepository.getAllTemplates().firstOrNull()
    val displayWorkouts = state.plan?.workouts ?: fallbackTemplate?.workouts ?: emptyList()
    val nextIndex = if (displayWorkouts.isEmpty()) 0 else state.logs.size % displayWorkouts.size
    LaunchedEffect(displayWorkouts.size, nextIndex, state.plan?.id) {
        selectedWorkoutIndex = nextIndex
        workoutStarted = false
        currentExerciseIndex = 0
        restRemainingSeconds = 0
        restTimerRunning = false
        workoutPaused = false
        workoutElapsedSeconds = 0
        exerciseElapsedSeconds = 0
        trainingSection = TrainingSection.Plan
        activeTrainingSection = ActiveTrainingSection.Exercise
        sessionRunKey++
    }
    val selectedWorkout = displayWorkouts.getOrNull(selectedWorkoutIndex) ?: displayWorkouts.getOrNull(nextIndex)
    val selectedIndex = displayWorkouts.indexOf(selectedWorkout).takeIf { it >= 0 } ?: nextIndex
    val isNextWorkout = selectedIndex == nextIndex
    val completedThisCycle = if (displayWorkouts.isEmpty()) 0 else state.logs.size % displayWorkouts.size
    val cycleNumber = if (displayWorkouts.isEmpty()) 1 else state.logs.size / displayWorkouts.size + 1
    val selectedWorkoutStateKey = selectedWorkout?.stableWorkoutUiKey()
    val setProgress = remember(selectedWorkoutStateKey, sessionRunKey, refreshKey) {
        mutableStateListOf<Int>().apply {
            repeat(selectedWorkout?.exercises?.size ?: 0) {
                add(0)
            }
        }
    }
    val setTargetAdjustments = remember(selectedWorkoutStateKey, sessionRunKey, refreshKey) {
        mutableStateListOf<Int>().apply {
            repeat(selectedWorkout?.exercises?.size ?: 0) {
                add(0)
            }
        }
    }
    val setTargets = selectedWorkout?.exercises?.mapIndexed { index, workoutExercise ->
        (workoutExercise.sets + (setTargetAdjustments.getOrNull(index) ?: 0)).coerceAtLeast(1)
    } ?: emptyList()
    val completedSets = setProgress.withIndex().sumOf { (index, progress) ->
        progress.coerceAtMost(setTargets.getOrNull(index) ?: 0)
    }
    val totalSets = setTargets.sum()
    val completedExercises = setProgress.withIndex().count { (index, progress) ->
        val assignedSets = setTargets.getOrNull(index) ?: 0
        assignedSets > 0 && progress >= assignedSets
    }
    val completionPercent = if (totalSets == 0) 0 else (completedSets * 100) / totalSets
    val canLogSelectedSession = state.plan != null && selectedWorkout != null
    val finishWorkout: () -> Unit = {
        val plan = state.plan
        val workoutToLog = selectedWorkout

        if (plan != null && workoutToLog != null && !isLoading) {
            scope.launch {
                isLoading = true
                try {
                    withContext(Dispatchers.IO) {
                        services.workoutLogRepository.create(
                            WorkoutLog(
                                workoutPlanId = plan.id,
                                workoutName = workoutToLog.name,
                                durationSeconds = workoutElapsedSeconds,
                                completedSets = completedSets,
                                totalSets = totalSets,
                                completedExercises = completedExercises,
                                totalExercises = workoutToLog.exercises.size,
                                cycleIndex = cycleNumber
                            )
                        )
                    }
                    workoutStarted = false
                    workoutPaused = false
                    workoutElapsedSeconds = 0
                    exerciseElapsedSeconds = 0
                    trainingSection = TrainingSection.Log
                    activeTrainingSection = ActiveTrainingSection.Exercise
                    sessionRunKey++
                    onChanged()
                } finally {
                    isLoading = false
                }
            }
        }
    }

    LaunchedEffect(restTimerRunning, restRemainingSeconds, workoutPaused) {
        if (!workoutPaused && restTimerRunning && restRemainingSeconds > 0) {
            delay(1000)
            restRemainingSeconds = (restRemainingSeconds - 1).coerceAtLeast(0)
            if (restRemainingSeconds <= 1) {
                restTimerRunning = false
            }
        }
    }

    LaunchedEffect(workoutStarted, workoutPaused, sessionRunKey, workoutElapsedSeconds) {
        if (workoutStarted && !workoutPaused) {
            delay(1000)
            workoutElapsedSeconds++
        }
    }

    LaunchedEffect(workoutStarted, workoutPaused, sessionRunKey, currentExerciseIndex, exerciseElapsedSeconds) {
        if (workoutStarted && !workoutPaused) {
            delay(1000)
            exerciseElapsedSeconds++
        }
    }

    LaunchedEffect(currentExerciseIndex, sessionRunKey) {
        exerciseElapsedSeconds = 0
    }

    selectedExercise?.let { exercise ->
        ExerciseDetailScreen(
            exercise = exercise,
            backLabel = "Session",
            kicker = "Assigned Movement",
            onBack = { selectedExercise = null }
        )
        return
    }

    AppScreen(
        footer = if (workoutStarted && canLogSelectedSession) {
            {
                SessionFinishFooter(
                    completionPercent = completionPercent,
                    completedSets = completedSets,
                    totalSets = totalSets,
                    elapsedSeconds = workoutElapsedSeconds,
                    isLoading = isLoading,
                    onFinish = finishWorkout
                )
            }
        } else {
            null
        }
    ) {
        Hero(
            kicker = "Training Plan",
            title = state.plan?.name ?: fallbackTemplate?.name ?: "MOG LOG",
            subtitle = state.plan?.let { "${it.workoutDaysPerWeek} days / ${it.split.name}" }
                ?: "${services.workoutTemplateRepository.getAllTemplates().size} ported protocols online"
        )

        AnimatedVisibility(state.plan == null) {
            PrimaryButton(text = "Generate Plan", onClick = onOpenOnboarding)
        }

        selectedWorkout?.let { workout ->
            if (!workoutStarted) {
                TrainingSectionTabs(
                    selected = trainingSection,
                    onSelected = { trainingSection = it }
                )

                when (trainingSection) {
                    TrainingSection.Plan -> {
                        WorkoutSelectorPanel(
                            workouts = displayWorkouts,
                            selectedIndex = selectedIndex,
                            nextIndex = nextIndex,
                            exerciseRepository = services.exerciseRepository,
                            onSelect = { index ->
                                selectedWorkoutIndex = index
                                workoutStarted = false
                                currentExerciseIndex = 0
                                restRemainingSeconds = 0
                                restTimerRunning = false
                                workoutPaused = false
                                workoutElapsedSeconds = 0
                                exerciseElapsedSeconds = 0
                                trainingSection = TrainingSection.Plan
                                activeTrainingSection = ActiveTrainingSection.Exercise
                                sessionRunKey++
                            }
                        )

                        WorkoutStartPanel(
                            workout = workout,
                            selectedIndex = selectedIndex,
                            totalWorkouts = displayWorkouts.size,
                            completedThisCycle = completedThisCycle,
                            isNextWorkout = isNextWorkout,
                            exerciseRepository = services.exerciseRepository,
                            onStart = {
                                workoutStarted = true
                                activeTrainingSection = ActiveTrainingSection.Exercise
                                currentExerciseIndex = 0
                                restRemainingSeconds = 0
                                restTimerRunning = false
                                workoutPaused = false
                                workoutElapsedSeconds = 0
                                exerciseElapsedSeconds = 0
                                sessionRunKey++
                            },
                            onPreviewExercise = { exercise ->
                                selectedExercise = exercise
                            }
                        )

                        FeatureCard(
                            title = if (state.plan != null) "Generated Protocol" else "Template Core",
                            description = state.error ?: state.plan?.description
                                ?: "Kotlin split calculation and template matching are wired into the native domain layer.",
                            badge = if (state.error != null) "Error" else if (state.plan != null) "Active" else "Online"
                        )
                    }
                    TrainingSection.Log -> {
                        WorkoutHistoryPanel(logs = state.logs)
                    }
                }
            } else {
                ActiveSessionPanel(
                    workout = workout,
                    selectedIndex = selectedIndex,
                    totalWorkouts = displayWorkouts.size,
                    completedThisCycle = completedThisCycle,
                    completedExercises = completedExercises,
                    completionPercent = completionPercent,
                    isNextWorkout = isNextWorkout
                )

                ActiveTrainingSectionTabs(
                    selected = activeTrainingSection,
                    onSelected = { activeTrainingSection = it }
                )

                WorkoutRunControls(
                    workoutElapsedSeconds = workoutElapsedSeconds,
                    exerciseElapsedSeconds = exerciseElapsedSeconds,
                    isPaused = workoutPaused,
                    onPauseToggle = {
                        workoutPaused = !workoutPaused
                    },
                    onStop = {
                        workoutStarted = false
                        workoutPaused = false
                        currentExerciseIndex = 0
                        restRemainingSeconds = 0
                        restTimerRunning = false
                        workoutElapsedSeconds = 0
                        exerciseElapsedSeconds = 0
                        activeTrainingSection = ActiveTrainingSection.Exercise
                        sessionRunKey++
                    }
                )

                when (activeTrainingSection) {
                    ActiveTrainingSection.Exercise -> {
                        FocusExercisePanel(
                            position = currentExerciseIndex + 1,
                            totalExercises = workout.exercises.size,
                            workoutExercise = workout.exercises.getOrNull(currentExerciseIndex),
                            exercise = workout.exercises.getOrNull(currentExerciseIndex)?.let { workoutExercise ->
                                services.exerciseRepository.getExerciseById(workoutExercise.exerciseId)
                            },
                            completedSets = setProgress.getOrNull(currentExerciseIndex) ?: 0,
                            targetSets = setTargets.getOrNull(currentExerciseIndex)
                                ?: workout.exercises.getOrNull(currentExerciseIndex)?.sets
                                ?: 0,
                            restRemainingSeconds = restRemainingSeconds,
                            restTimerRunning = restTimerRunning,
                            workoutPaused = workoutPaused,
                            onCompleteSet = {
                                val workoutExercise = workout.exercises.getOrNull(currentExerciseIndex)
                                if (workoutExercise != null && currentExerciseIndex in setProgress.indices) {
                                    val targetSets = setTargets.getOrNull(currentExerciseIndex) ?: workoutExercise.sets
                                    val nextProgress = (setProgress[currentExerciseIndex] + 1).coerceAtMost(targetSets)
                                    val hasMoreSets = nextProgress < targetSets
                                    val hasNextExercise = currentExerciseIndex < workout.exercises.lastIndex
                                    setProgress[currentExerciseIndex] = nextProgress
                                    restRemainingSeconds = if (hasMoreSets) {
                                        workoutExercise.restTimeSeconds ?: workoutExercise.restAfterExerciseSeconds ?: 90
                                    } else {
                                        workoutExercise.restAfterExerciseSeconds ?: workoutExercise.restTimeSeconds ?: 90
                                    }
                                    restTimerRunning = restRemainingSeconds > 0 && (hasMoreSets || hasNextExercise)
                                    if (!hasMoreSets && hasNextExercise) {
                                        currentExerciseIndex++
                                    }
                                }
                            },
                            onUndoSet = {
                                if (currentExerciseIndex in setProgress.indices) {
                                    setProgress[currentExerciseIndex] = (setProgress[currentExerciseIndex] - 1).coerceAtLeast(0)
                                }
                            },
                            onAddSetTarget = {
                                if (currentExerciseIndex in setTargetAdjustments.indices) {
                                    setTargetAdjustments[currentExerciseIndex]++
                                }
                            },
                            onRemoveSetTarget = {
                                if (currentExerciseIndex in setTargetAdjustments.indices) {
                                    val currentTarget = setTargets.getOrNull(currentExerciseIndex) ?: 1
                                    if (currentTarget > 1) {
                                        setTargetAdjustments[currentExerciseIndex]--
                                        setProgress[currentExerciseIndex] = setProgress[currentExerciseIndex]
                                            .coerceAtMost(currentTarget - 1)
                                    }
                                }
                            },
                            onPreview = { exercise ->
                                selectedExercise = exercise
                            },
                            onPreviousExercise = {
                                currentExerciseIndex = (currentExerciseIndex - 1).coerceAtLeast(0)
                            },
                            onNextExercise = {
                                currentExerciseIndex = (currentExerciseIndex + 1).coerceAtMost(workout.exercises.lastIndex)
                            },
                            onSkipRest = {
                                restRemainingSeconds = 0
                                restTimerRunning = false
                            },
                            onStartRest = {
                                val workoutExercise = workout.exercises.getOrNull(currentExerciseIndex)
                                restRemainingSeconds = workoutExercise?.restTimeSeconds
                                    ?: workoutExercise?.restAfterExerciseSeconds
                                        ?: 90
                                restTimerRunning = restRemainingSeconds > 0
                            },
                            onAddRest = {
                                restRemainingSeconds += 30
                                restTimerRunning = true
                            },
                            onToggleRest = {
                                restTimerRunning = restRemainingSeconds > 0 && !restTimerRunning
                            }
                        )
                    }
                    ActiveTrainingSection.Coach -> {
                        QuickCoachPanel(
                            services = services,
                            workout = workout,
                            exerciseRepository = services.exerciseRepository,
                            completedExercises = completedSets,
                            totalExercises = totalSets
                        )
                        SessionPrepPanel(workout = workout)
                    }
                    ActiveTrainingSection.List -> {
                        workout.exercises.forEachIndexed { index, workoutExercise ->
                            val exercise = services.exerciseRepository.getExerciseById(workoutExercise.exerciseId)
                            AssignedExerciseCard(
                                position = index + 1,
                                workoutExercise = workoutExercise,
                                exercise = exercise,
                                completedSets = setProgress.getOrNull(index) ?: 0,
                                targetSets = setTargets.getOrNull(index) ?: workoutExercise.sets,
                                isFocused = index == currentExerciseIndex,
                                onSelect = {
                                    currentExerciseIndex = index
                                    activeTrainingSection = ActiveTrainingSection.Exercise
                                },
                                onCompleteSet = {
                                    if (index in setProgress.indices) {
                                        val targetSets = setTargets.getOrNull(index) ?: workoutExercise.sets
                                        val nextProgress = (setProgress[index] + 1).coerceAtMost(targetSets)
                                        val hasMoreSets = nextProgress < targetSets
                                        val hasNextExercise = index < workout.exercises.lastIndex
                                        setProgress[index] = nextProgress
                                        currentExerciseIndex = index
                                        restRemainingSeconds = if (hasMoreSets) {
                                            workoutExercise.restTimeSeconds ?: workoutExercise.restAfterExerciseSeconds ?: 90
                                        } else {
                                            workoutExercise.restAfterExerciseSeconds ?: workoutExercise.restTimeSeconds ?: 90
                                        }
                                        restTimerRunning = restRemainingSeconds > 0 && (hasMoreSets || hasNextExercise)
                                        if (!hasMoreSets && hasNextExercise) {
                                            currentExerciseIndex = index + 1
                                        }
                                    }
                                },
                                onUndoSet = {
                                    if (index in setProgress.indices) {
                                        setProgress[index] = (setProgress[index] - 1).coerceAtLeast(0)
                                    }
                                },
                                onAddSetTarget = {
                                    if (index in setTargetAdjustments.indices) {
                                        setTargetAdjustments[index]++
                                    }
                                },
                                onRemoveSetTarget = {
                                    if (index in setTargetAdjustments.indices) {
                                        val currentTarget = setTargets.getOrNull(index) ?: 1
                                        if (currentTarget > 1) {
                                            setTargetAdjustments[index]--
                                            setProgress[index] = setProgress[index].coerceAtMost(currentTarget - 1)
                                        }
                                    }
                                },
                                onPreview = {
                                    if (exercise != null) {
                                        selectedExercise = exercise
                                    }
                                }
                            )
                        }
                    }
                }

                AnimatedVisibility(state.plan != null && !isNextWorkout) {
                    FeatureCard(
                        title = "Free Training",
                        description = "You picked a workout outside the recommendation. Finishing it still adds the session to your training log.",
                        badge = "Optional"
                    )
                }
            }
        }
    }
}

@Composable
private fun TrainingSectionTabs(
    selected: TrainingSection,
    onSelected: (TrainingSection) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(2.dp))
            .background(Surface)
            .border(BorderStroke(1.dp, Border), RoundedCornerShape(2.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        TrainingSection.entries.forEach { section ->
            SectionTabButton(
                modifier = Modifier.weight(1f),
                label = section.label,
                selected = section == selected,
                onClick = { onSelected(section) }
            )
        }
    }
}

@Composable
private fun ActiveTrainingSectionTabs(
    selected: ActiveTrainingSection,
    onSelected: (ActiveTrainingSection) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(2.dp))
            .background(Surface)
            .border(BorderStroke(1.dp, Border), RoundedCornerShape(2.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        ActiveTrainingSection.entries.forEach { section ->
            SectionTabButton(
                modifier = Modifier.weight(1f),
                label = section.label,
                selected = section == selected,
                onClick = { onSelected(section) }
            )
        }
    }
}

@Composable
private fun SectionTabButton(
    modifier: Modifier = Modifier,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    TextButton(
        modifier = modifier
            .height(42.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(if (selected) Primary else Color.Transparent),
        colors = ButtonDefaults.textButtonColors(contentColor = if (selected) Color.White else TextMuted),
        onClick = onClick
    ) {
        Text(
            text = label.uppercase(),
            maxLines = 1,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black)
        )
    }
}

@Composable
private fun WorkoutSelectorPanel(
    workouts: List<Workout>,
    selectedIndex: Int,
    nextIndex: Int,
    exerciseRepository: ExerciseRepository,
    onSelect: (Int) -> Unit
) {
    DetailPanel(title = "Choose Workout") {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                workouts.forEachIndexed { index, workout ->
                    val selected = index == selectedIndex
                    TextButton(
                        modifier = Modifier
                            .width(142.dp)
                            .height(54.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(if (selected) Primary else Surface)
                            .border(BorderStroke(1.dp, if (selected) Primary else Border), RoundedCornerShape(2.dp)),
                        colors = ButtonDefaults.textButtonColors(contentColor = if (selected) Color.White else TextPrimary),
                        onClick = { onSelect(index) }
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (index == nextIndex) "NEXT" else "DAY ${index + 1}",
                                maxLines = 1,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black)
                            )
                            Text(
                                text = workout.name,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black)
                            )
                        }
                    }
                }
            }
            workouts.getOrNull(selectedIndex)?.let { workout ->
                Text(
                    text = workout.exerciseSummary(exerciseRepository),
                    color = TextMuted,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
private fun WorkoutStartPanel(
    workout: Workout,
    selectedIndex: Int,
    totalWorkouts: Int,
    completedThisCycle: Int,
    isNextWorkout: Boolean,
    exerciseRepository: ExerciseRepository,
    onStart: () -> Unit,
    onPreviewExercise: (Exercise) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(2.dp))
            .background(Brush.linearGradient(listOf(Primary, PrimaryDark, PrimarySoft)))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    if (isNextWorkout) "READY TO START" else "SELECTED WORKOUT",
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black)
                )
                Text(
                    workout.name.uppercase(),
                    color = Color.White,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black)
                )
            }
            Badge(text = "D${selectedIndex + 1}")
        }
        Text(
            "$completedThisCycle/$totalWorkouts complete this cycle / tap start when you are ready",
            color = Color.White,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            CompactMetric(
                modifier = Modifier.weight(1f),
                label = "Estimate",
                value = "${workout.durationEstimateMinutes()} min"
            )
            CompactMetric(
                modifier = Modifier.weight(1f),
                label = "Volume",
                value = "${workout.totalWorkingSets()} sets"
            )
        }
        PrimaryButton(text = "Start Workout", onClick = onStart)
    }

    DetailPanel(title = "Assigned Exercises") {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            workout.exercises.forEachIndexed { index, workoutExercise ->
                val exercise = exerciseRepository.getExerciseById(workoutExercise.exerciseId)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(2.dp))
                        .background(Surface)
                        .clickable(enabled = exercise != null) {
                            exercise?.let(onPreviewExercise)
                        }
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = (index + 1).toString().padStart(2, '0'),
                        color = Primary,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = exercise?.name?.uppercase() ?: workoutExercise.exerciseId.uppercase(),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Black)
                        )
                        Text(
                            text = "${workoutExercise.repScheme} / ${workoutExercise.restLabel()} rest",
                            color = TextMuted,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                    Badge(text = if (exercise?.videoUrl.isNullOrBlank()) "Info" else "Tutorial")
                }
            }
        }
    }
}

@Composable
private fun WorkoutRunControls(
    workoutElapsedSeconds: Int,
    exerciseElapsedSeconds: Int,
    isPaused: Boolean,
    onPauseToggle: () -> Unit,
    onStop: () -> Unit
) {
    DetailPanel(title = "Workout Control") {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CompactMetric(
                    modifier = Modifier.weight(1f),
                    label = "Workout",
                    value = workoutElapsedSeconds.toTimerLabel()
                )
                CompactMetric(
                    modifier = Modifier.weight(1f),
                    label = "Exercise",
                    value = exerciseElapsedSeconds.toTimerLabel()
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TextButton(
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(if (isPaused) Primary else Surface),
                    colors = ButtonDefaults.textButtonColors(contentColor = if (isPaused) Color.White else TextPrimary),
                    onClick = onPauseToggle
                ) {
                    Text(if (isPaused) "Continue Workout" else "Pause Workout", fontWeight = FontWeight.Black)
                }
                TextButton(
                    modifier = Modifier
                        .width(92.dp)
                        .height(46.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(PrimarySoft),
                    colors = ButtonDefaults.textButtonColors(contentColor = Accent),
                    onClick = onStop
                ) {
                    Text("Stop", fontWeight = FontWeight.Black)
                }
            }
            if (isPaused) {
                Text(
                    text = "Workout is paused. Timers and breaks continue when you resume.",
                    color = TextMuted,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
private fun SessionFinishFooter(
    completionPercent: Int,
    completedSets: Int,
    totalSets: Int,
    elapsedSeconds: Int,
    isLoading: Boolean,
    onFinish: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                modifier = Modifier.weight(1f),
                text = "$completionPercent% COMPLETE / $completedSets OF $totalSets SETS",
                color = TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black)
            )
            Badge(text = elapsedSeconds.toTimerLabel())
        }
        TextButton(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(if (isLoading) PrimarySoft else Primary),
            enabled = !isLoading,
            colors = ButtonDefaults.textButtonColors(
                contentColor = Color.White,
                disabledContentColor = TextMuted
            ),
            onClick = onFinish
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "Finish workout",
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = if (isLoading) "LOGGING SESSION" else "FINISH AND LOG SESSION",
                modifier = Modifier.padding(start = 8.dp),
                fontWeight = FontWeight.Black
            )
        }
    }
}

@Composable
private fun FocusExercisePanel(
    position: Int,
    totalExercises: Int,
    workoutExercise: com.leet.moglog.workout.WorkoutExercise?,
    exercise: Exercise?,
    completedSets: Int,
    targetSets: Int,
    restRemainingSeconds: Int,
    restTimerRunning: Boolean,
    workoutPaused: Boolean,
    onCompleteSet: () -> Unit,
    onUndoSet: () -> Unit,
    onAddSetTarget: () -> Unit,
    onRemoveSetTarget: () -> Unit,
    onPreview: (Exercise) -> Unit,
    onPreviousExercise: () -> Unit,
    onNextExercise: () -> Unit,
    onSkipRest: () -> Unit,
    onStartRest: () -> Unit,
    onAddRest: () -> Unit,
    onToggleRest: () -> Unit
) {
    if (workoutExercise == null) return

    val resolvedTargetSets = targetSets.coerceAtLeast(1)
    val setLabel = "${completedSets.coerceAtMost(resolvedTargetSets)}/$resolvedTargetSets sets"
    val canCompleteSet = completedSets < resolvedTargetSets

    DetailPanel(title = "Now Training") {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(
                        text = exercise?.name?.uppercase() ?: workoutExercise.exerciseId.uppercase(),
                        color = TextPrimary,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black)
                    )
                    Text(
                        text = "Exercise $position of $totalExercises / $setLabel / ${workoutExercise.reps} reps",
                        color = Accent,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black)
                    )
                }
                Badge(text = if (canCompleteSet) "Live" else "Done")
            }

            exercise?.description?.let { description ->
                Text(
                    text = description,
                    color = TextMuted,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CompactMetric(
                    modifier = Modifier.weight(1f),
                    label = "Work",
                    value = "${resolvedTargetSets}x${workoutExercise.reps}"
                )
                CompactMetric(
                    modifier = Modifier.weight(1f),
                    label = "Rest",
                    value = workoutExercise.restLabel()
                )
            }

            RestTimerControls(
                remainingSeconds = restRemainingSeconds,
                isRunning = restTimerRunning,
                isWorkoutPaused = workoutPaused,
                defaultRestLabel = workoutExercise.restLabel(),
                onToggle = onToggleRest,
                onStart = onStartRest,
                onAddRest = onAddRest,
                onSkipRest = onSkipRest
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TextButton(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(if (canCompleteSet) Primary else PrimarySoft),
                    enabled = canCompleteSet,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = Color.White,
                        disabledContentColor = TextMuted
                    ),
                    onClick = onCompleteSet
                ) {
                    Text(
                    text = if (canCompleteSet) "Complete Set" else "All Sets Done",
                        fontWeight = FontWeight.Black
                    )
                }
                TextButton(
                    modifier = Modifier
                        .width(74.dp)
                        .height(48.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Surface),
                    enabled = completedSets > 0,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = TextPrimary,
                        disabledContentColor = TextMuted
                    ),
                    onClick = onUndoSet
                ) {
                    Text("Undo", fontWeight = FontWeight.Black)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TextButton(
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Surface),
                    colors = ButtonDefaults.textButtonColors(contentColor = TextPrimary),
                    onClick = onAddSetTarget
                ) {
                    Text("Add Set", fontWeight = FontWeight.Black)
                }
                TextButton(
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Surface),
                    enabled = resolvedTargetSets > 1,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = TextPrimary,
                        disabledContentColor = TextMuted
                    ),
                    onClick = onRemoveSetTarget
                ) {
                    Text("Remove Set", fontWeight = FontWeight.Black)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TextButton(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Surface),
                    colors = ButtonDefaults.textButtonColors(contentColor = TextPrimary),
                    onClick = onPreviousExercise
                ) {
                    Text("Previous", fontWeight = FontWeight.Black)
                }
                TextButton(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Surface),
                    colors = ButtonDefaults.textButtonColors(contentColor = TextPrimary),
                    onClick = onNextExercise
                ) {
                    Text("Next", fontWeight = FontWeight.Black)
                }
                TextButton(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Primary),
                    enabled = exercise != null,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = Color.White,
                        disabledContentColor = TextMuted
                    ),
                    onClick = {
                        exercise?.let(onPreview)
                    }
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = "Tutorial",
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Video",
                        modifier = Modifier.padding(start = 6.dp),
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }
    }
}

@Composable
private fun RestTimerControls(
    remainingSeconds: Int,
    isRunning: Boolean,
    isWorkoutPaused: Boolean,
    defaultRestLabel: String,
    onToggle: () -> Unit,
    onStart: () -> Unit,
    onAddRest: () -> Unit,
    onSkipRest: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(2.dp))
            .background(Color(0x73101010))
            .border(BorderStroke(1.dp, Border), RoundedCornerShape(2.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "REST TIMER",
                    color = TextMuted,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black)
                )
                Text(
                    text = remainingSeconds.toTimerLabel(),
                    color = TextPrimary,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black)
                )
            }
            Badge(
                text = when {
                    isWorkoutPaused -> "Workout Paused"
                    isRunning -> "Running"
                    remainingSeconds > 0 -> "Paused"
                    else -> "Ready"
                }
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TextButton(
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (remainingSeconds == 0) Primary else Surface),
                enabled = !isWorkoutPaused,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = if (remainingSeconds == 0) Color.White else TextPrimary,
                    disabledContentColor = TextMuted
                ),
                onClick = {
                    if (remainingSeconds == 0) onStart() else onToggle()
                }
            ) {
                Text(
                    when {
                        remainingSeconds == 0 -> "Start Break"
                        isRunning -> "Pause"
                        else -> "Continue"
                    },
                    fontWeight = FontWeight.Black
                )
            }
            TextButton(
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Surface),
                enabled = !isWorkoutPaused,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = TextPrimary,
                    disabledContentColor = TextMuted
                ),
                onClick = onAddRest
            ) {
                Text("+30s", fontWeight = FontWeight.Black)
            }
            TextButton(
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Surface),
                enabled = remainingSeconds > 0 && !isWorkoutPaused,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = TextPrimary,
                    disabledContentColor = TextMuted
                ),
                onClick = onSkipRest
            ) {
                Text("Stop", fontWeight = FontWeight.Black)
            }
        }
        if (remainingSeconds == 0) {
            Text(
                text = "Break target starts at $defaultRestLabel. Completing a set also starts it automatically.",
                color = TextMuted,
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

@Composable
private fun QuickCoachPanel(
    services: MogLogServices,
    workout: Workout,
    exerciseRepository: ExerciseRepository,
    completedExercises: Int,
    totalExercises: Int
) {
    val workoutStateKey = remember(workout) { workout.stableWorkoutUiKey() }
    var input by remember(workoutStateKey) { mutableStateOf("") }
    var messages by remember(workoutStateKey) {
        mutableStateOf(
            listOf(
                ChatMessage(
                    role = ROLE_ASSISTANT,
                    content = "Ask a quick in-session question about load, form, swaps, rest, or pacing."
                )
            )
        )
    }
    var isWaiting by remember(workoutStateKey) { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val suggestions = remember(workoutStateKey, completedExercises) {
        workout.quickCoachSuggestions(exerciseRepository, completedExercises)
    }

    fun submit(question: String, fallbackAnswer: String? = null) {
        val trimmedQuestion = question.trim()
        if (trimmedQuestion.isBlank() || isWaiting) return

        input = ""
        messages = messages + ChatMessage(role = ROLE_USER, content = trimmedQuestion)
        scope.launch {
            isWaiting = true
            try {
                val contextPrompt = workout.quickCoachPrompt(
                    exerciseRepository = exerciseRepository,
                    completedExercises = completedExercises,
                    totalExercises = totalExercises,
                    question = trimmedQuestion
                )
                val answer = withContext(Dispatchers.IO) {
                    services.aiService.sendMessages(
                        listOf(AiChatTurn(role = ROLE_USER, content = contextPrompt))
                    )
                }
                messages = messages + ChatMessage(role = ROLE_ASSISTANT, content = answer)
            } catch (error: Exception) {
                val fallback = fallbackAnswer ?: workout.quickCoachFallbackAnswer(
                    exerciseRepository = exerciseRepository,
                    completedExercises = completedExercises,
                    question = trimmedQuestion
                )
                messages = messages + ChatMessage(
                    role = ROLE_ASSISTANT,
                    content = fallback
                )
            } finally {
                isWaiting = false
            }
        }
    }

    DetailPanel(title = "Quick Coach") {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            messages.takeLast(3).forEach { message ->
                QuickCoachBubble(message = message)
            }
            if (isWaiting) {
                WaitingDots()
            }
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                suggestions.forEach { suggestion ->
                    TextButton(
                        modifier = Modifier
                            .clip(RoundedCornerShape(2.dp))
                            .background(Surface),
                        enabled = !isWaiting,
                        colors = ButtonDefaults.textButtonColors(contentColor = TextPrimary),
                        onClick = { submit(suggestion.prompt, suggestion.fallbackAnswer) }
                    ) {
                        Text(
                            suggestion.label.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black)
                        )
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DarkTextField(
                    modifier = Modifier.weight(1f),
                    value = input,
                    onValueChange = { input = it },
                    placeholder = "Ask mid-set...",
                    enabled = !isWaiting
                )
                TextButton(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(if (isWaiting) PrimarySoft else Primary),
                    enabled = !isWaiting,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = Color.White,
                        disabledContentColor = TextMuted
                    ),
                    onClick = { submit(input) }
                ) {
                    if (isWaiting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(Icons.Filled.Send, contentDescription = "Ask coach")
                    }
                }
            }
        }
    }
}

private data class QuickCoachSuggestion(
    val label: String,
    val prompt: String,
    val fallbackAnswer: String
)

private fun Workout.stableWorkoutUiKey(): String {
    val exerciseKey = exercises.joinToString("|") { workoutExercise ->
        listOf(
            workoutExercise.exerciseId,
            workoutExercise.sets,
            workoutExercise.reps,
            workoutExercise.restTimeSeconds ?: 0,
            workoutExercise.restAfterExerciseSeconds ?: 0
        ).joinToString(":")
    }
    return "$name|$exerciseKey"
}

@Composable
private fun QuickCoachBubble(message: ChatMessage) {
    val isUser = message.role == ROLE_USER
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(2.dp))
                .background(if (isUser) PrimarySoft else Surface)
                .border(BorderStroke(1.dp, if (isUser) Primary else Border), RoundedCornerShape(2.dp))
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = if (isUser) "YOU" else "COACH",
                color = if (isUser) Accent else Primary,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black)
            )
            Text(
                text = message.content,
                color = TextPrimary,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

private fun Workout.quickCoachSuggestions(
    exerciseRepository: ExerciseRepository,
    completedExercises: Int
): List<QuickCoachSuggestion> {
    val currentExercise = currentCoachExerciseName(exerciseRepository, completedExercises)
    val currentRest = currentCoachRestLabel(completedExercises)

    return listOf(
        QuickCoachSuggestion(
            label = "Form cue",
            prompt = "Give me one form cue for $currentExercise.",
            fallbackAnswer = "For $currentExercise: brace first, move under control, and stop the set if reps get sloppy or painful."
        ),
        QuickCoachSuggestion(
            label = "Pick a load",
            prompt = "Help me pick the right load for $currentExercise.",
            fallbackAnswer = "Use a load that leaves 1 to 3 clean reps in reserve. If warm-up reps slow down early, drop 5 to 10 percent."
        ),
        QuickCoachSuggestion(
            label = "Swap this move",
            prompt = "Suggest a safe swap for $currentExercise.",
            fallbackAnswer = "Swap $currentExercise for a similar pattern you can do pain-free with the same rep target and controlled tempo."
        ),
        QuickCoachSuggestion(
            label = "Rest timer",
            prompt = "How long should I rest before the next set?",
            fallbackAnswer = "Rest about $currentRest. Start the next set when breathing is controlled and the target muscles feel ready."
        )
    )
}

private fun Workout.quickCoachFallbackAnswer(
    exerciseRepository: ExerciseRepository,
    completedExercises: Int,
    question: String
): String {
    val currentExercise = currentCoachExerciseName(exerciseRepository, completedExercises)
    val currentRest = currentCoachRestLabel(completedExercises)
    val normalized = question.lowercase()

    return when {
        listOf("pain", "injury", "dizzy", "dizziness", "numb").any { it in normalized } ->
            "Stop the set now. If pain, dizziness, numbness, or injury symptoms continue, get qualified medical help before training again."
        "form" in normalized || "cue" in normalized ->
            "For $currentExercise: brace first, keep the rep path controlled, and end the set before technique breaks."
        "load" in normalized || "weight" in normalized ->
            "Use a load that leaves 1 to 3 clean reps in reserve. If reps grind early, reduce the load by 5 to 10 percent."
        "swap" in normalized || "alternative" in normalized ->
            "Swap $currentExercise for the same movement pattern and keep the same reps. Choose the pain-free option you can control best."
        "rest" in normalized || "break" in normalized || "timer" in normalized ->
            "Rest about $currentRest. Add 30 seconds if your breathing or setup still feels rushed."
        else ->
            "Keep the next set controlled: brace, use the planned reps, leave 1 to 3 reps in reserve, and stop if anything feels sharp or unsafe."
    }
}

private fun Workout.currentCoachExerciseName(
    exerciseRepository: ExerciseRepository,
    completedExercises: Int
): String {
    val workoutExercise = currentCoachWorkoutExercise(completedExercises) ?: exercises.firstOrNull()
    return workoutExercise?.let { exerciseRepository.getExerciseById(it.exerciseId)?.name ?: it.exerciseId }
        ?: "the current exercise"
}

private fun Workout.currentCoachRestLabel(completedExercises: Int): String {
    return currentCoachWorkoutExercise(completedExercises)?.restLabel()
        ?: exercises.firstOrNull()?.restLabel()
        ?: "60 to 90 seconds"
}

private fun Workout.currentCoachWorkoutExercise(completedExercises: Int): com.leet.moglog.workout.WorkoutExercise? {
    if (exercises.isEmpty()) return null

    var remainingCompletedSets = completedExercises.coerceAtLeast(0)
    exercises.forEach { workoutExercise ->
        if (remainingCompletedSets < workoutExercise.sets) {
            return workoutExercise
        }
        remainingCompletedSets -= workoutExercise.sets
    }
    return exercises.last()
}

private fun Workout.quickCoachPrompt(
    exerciseRepository: ExerciseRepository,
    completedExercises: Int,
    totalExercises: Int,
    question: String
): String {
    val assignedExercises = exercises.joinToString("; ") { workoutExercise ->
        val exerciseName = exerciseRepository.getExerciseById(workoutExercise.exerciseId)?.name ?: workoutExercise.exerciseId
        "$exerciseName ${workoutExercise.repScheme}, rest ${workoutExercise.restLabel()}"
    }

    return """
        The user is mid-workout in MogLog.
        Current session: $name.
        Completed work: $completedExercises of $totalExercises working sets.
        Assigned work: $assignedExercises.
        Answer the user's in-session fitness question with practical, concise advice. If they mention sharp pain, injury, dizziness, or numbness, tell them to stop the set and seek qualified help.
        User question: $question
    """.trimIndent()
}

@Composable
private fun WorkoutHistoryPanel(logs: List<WorkoutLog>) {
    DetailPanel(title = "Training Log") {
        if (logs.isEmpty()) {
            Text(
                text = "No completed sessions yet. Your first logged workout will start the cycle history.",
                color = TextMuted,
                style = MaterialTheme.typography.bodyMedium
            )
        } else {
            val sortedLogs = logs.sortedByDescending { it.completedAtEpochMillis }
            val averageCompletion = sortedLogs
                .filter { it.totalSets > 0 }
                .takeIf { it.isNotEmpty() }
                ?.let { completedLogs -> completedLogs.sumOf { it.completionPercent() } / completedLogs.size }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CompactMetric(
                        modifier = Modifier.weight(1f),
                        label = "Sessions",
                        value = sortedLogs.size.toString()
                    )
                    CompactMetric(
                        modifier = Modifier.weight(1f),
                        label = "Avg Done",
                        value = averageCompletion?.let { "$it%" } ?: "N/A"
                    )
                }
                sortedLogs.take(6).forEach { log ->
                    WorkoutLogRow(log = log)
                }
                Text(
                    text = "Recovery target: hydrate, note load changes, and keep at least one easy day between repeated heavy patterns.",
                    color = Accent,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black)
                )
            }
        }
    }
}

@Composable
private fun WorkoutLogRow(log: WorkoutLog) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(2.dp))
            .background(Surface)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = Icons.Filled.CheckCircle,
            contentDescription = null,
            tint = Primary,
            modifier = Modifier.size(20.dp)
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = log.workoutName.uppercase(),
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Black)
            )
            Text(
                text = "${log.completedAtLabel()} / ${log.summaryLabel()}",
                color = TextMuted,
                style = MaterialTheme.typography.labelMedium
            )
        }
        Badge(text = "W${log.cycleIndex}")
    }
}

@Composable
private fun ActiveSessionPanel(
    workout: Workout,
    selectedIndex: Int,
    totalWorkouts: Int,
    completedThisCycle: Int,
    completedExercises: Int,
    completionPercent: Int,
    isNextWorkout: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(2.dp))
            .background(Brush.linearGradient(listOf(Primary, PrimaryDark, PrimarySoft)))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    if (isNextWorkout) "NEXT SESSION" else "SESSION PREVIEW",
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black)
                )
                Text(
                    workout.name.uppercase(),
                    color = Color.White,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black)
                )
            }
            Badge(text = "D${selectedIndex + 1}")
        }
        Text(
            "$completedThisCycle/$totalWorkouts complete this cycle / $completedExercises/${workout.exercises.size} moves done / $completionPercent%",
            color = Color.White,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            CompactMetric(
                modifier = Modifier.weight(1f),
                label = "Estimate",
                value = "${workout.durationEstimateMinutes()} min"
            )
            CompactMetric(
                modifier = Modifier.weight(1f),
                label = "Volume",
                value = "${workout.totalWorkingSets()} sets"
            )
        }
    }
}

@Composable
private fun SessionPrepPanel(workout: Workout) {
    DetailPanel(title = "Session Prep") {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            TutorialStep(
                number = 1,
                text = "Warm up for ${workout.warmupMinutes()} minutes with easy cardio, ramp-up sets, and the first movement pattern."
            )
            TutorialStep(
                number = 2,
                text = "Preview any unfamiliar exercise before loading it, then use the checklist as you move through the session."
            )
            TutorialStep(
                number = 3,
                text = "Keep ${workout.averageRestLabel()} between working sets unless a card gives a specific rest target."
            )
        }
    }
}

@Composable
private fun AssignedExerciseCard(
    position: Int,
    workoutExercise: com.leet.moglog.workout.WorkoutExercise,
    exercise: Exercise?,
    completedSets: Int,
    targetSets: Int,
    isFocused: Boolean,
    onSelect: () -> Unit,
    onCompleteSet: () -> Unit,
    onUndoSet: () -> Unit,
    onAddSetTarget: () -> Unit,
    onRemoveSetTarget: () -> Unit,
    onPreview: () -> Unit
) {
    val resolvedTargetSets = targetSets.coerceAtLeast(1)
    val isComplete = completedSets >= resolvedTargetSets
    val progressLabel = "${completedSets.coerceAtMost(resolvedTargetSets)}/$resolvedTargetSets"

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSelect)
            .clip(RoundedCornerShape(2.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        when {
                            isFocused -> PrimarySoft.copy(alpha = 0.9f)
                            isComplete -> PrimarySoft.copy(alpha = 0.62f)
                            else -> SurfaceSoft.copy(alpha = 0.62f)
                        },
                        Surface.copy(alpha = 0.42f)
                    )
                )
            )
            .border(BorderStroke(1.dp, if (isFocused || isComplete) Primary else Border), RoundedCornerShape(2.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (isComplete) Primary else PrimarySoft)
                    .border(BorderStroke(1.dp, Primary), RoundedCornerShape(2.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    position.toString().padStart(2, '0'),
                    color = Color.White,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    text = (exercise?.name ?: workoutExercise.exerciseId).uppercase(),
                    color = TextPrimary,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                )
                Text(
                    text = exercise?.description ?: "Movement data is missing from the local exercise library.",
                    color = TextMuted,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Badge(text = if (isFocused) "Now" else if (isComplete) "Done" else "$progressLabel sets")
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            CompactMetric(
                modifier = Modifier.weight(1f),
                label = "Work",
                value = "${resolvedTargetSets}x${workoutExercise.reps}"
            )
            CompactMetric(
                modifier = Modifier.weight(1f),
                label = "Rest",
                value = workoutExercise.restLabel()
            )
        }

        exercise?.let { loadedExercise ->
            Text(
                text = loadedExercise.muscleTarget
                    .take(3)
                    .joinToString(" / ") { it.muscle.name.toDisplayLabel() },
                color = Accent,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black)
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TextButton(
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Surface),
                colors = ButtonDefaults.textButtonColors(contentColor = TextPrimary),
                onClick = onAddSetTarget
            ) {
                Text("+ Set", fontWeight = FontWeight.Black)
            }
            TextButton(
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Surface),
                enabled = resolvedTargetSets > 1,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = TextPrimary,
                    disabledContentColor = TextMuted
                ),
                onClick = onRemoveSetTarget
            ) {
                Text("- Set", fontWeight = FontWeight.Black)
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TextButton(
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Primary),
                enabled = exercise != null,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = Color.White,
                    disabledContentColor = TextMuted
                ),
                onClick = onPreview
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = "Preview tutorial",
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Preview",
                    modifier = Modifier.padding(start = 8.dp),
                    fontWeight = FontWeight.Black
                )
            }
            TextButton(
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (isComplete) PrimarySoft else Primary),
                enabled = !isComplete,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = Color.White,
                    disabledContentColor = Accent
                ),
                onClick = onCompleteSet
            ) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "Complete set",
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = if (isComplete) "Done" else "Set",
                    modifier = Modifier.padding(start = 8.dp),
                    fontWeight = FontWeight.Black
                )
            }
            TextButton(
                modifier = Modifier
                    .width(58.dp)
                    .height(44.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Surface),
                enabled = completedSets > 0,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = TextPrimary,
                    disabledContentColor = TextMuted
                ),
                onClick = onUndoSet
            ) {
                Text("Undo", fontWeight = FontWeight.Black)
            }
        }
    }
}

@Composable
private fun CompactMetric(modifier: Modifier = Modifier, label: String, value: String) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(2.dp))
            .background(Color(0x73101010))
            .border(BorderStroke(1.dp, Border), RoundedCornerShape(2.dp))
            .padding(horizontal = 10.dp, vertical = 9.dp)
    ) {
        Text(
            label.uppercase(),
            color = TextMuted,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black)
        )
        Text(
            value.uppercase(),
            color = TextPrimary,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Black)
        )
    }
}

private fun Workout.exerciseSummary(exerciseRepository: ExerciseRepository): String {
    val names = exercises.take(4).map { workoutExercise ->
        exerciseRepository.getExerciseById(workoutExercise.exerciseId)?.name ?: workoutExercise.exerciseId
    }
    return if (names.isEmpty()) "${exercises.size} exercises assigned." else names.joinToString(", ")
}

private fun Workout.totalWorkingSets(): Int = exercises.sumOf { it.sets }

private fun Workout.durationEstimateMinutes(): Int {
    val liftingMinutes = totalWorkingSets() * 2
    val restMinutes = exercises.sumOf { exercise ->
        val restSeconds = exercise.restTimeSeconds ?: exercise.restAfterExerciseSeconds ?: 90
        ((restSeconds * exercise.sets) / 60).coerceAtLeast(1)
    }
    return (warmupMinutes() + liftingMinutes + restMinutes).coerceAtLeast(20)
}

private fun Workout.warmupMinutes(): Int =
    when {
        totalWorkingSets() >= 20 -> 10
        exercises.size >= 5 -> 8
        else -> 6
    }

private fun Workout.averageRestLabel(): String {
    val restSeconds = exercises
        .mapNotNull { it.restTimeSeconds ?: it.restAfterExerciseSeconds }
        .takeIf { it.isNotEmpty() }
        ?.average()
        ?.toInt()
        ?: 90
    return restSeconds.toRestLabel()
}

private fun com.leet.moglog.workout.WorkoutExercise.restLabel(): String =
    (restTimeSeconds ?: restAfterExerciseSeconds ?: 90).toRestLabel()

private fun Int.toRestLabel(): String =
    if (this >= 60) {
        val minutes = this / 60
        val seconds = this % 60
        if (seconds == 0) "${minutes}m" else "${minutes}m ${seconds}s"
    } else {
        "${this}s"
    }

private fun Int.toTimerLabel(): String {
    val safeSeconds = coerceAtLeast(0)
    val minutes = safeSeconds / 60
    val seconds = safeSeconds % 60
    return "${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}"
}

private fun WorkoutLog.completedAtLabel(): String {
    val formatter = java.time.format.DateTimeFormatter.ofPattern("MMM d / HH:mm")
    return java.time.Instant
        .ofEpochMilli(completedAtEpochMillis)
        .atZone(java.time.ZoneId.systemDefault())
        .format(formatter)
}

private fun WorkoutLog.durationLabel(): String =
    if (durationSeconds > 0) durationSeconds.toTimerLabel() else "No timer"

private fun WorkoutLog.completionPercent(): Int =
    if (totalSets <= 0) 0 else (completedSets * 100) / totalSets

private fun WorkoutLog.summaryLabel(): String {
    val setSummary = if (totalSets > 0) {
        "$completedSets/$totalSets sets"
    } else {
        "sets not tracked"
    }
    val movementSummary = if (totalExercises > 0) {
        "$completedExercises/$totalExercises moves"
    } else {
        "moves not tracked"
    }

    return "${completionPercent()}% / $setSummary / $movementSummary / ${durationLabel()}"
}

@Composable
private fun LibraryScreen(
    services: MogLogServices,
    resetRequest: Int
) {
    var query by remember { mutableStateOf("") }
    var difficulty by remember { mutableStateOf<Difficulty?>(null) }
    var equipment by remember { mutableStateOf<Equipment?>(null) }
    var muscleRegion by remember { mutableStateOf<MuscleRegion?>(null) }
    var selectedExercise by remember { mutableStateOf<Exercise?>(null) }
    var entered by remember { mutableStateOf(false) }
    val introAlpha by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(420),
        label = "library-intro-alpha"
    )
    val introOffset by animateFloatAsState(
        targetValue = if (entered) 0f else 16f,
        animationSpec = tween(420),
        label = "library-intro-offset"
    )
    val allExercises = remember { services.exerciseRepository.getAllExercises() }
    val filteredExercises = remember(query, difficulty, equipment, muscleRegion) {
        val normalizedQuery = query.trim()
        val searchedExercises = if (normalizedQuery.isBlank()) {
            allExercises
        } else {
            allExercises.filter { exercise ->
                exercise.name.contains(normalizedQuery, ignoreCase = true) ||
                    exercise.description.contains(normalizedQuery, ignoreCase = true) ||
                    exercise.muscleTarget.any { target ->
                        target.muscle.name.toDisplayLabel().contains(normalizedQuery, ignoreCase = true) ||
                            target.muscle.group.name.toDisplayLabel().contains(normalizedQuery, ignoreCase = true) ||
                            target.muscle.group.region.name.toDisplayLabel().contains(normalizedQuery, ignoreCase = true)
                    }
            }
        }

        services.exerciseFilterService.filterExercises(
            exercises = searchedExercises,
            difficulty = difficulty,
            requiredEquipment = equipment?.let { setOf(it) } ?: emptySet(),
            muscleRegion = muscleRegion
        )
    }
    val hasActiveFilters = query.isNotBlank() || difficulty != null || equipment != null || muscleRegion != null

    fun clearFilters() {
        query = ""
        difficulty = null
        equipment = null
        muscleRegion = null
    }

    LaunchedEffect(Unit) {
        entered = true
    }

    LaunchedEffect(resetRequest) {
        if (resetRequest > 0) {
            selectedExercise = null
            clearFilters()
        }
    }

    selectedExercise?.let { exercise ->
        ExerciseDetailScreen(
            exercise = exercise,
            onBack = { selectedExercise = null }
        )
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(Background, Color(0xFF171111), Background)
                )
            )
            .padding(horizontal = 20.dp)
            .graphicsLayer {
                alpha = introAlpha
                translationY = introOffset
            },
        contentPadding = androidx.compose.foundation.layout.PaddingValues(top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { AppHeader() }
        item {
            Hero(
                kicker = "Exercise Intel",
                title = "Movement Library",
                subtitle = "${filteredExercises.size} of ${allExercises.size} movements online"
            )
        }
        item {
            DarkTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = "Search exercise, cue, or description..."
            )
        }
        item {
            ChipGroup(
                label = "Difficulty",
                options = listOf(null) + Difficulty.entries,
                selected = difficulty,
                title = { it?.name?.replace('_', ' ') ?: "ALL" },
                onSelect = { difficulty = it }
            )
        }
        item {
            ChipGroup(
                label = "Muscle Region",
                options = listOf(null) + MuscleRegion.entries,
                selected = muscleRegion,
                title = { it?.name?.replace('_', ' ') ?: "ALL" },
                onSelect = { muscleRegion = it }
            )
        }
        item {
            ChipGroup(
                label = "Equipment",
                options = listOf(null, Equipment.BARBELL, Equipment.DUMBBELL, Equipment.MACHINE, Equipment.CABLE, Equipment.BODYWEIGHT),
                selected = equipment,
                title = { it?.name?.replace('_', ' ') ?: "ALL" },
                onSelect = { equipment = it }
            )
        }
        if (hasActiveFilters) {
            item {
                TextButton(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Surface),
                    colors = ButtonDefaults.textButtonColors(contentColor = TextPrimary),
                    onClick = ::clearFilters
                ) {
                    Text("CLEAR FILTERS", fontWeight = FontWeight.Black)
                }
            }
        }
        if (filteredExercises.isEmpty()) {
            item {
                FeatureCard(
                    title = "No Matches",
                    description = "Try clearing filters or searching another muscle, movement, or equipment type.",
                    badge = "Adjust",
                    onClick = ::clearFilters
                )
            }
        } else {
            items(
                items = filteredExercises,
                key = { it.id }
            ) { exercise ->
                FeatureCard(
                    title = exercise.name,
                    description = exercise.description,
                    badge = if (exercise.videoUrl.isNullOrBlank()) exercise.difficulty.name else "Video",
                    footer = exercise.exerciseFooterLabel(),
                    onClick = { selectedExercise = exercise }
                )
            }
        }
    }
}

@Composable
private fun ExerciseDetailScreen(
    exercise: Exercise,
    backLabel: String = "Library",
    kicker: String = "Movement Detail",
    onBack: () -> Unit
) {
    val primaryTargets = exercise.muscleTarget
        .sortedByDescending { it.effectivenessLevel.ordinal }
        .take(4)
    val tutorialSteps = exercise.tutorialSteps()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(Background, Color(0xFF171111), Background)
                )
            )
            .padding(horizontal = 20.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { AppHeader() }
        item {
            TextButton(
                modifier = Modifier
                    .clip(RoundedCornerShape(2.dp))
                    .border(BorderStroke(1.dp, Border), RoundedCornerShape(2.dp)),
                colors = ButtonDefaults.textButtonColors(contentColor = TextPrimary),
                onClick = onBack
            ) {
                Icon(
                    imageVector = Icons.Filled.ArrowBack,
                    contentDescription = null,
                    tint = TextPrimary
                )
                Text(
                    text = backLabel,
                    modifier = Modifier.padding(start = 8.dp),
                    fontWeight = FontWeight.Black
                )
            }
        }
        item {
            Hero(
                kicker = kicker,
                title = exercise.name,
                subtitle = "${exercise.difficulty.name.toDisplayLabel()} / ${exercise.equipment.joinToString(", ") { it.name.toDisplayLabel() }}"
            )
        }
        item {
            ExerciseVideoPlayer(videoUrl = exercise.videoUrl)
        }
        item {
            DetailPanel(title = "Description") {
                Text(
                    text = exercise.description,
                    color = TextMuted,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
        item {
            DetailPanel(title = "Tutorial") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    tutorialSteps.forEachIndexed { index, step ->
                        TutorialStep(
                            number = index + 1,
                            text = step
                        )
                    }
                }
            }
        }
        item {
            DetailPanel(title = "Primary Targets") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    primaryTargets.forEach { target ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = target.muscle.name.toDisplayLabel(),
                                color = TextPrimary,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Badge(text = target.effectivenessLevel.name)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExerciseVideoPlayer(videoUrl: String?) {
    val context = LocalContext.current
    val normalizedVideoUrl = remember(videoUrl) { videoUrl?.trim()?.takeIf { it.isNotEmpty() } }
    val youtubeVideoId = remember(normalizedVideoUrl) { normalizedVideoUrl?.toYouTubeVideoId() }
    val youtubeWatchUrl = remember(youtubeVideoId) { youtubeVideoId?.let { "https://www.youtube.com/watch?v=$it" } }
    val isGif = remember(normalizedVideoUrl) { normalizedVideoUrl?.isGifUrl() == true }
    val gifClient = remember { OkHttpClient() }
    var playbackError by remember(normalizedVideoUrl) { mutableStateOf<String?>(null) }
    var gifDrawable by remember(normalizedVideoUrl) { mutableStateOf<Drawable?>(null) }
    val playerHeight = if (youtubeVideoId != null || isGif) 360.dp else 236.dp

    LaunchedEffect(normalizedVideoUrl, isGif) {
        if (!isGif || normalizedVideoUrl == null) {
            gifDrawable = null
            return@LaunchedEffect
        }

        playbackError = null
        gifDrawable = null

        val gifResult = withContext(Dispatchers.IO) {
            runCatching {
                val request = Request.Builder()
                    .url(normalizedVideoUrl)
                    .header("User-Agent", "Mozilla/5.0 (Android) MogLog/1.0")
                    .build()

                gifClient.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        error("GIF request failed (${response.code})")
                    }

                    ImageDecoder.decodeDrawable(
                        ImageDecoder.createSource(ByteBuffer.wrap(response.body.bytes()))
                    ).apply {
                        if (this is AnimatedImageDrawable) {
                            repeatCount = AnimatedImageDrawable.REPEAT_INFINITE
                        }
                    }
                }
            }
        }

        gifResult
            .onSuccess { drawable ->
                gifDrawable = drawable
                (drawable as? AnimatedImageDrawable)?.start()
            }
            .onFailure { error ->
                playbackError = error.localizedMessage ?: "This GIF could not be loaded in-app."
            }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(playerHeight)
            .clip(RoundedCornerShape(2.dp))
            .background(Color.Black)
            .border(BorderStroke(1.dp, Border), RoundedCornerShape(2.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (normalizedVideoUrl == null) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Badge(text = "Video pending")
                Text(
                    text = "Tutorial video will appear here once a source is added.",
                    color = TextMuted,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        } else if (isGif) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { context ->
                    ImageView(context).apply {
                        setBackgroundColor(android.graphics.Color.BLACK)
                        scaleType = ImageView.ScaleType.FIT_CENTER
                        adjustViewBounds = false
                    }
                },
                update = { imageView ->
                    imageView.setImageDrawable(gifDrawable)
                },
                onRelease = { imageView ->
                    (imageView.drawable as? AnimatedImageDrawable)?.stop()
                    imageView.setImageDrawable(null)
                }
            )
            if (gifDrawable == null && playbackError == null) {
                CircularProgressIndicator(
                    color = Primary,
                    strokeWidth = 2.dp
                )
            }
            playbackError?.let { errorText ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = errorText,
                        color = Danger,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    TextButton(
                        modifier = Modifier.background(Color(0xCC090909), RoundedCornerShape(2.dp)),
                        colors = ButtonDefaults.textButtonColors(contentColor = TextPrimary),
                        onClick = {
                            openExternalVideo(context, normalizedVideoUrl)
                        }
                    ) {
                        Text(
                            text = "Open externally",
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
            ) {
                Badge(text = "GIF")
            }
        } else if (youtubeVideoId != null) {
            val videoHtml = remember(youtubeVideoId) {
                buildYouTubeEmbedHtml(youtubeVideoId)
            }
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { context ->
                    WebView(context).apply {
                        setBackgroundColor(android.graphics.Color.BLACK)
                        webChromeClient = WebChromeClient()
                        webViewClient = WebViewClient()
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.mediaPlaybackRequiresUserGesture = false
                        settings.cacheMode = WebSettings.LOAD_DEFAULT
                        settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                        settings.loadsImagesAutomatically = true
                        CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
                        loadDataWithBaseURL(
                            "https://www.youtube.com",
                            videoHtml,
                            "text/html",
                            "UTF-8",
                            null
                        )
                    }
                },
                update = { webView ->
                    val currentId = webView.tag as? String
                    if (currentId != youtubeVideoId) {
                        webView.tag = youtubeVideoId
                        webView.loadDataWithBaseURL(
                            "https://www.youtube.com",
                            videoHtml,
                            "text/html",
                            "UTF-8",
                            null
                        )
                    }
                },
                onRelease = { webView ->
                    webView.apply {
                        stopLoading()
                        loadUrl("about:blank")
                        clearHistory()
                        destroy()
                    }
                }
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
            ) {
                Badge(text = "YouTube")
            }
            TextButton(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
                    .background(Color(0xCC090909), RoundedCornerShape(2.dp)),
                colors = ButtonDefaults.textButtonColors(contentColor = TextPrimary),
                onClick = {
                    youtubeWatchUrl?.let { openExternalVideo(context, it) }
                }
            ) {
                Text(
                    text = "Open",
                    fontWeight = FontWeight.Black
                )
            }
        } else {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { context ->
                    PlayerView(context).apply {
                        setBackgroundColor(android.graphics.Color.BLACK)
                        useController = true
                        player = ExoPlayer.Builder(context).build().apply {
                            repeatMode = Player.REPEAT_MODE_ONE
                            playWhenReady = true
                            addListener(object : Player.Listener {
                                override fun onPlaybackStateChanged(playbackState: Int) {
                                    if (playbackState == Player.STATE_READY) {
                                        playbackError = null
                                    }
                                }

                                override fun onPlayerError(error: PlaybackException) {
                                    playbackError = error.localizedMessage ?: "This link could not be played in-app."
                                }
                            })
                            setMediaItem(MediaItem.fromUri(normalizedVideoUrl))
                            prepare()
                        }
                    }
                },
                update = { playerView ->
                    val currentUrl = playerView.tag as? String
                    if (currentUrl != normalizedVideoUrl) {
                        playbackError = null
                        playerView.tag = normalizedVideoUrl
                        playerView.player?.apply {
                            setMediaItem(MediaItem.fromUri(normalizedVideoUrl))
                            prepare()
                            playWhenReady = true
                        }
                    }
                },
                onRelease = { playerView ->
                    playerView.player?.release()
                    playerView.player = null
                }
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
            ) {
                Badge(text = "MP4")
            }
            if (playbackError != null) {
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = playbackError ?: "",
                        color = TextMuted,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    TextButton(
                        colors = ButtonDefaults.textButtonColors(contentColor = TextPrimary),
                        onClick = {
                            openExternalVideo(context, normalizedVideoUrl)
                        }
                    ) {
                        Text(
                            text = "Open externally",
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
        }
    }
}

private fun buildYouTubeEmbedHtml(videoId: String): String {
    return """
    <!doctype html>
    <html>
        <head>
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <style>
                html, body {
                    margin: 0;
                    width: 100%;
                    height: 100%;
                    overflow: hidden;
                    background: #000000;
                }
                iframe {
                    width: 100%;
                    height: 100%;
                    border: 0;
                    background: #000000;
                }
            </style>
        </head>
        <body>
            <iframe
                src="https://www.youtube.com/embed/$videoId?playsinline=1&rel=0&modestbranding=1&autoplay=0"
                title="Exercise video"
                allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share"
                allowfullscreen>
            </iframe>
        </body>
    </html>
    """.trimIndent()
}

private fun String.isGifUrl(): Boolean =
    substringBefore("?").endsWith(".gif", ignoreCase = true)

private fun String.toYouTubeVideoId(): String? {
    val trimmed = trim()
    return when {
        "youtube.com/shorts/" in trimmed -> trimmed.substringAfter("youtube.com/shorts/").substringBefore("?").substringBefore("/")
        "youtube.com/watch" in trimmed -> trimmed.substringAfter("v=", "").substringBefore("&").substringBefore("?")
        "youtu.be/" in trimmed -> trimmed.substringAfter("youtu.be/").substringBefore("?").substringBefore("/")
        "youtube.com/embed/" in trimmed -> trimmed.substringAfter("youtube.com/embed/").substringBefore("?").substringBefore("/")
        else -> null
    }?.takeIf { it.isNotBlank() }
}

private fun openExternalVideo(context: Context, url: String) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
        addCategory(Intent.CATEGORY_BROWSABLE)
        if (context !is Activity) {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    try {
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        // Ignore if the device has no handler for the URL.
    }
}

@Composable
private fun DetailPanel(
    title: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(2.dp))
            .background(Color(0xAA151517))
            .border(BorderStroke(1.dp, Border), RoundedCornerShape(2.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = title.uppercase(),
            color = Primary,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black)
        )
        content()
    }
}

@Composable
private fun TutorialStep(
    number: Int,
    text: String
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(PrimarySoft)
                .border(BorderStroke(1.dp, Primary), RoundedCornerShape(2.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = number.toString(),
                color = Accent,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black)
            )
        }
        Text(
            modifier = Modifier.weight(1f),
            text = text,
            color = TextMuted,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

private fun Exercise.tutorialSteps(): List<String> {
    if (id == "lat_pulldown") {
        return listOf(
            "Set the thigh pad tight enough that your hips stay down while the cable pulls upward.",
            "Grip the bar slightly wider than shoulder width, lean back only a little, and brace your ribs down.",
            "Start each rep by driving your elbows down toward your sides instead of pulling with your hands.",
            "Pull to upper chest height, pause briefly, then let the bar rise until your lats are stretched without shrugging.",
            "Keep the torso quiet. If you need to swing, reduce the load."
        )
    }

    val mainMuscle = muscleTarget.firstOrNull()?.muscle?.name?.toDisplayLabel() ?: "target muscle"
    val equipmentText = equipment.firstOrNull()?.name?.toDisplayLabel()?.lowercase() ?: "setup"
    return listOf(
        "Set up the $equipmentText so the movement path feels controlled before loading the exercise heavily.",
        "Brace your trunk, keep the joints stacked, and begin each rep from a stable position.",
        "Move through the full range you can control while keeping tension on the $mainMuscle.",
        "Pause briefly where the target muscle is most challenged, then return with a slow eccentric.",
        "Stop the set when technique breaks or momentum takes over."
    )
}

private fun Exercise.exerciseFooterLabel(): String {
    val regionLabel = muscleTarget
        .map { it.muscle.group.region }
        .distinct()
        .take(2)
        .joinToString(" / ") { it.name.toDisplayLabel() }
    val equipmentLabel = equipment
        .take(3)
        .joinToString(", ") { it.name.toDisplayLabel() }

    return listOf(regionLabel, equipmentLabel)
        .filter { it.isNotBlank() }
        .joinToString(" - ")
}

private fun String.toDisplayLabel(): String =
    lowercase()
        .split('_')
        .joinToString(" ") { part -> part.replaceFirstChar { char -> char.uppercase() } }

@Composable
private fun ProfileScreen(
    services: MogLogServices,
    refreshKey: Int,
    onboardingRequest: Int
) {
    var state by remember { mutableStateOf(ActiveState()) }
    var showOnboarding by remember { mutableStateOf(false) }

    LaunchedEffect(refreshKey, showOnboarding) {
        state = withContext(Dispatchers.IO) { loadActiveState(services) }
    }

    LaunchedEffect(onboardingRequest) {
        if (onboardingRequest > 0) {
            showOnboarding = true
        }
    }

    if (showOnboarding || state.user == null) {
        OnboardingScreen(
            services = services,
            onFinished = { showOnboarding = false }
        )
        return
    }

    AppScreen {
        Hero(kicker = "Progress Profile", title = state.user?.displayName ?: "Profile")
        FeatureCard(
            title = "Mission Profile",
            description = state.error ?: state.profile?.let {
                "${it.primaryGoal.name.toDisplayLabel()} / ${it.fitnessLevel.name.toDisplayLabel()} / ${it.trainingDays.size} days per week"
            } ?: "No active profile yet. Run onboarding to generate your first plan.",
            badge = if (state.error != null) "Error" else if (state.profile != null) "Active" else "Empty"
        )
        FeatureCard(
            title = "Training Parameters",
            description = state.profile?.let {
                "${it.sessionDuration} minute sessions at ${it.trainingLocation.name.toDisplayLabel()}. Focus: ${it.trainingFocus.name.toDisplayLabel()}."
            } ?: "Your calibration choices will appear here after onboarding.",
            badge = state.profile?.trainingStyle?.name ?: "Setup"
        )
        FeatureCard(
            title = "Equipment Ready",
            description = state.profile?.availableEquipment
                ?.takeIf { it.isNotEmpty() }
                ?.joinToString(", ") { it.name.toDisplayLabel() }
                ?: "Equipment choices will appear here after calibration.",
            badge = state.profile?.availableEquipment?.size?.let { "$it items" } ?: "Gear"
        )
        FeatureCard(
            title = "Active Plan",
            description = state.plan?.let {
                "${it.name}. ${it.workouts.size} workouts generated from the Kotlin template rules."
            } ?: "No generated plan is active yet.",
            badge = state.plan?.split?.name ?: "Plan"
        )
        PrimaryButton(text = "Recalibrate Profile") {
            showOnboarding = true
        }
    }
}

@Composable
private fun OnboardingScreen(
    services: MogLogServices,
    onFinished: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var primaryGoal by remember { mutableStateOf(PrimaryGoal.HYPERTROPHY) }
    var fitnessLevel by remember { mutableStateOf(FitnessLevel.INTERMEDIATE) }
    var trainingFocus by remember { mutableStateOf(TrainingFocus.BALANCED) }
    var trainingFrequency by remember { mutableIntStateOf(4) }
    var sessionDuration by remember { mutableIntStateOf(45) }
    var trainingLocation by remember { mutableStateOf(TrainingLocation.GYM) }
    var availableEquipment by remember { mutableStateOf(defaultEquipmentForLocation(TrainingLocation.GYM)) }
    var loading by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val canGeneratePlan = !loading && availableEquipment.isNotEmpty()

    AppScreen {
        Hero(
            kicker = "Initiate Next Phase",
            title = "Mission Briefing",
            subtitle = "Calibrate the profile that generates your first MogLog plan."
        )

        Text("IDENTIFICATION", color = Primary, fontWeight = FontWeight.Black)
        DarkTextField(value = name, onValueChange = { name = it }, placeholder = "Agent name")

        OptionSection(
            label = "Select Mission",
            options = listOf(
                Option("OP: Hypertrophy", PrimaryGoal.HYPERTROPHY, "Build muscle with strength-focused volume."),
                Option("Strength", PrimaryGoal.STRENGTH, "Prioritize heavier progression and peak force."),
                Option("Endurance", PrimaryGoal.ENDURANCE, "Improve stamina and metabolic capacity."),
                Option("Fat Loss", PrimaryGoal.WEIGHT_LOSS, "Bias conditioning and sustainable output.")
            ),
            selected = primaryGoal,
            onSelect = { primaryGoal = it }
        )

        OptionSection(
            label = "Training Level",
            options = listOf(
                Option("Beginner", FitnessLevel.BEGINNER, "New or rebuilding consistency."),
                Option("Casual", FitnessLevel.INTERMEDIATE, "You know the rack and train steadily."),
                Option("Advanced", FitnessLevel.ADVANCED, "Higher precision, volume, and intensity.")
            ),
            selected = fitnessLevel,
            onSelect = { fitnessLevel = it }
        )

        ChipGroup(
            label = "Weekly Commitment",
            options = listOf(2, 3, 4, 5, 6),
            selected = trainingFrequency,
            title = { "${it}D" },
            onSelect = { trainingFrequency = it }
        )

        ChipGroup(
            label = "Session Duration",
            options = listOf(20, 45, 60, 90),
            selected = sessionDuration,
            title = { "${it}M" },
            onSelect = { sessionDuration = it }
        )

        ChipGroup(
            label = "Training Base",
            options = TrainingLocation.entries,
            selected = trainingLocation,
            title = { it.name.toDisplayLabel() },
            onSelect = { selectedLocation ->
                trainingLocation = selectedLocation
                availableEquipment = defaultEquipmentForLocation(selectedLocation)
            }
        )

        EquipmentToggleGroup(
            selectedEquipment = availableEquipment,
            onToggle = { equipment ->
                availableEquipment = if (equipment in availableEquipment) {
                    availableEquipment - equipment
                } else {
                    availableEquipment + equipment
                }
            }
        )

        OptionSection(
            label = "Focus Bias",
            options = listOf(
                Option("Balanced", TrainingFocus.BALANCED, "Whole body development."),
                Option("Upper", TrainingFocus.UPPER_BODY, "Chest, back, shoulders, arms."),
                Option("Legs", TrainingFocus.LEGS, "Lower-body priority."),
                Option("Arms", TrainingFocus.ARMS, "Arm-focused specialization.")
            ),
            selected = trainingFocus,
            onSelect = { trainingFocus = it }
        )

        errorText?.let {
            Text(text = it, color = Danger)
        }

        PrimaryButton(text = if (loading) "Generating..." else "Generate Plan", enabled = canGeneratePlan) {
            if (availableEquipment.isEmpty()) {
                errorText = "Select at least one equipment option."
            } else {
                scope.launch {
                    loading = true
                    errorText = null
                    try {
                        withContext(Dispatchers.IO) {
                            val user = services.onboardingService.createUserProfile(
                                displayName = name.ifBlank { "New Agent" },
                                age = 0,
                                heightCm = 0,
                                gender = Gender.OTHER
                            )
                            services.onboardingService.completeOnboarding(
                                userId = user.userId,
                                profileName = "Performance Profile",
                                primaryGoal = primaryGoal,
                                fitnessLevel = fitnessLevel,
                                trainingDays = defaultTrainingDays(trainingFrequency),
                                sessionDuration = sessionDuration,
                                trainingStyle = primaryGoal.toTrainingStyle(),
                                trainingLocation = trainingLocation,
                                trainingFocus = trainingFocus,
                                availableEquipment = availableEquipment.sortedBy { it.name }
                            )
                        }
                        onFinished()
                    } catch (error: Exception) {
                        errorText = error.message ?: "Onboarding failed."
                    } finally {
                        loading = false
                    }
                }
            }
        }
    }
}

private fun defaultEquipmentForLocation(location: TrainingLocation): Set<Equipment> =
    when (location) {
        TrainingLocation.HOME -> setOf(
            Equipment.BODYWEIGHT,
            Equipment.DUMBBELL,
            Equipment.BENCH,
            Equipment.PULLUP_BAR
        )
        TrainingLocation.OUTDOORS -> setOf(Equipment.BODYWEIGHT, Equipment.PULLUP_BAR)
        TrainingLocation.MIXED, TrainingLocation.ANY, TrainingLocation.GYM -> Equipment.entries.toSet()
    }

private fun defaultTrainingDays(frequency: Int): Set<DayOfWeek> =
    listOf(
        DayOfWeek.MONDAY,
        DayOfWeek.TUESDAY,
        DayOfWeek.WEDNESDAY,
        DayOfWeek.THURSDAY,
        DayOfWeek.FRIDAY,
        DayOfWeek.SATURDAY,
        DayOfWeek.SUNDAY
    ).take(frequency).toSet()

private fun PrimaryGoal.toTrainingStyle(): TrainingStyle = when (this) {
    PrimaryGoal.STRENGTH -> TrainingStyle.STRENGTH_POWER
    PrimaryGoal.ENDURANCE -> TrainingStyle.ATHLETIC_FUNCTIONAL
    PrimaryGoal.WEIGHT_LOSS, PrimaryGoal.HEALTH -> TrainingStyle.HIIT_INTENSITY
    PrimaryGoal.HYPERTROPHY -> TrainingStyle.HYPERTROPHY
}

private data class Option<T>(val label: String, val value: T, val description: String)

@Composable
private fun <T> OptionSection(
    label: String,
    options: List<Option<T>>,
    selected: T,
    onSelect: (T) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(label.uppercase(), color = Primary, fontWeight = FontWeight.Black)
        options.forEach { option ->
            val isSelected = option.value == selected
            TextButton(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (isSelected) PrimarySoft else Surface)
                    .border(BorderStroke(1.dp, if (isSelected) Primary else Border), RoundedCornerShape(2.dp))
                    .padding(4.dp),
                onClick = { onSelect(option.value) },
                colors = ButtonDefaults.textButtonColors(contentColor = TextPrimary)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(option.label.uppercase(), fontWeight = FontWeight.Black)
                    Text(option.description, color = TextMuted)
                }
            }
        }
    }
}

@Composable
@OptIn(ExperimentalLayoutApi::class)
private fun <T> ChipGroup(
    label: String,
    options: List<T>,
    selected: T,
    title: (T) -> String,
    onSelect: (T) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label.uppercase(), color = Primary, fontWeight = FontWeight.Black)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            options.forEach { option ->
                val active = option == selected
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(2.dp))
                        .background(if (active) PrimarySoft else Surface)
                        .border(BorderStroke(1.dp, if (active) Primary else Border), RoundedCornerShape(2.dp))
                        .clickable { onSelect(option) }
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title(option).uppercase(),
                        color = TextPrimary,
                        maxLines = 1,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black
                        )
                    )
                }
            }
        }
    }
}

@Composable
@OptIn(ExperimentalLayoutApi::class)
private fun EquipmentToggleGroup(
    selectedEquipment: Set<Equipment>,
    onToggle: (Equipment) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                modifier = Modifier.weight(1f),
                text = "AVAILABLE EQUIPMENT",
                color = Primary,
                fontWeight = FontWeight.Black
            )
            Badge(text = "${selectedEquipment.size}/${Equipment.entries.size}")
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Equipment.entries.forEach { equipment ->
                val active = equipment in selectedEquipment
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(2.dp))
                        .background(if (active) PrimarySoft else Surface)
                        .border(BorderStroke(1.dp, if (active) Primary else Border), RoundedCornerShape(2.dp))
                        .clickable { onToggle(equipment) }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = equipment.name.toDisplayLabel().uppercase(),
                        color = if (active) Accent else TextMuted,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black)
                    )
                }
            }
        }
        if (selectedEquipment.isEmpty()) {
            Text(
                text = "Select at least one option so the generated plan can match real exercises.",
                color = Danger,
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

@Composable
private fun DarkTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    minLines: Int = 1,
    enabled: Boolean = true
) {
    OutlinedTextField(
        modifier = modifier.fillMaxWidth(),
        value = value,
        onValueChange = onValueChange,
        enabled = enabled,
        minLines = minLines,
        placeholder = { Text(placeholder, color = TextMuted) },
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = TextPrimary),
        shape = RoundedCornerShape(2.dp)
    )
}

private data class ChatMessage(
    val id: UUID = UUID.randomUUID(),
    val role: String,
    val content: String
)

private data class ChatStateSnapshot(
    val sessions: List<AiChatSession>,
    val activeSession: AiChatSession,
    val messages: List<ChatMessage>
)

@Composable
private fun AiScreen(services: MogLogServices) {
    var input by remember { mutableStateOf("") }
    val messageListState = rememberLazyListState()
    var sessions by remember { mutableStateOf<List<AiChatSession>>(emptyList()) }
    var activeSession by remember { mutableStateOf<AiChatSession?>(null) }
    var messages by remember { mutableStateOf<List<ChatMessage>>(emptyList()) }
    var isWaiting by remember { mutableStateOf(false) }
    var isTyping by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val isBusy = isWaiting || isTyping

    fun greetingMessage(): ChatMessage {
        return ChatMessage(
            id = UUID.nameUUIDFromBytes("coach-greeting".toByteArray()),
            role = ROLE_ASSISTANT,
            content = "Neural coach online. Ask a fitness question or enter a training command."
        )
    }

    suspend fun loadChatState(sessionId: UUID? = null) {
        val snapshot = withContext(Dispatchers.IO) {
            val loadedSessions = services.aiChatRepository.listSessions()
            val session = sessionId?.let { id ->
                loadedSessions.firstOrNull { it.id == id }
            } ?: loadedSessions.firstOrNull() ?: services.aiChatRepository.createSession()

            val refreshedSessions = services.aiChatRepository.listSessions()
            val persistedMessages = services.aiChatRepository.listMessages(session.id)
                .map { message ->
                    ChatMessage(
                        id = message.id,
                        role = message.role,
                        content = message.content
                    )
                }

            ChatStateSnapshot(
                sessions = refreshedSessions,
                activeSession = session,
                messages = if (persistedMessages.isEmpty()) listOf(greetingMessage()) else persistedMessages
            )
        }

        sessions = snapshot.sessions
        activeSession = snapshot.activeSession
        messages = snapshot.messages
    }

    LaunchedEffect(Unit) {
        loadChatState()
    }

    LaunchedEffect(messages.size, messages.lastOrNull()?.content, isWaiting, isTyping) {
        delay(40)
        val visibleItemCount = messages.size +
            if (isWaiting) 1 else 0 +
                if (errorText != null) 1 else 0
        if (visibleItemCount > 0) {
            messageListState.animateScrollToItem(visibleItemCount - 1)
        }
    }

    fun animateAssistantResponse(answer: String) {
        scope.launch {
            isTyping = true
            val assistantMessageId = UUID.randomUUID()
            messages = messages + ChatMessage(
                id = assistantMessageId,
                role = ROLE_ASSISTANT,
                content = ""
            )
            val step = maxOf(1, ceil(answer.length / 90.0).toInt())
            var cursor = 0

            while (cursor < answer.length) {
                cursor = (cursor + step).coerceAtMost(answer.length)
                messages = messages.map { message ->
                    if (message.id == assistantMessageId) {
                        message.copy(content = answer.take(cursor))
                    } else {
                        message
                    }
                }
                delay(18)
            }

            activeSession?.let { session ->
                withContext(Dispatchers.IO) {
                    services.aiChatRepository.addMessage(session.id, ROLE_ASSISTANT, answer)
                }
                loadChatState(session.id)
            }
            isTyping = false
        }
    }

    fun createNewChat() {
        if (isBusy) return

        scope.launch {
            val session = withContext(Dispatchers.IO) {
                services.aiChatRepository.createSession()
            }
            loadChatState(session.id)
        }
    }

    fun openChat(session: AiChatSession) {
        if (isBusy || session.id == activeSession?.id) return

        scope.launch {
            loadChatState(session.id)
        }
    }

    fun deleteCurrentChat() {
        val session = activeSession ?: return
        if (isBusy) return

        scope.launch {
            withContext(Dispatchers.IO) {
                services.aiChatRepository.deleteSession(session.id)
            }
            loadChatState()
        }
    }

    fun submitMessage() {
        val message = input.trim()
        if (message.isBlank()) {
            errorText = "Bitte gib eine Nachricht ein."
            return
        }
        if (isBusy) return
        input = ""
        errorText = null
        val userMessage = ChatMessage(role = ROLE_USER, content = message)
        val visibleHistory = messages.filterNot { it.id == greetingMessage().id }
        val requestHistory = visibleHistory
            .plus(userMessage)
            .map { chatMessage ->
                AiChatTurn(
                    role = chatMessage.role,
                    content = chatMessage.content
                )
            }
        messages = visibleHistory + userMessage
        scope.launch {
            isWaiting = true
            try {
                val session = activeSession ?: withContext(Dispatchers.IO) {
                    services.aiChatRepository.createSession()
                }
                activeSession = session
                withContext(Dispatchers.IO) {
                    services.aiChatRepository.addMessage(session.id, ROLE_USER, message)
                }
                loadChatState(session.id)
                val answer = withContext(Dispatchers.IO) {
                    services.aiService.sendMessages(requestHistory)
                }
                animateAssistantResponse(answer)
            } catch (error: Exception) {
                val text = error.message ?: "Unbekannter Fehler"
                errorText = text
                messages = messages + ChatMessage(
                    role = ROLE_ASSISTANT,
                    content = "Fehler: $text"
                )
            } finally {
                isWaiting = false
            }
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(Background, Color(0xFF171111), Background)
                )
            )
            .imePadding(),
        containerColor = Color.Transparent,
        topBar = {
            CoachTopBar(
                sessions = sessions,
                activeSession = activeSession,
                onNewChat = ::createNewChat,
                onOpenChat = ::openChat,
                onDeleteActive = ::deleteCurrentChat
            )
        },
        bottomBar = {
            ChatComposer(
                input = input,
                isBusy = isBusy,
                onInputChange = { input = it },
                onSubmit = ::submitMessage
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
            state = messageListState,
            contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(
                count = messages.size,
                key = { index -> messages[index].id }
            ) { index ->
                val message = messages[index]
                MessageBubble(
                    message = message,
                    showCursor = isTyping && index == messages.lastIndex && message.role == ROLE_ASSISTANT
                )
            }
            if (isWaiting) {
                item(key = "waiting") {
                    WaitingBubble()
                }
            }
            errorText?.let {
                item(key = "error") {
                    Text(text = it, color = Danger)
                }
            }
        }
    }
}

@Composable
@OptIn(ExperimentalLayoutApi::class)
private fun CoachTopBar(
    sessions: List<AiChatSession>,
    activeSession: AiChatSession?,
    onNewChat: () -> Unit,
    onOpenChat: (AiChatSession) -> Unit,
    onDeleteActive: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.linearGradient(
                    listOf(Background, Color(0xFF171111))
                )
            )
            .border(BorderStroke(1.dp, Border))
            .padding(horizontal = 20.dp)
            .padding(top = 12.dp, bottom = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        AppHeader()
        AiTitlePanel()
        AiStatusBar()
        ChatSessionBar(
            sessions = sessions,
            activeSession = activeSession,
            onNewChat = onNewChat,
            onOpenChat = onOpenChat,
            onDeleteActive = onDeleteActive
        )
    }
}

@Composable
@OptIn(ExperimentalLayoutApi::class)
private fun ChatSessionBar(
    sessions: List<AiChatSession>,
    activeSession: AiChatSession?,
    onNewChat: () -> Unit,
    onOpenChat: (AiChatSession) -> Unit,
    onDeleteActive: () -> Unit
) {
    val sessionScrollState = rememberScrollState()

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                modifier = Modifier.weight(1f),
                text = activeSession?.title?.uppercase() ?: "CHAT MEMORY",
                color = Primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black)
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(2.dp))
                    .background(Primary)
                    .clickable(onClick = onNewChat)
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "NEW",
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black)
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(2.dp))
                    .border(BorderStroke(1.dp, Border), RoundedCornerShape(2.dp))
                    .clickable(onClick = onDeleteActive)
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "DEL",
                    color = TextMuted,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black)
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(sessionScrollState),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            sessions.forEach { session ->
                val active = session.id == activeSession?.id
                Box(
                    modifier = Modifier
                        .width(132.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(if (active) PrimarySoft else Surface)
                        .border(BorderStroke(1.dp, if (active) Primary else Border), RoundedCornerShape(2.dp))
                        .clickable { onOpenChat(session) }
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = session.title.uppercase(),
                        color = if (active) Accent else TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatComposer(
    input: String,
    isBusy: Boolean,
    onInputChange: (String) -> Unit,
    onSubmit: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xE0101010), Color(0xC2171111))
                )
            )
            .border(BorderStroke(1.dp, Border))
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            DarkTextField(
                modifier = Modifier.weight(1f),
                value = input,
                onValueChange = onInputChange,
                placeholder = if (isBusy) "Coach is processing..." else "Enter command or ask coach...",
                minLines = 1,
                enabled = !isBusy
            )
            TextButton(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Brush.linearGradient(listOf(Primary, PrimaryDark))),
                enabled = !isBusy,
                onClick = onSubmit,
                colors = ButtonDefaults.textButtonColors(contentColor = Color.White)
            ) {
                if (isBusy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(Icons.Filled.Send, contentDescription = "Send")
                }
            }
        }
    }
}

@Composable
private fun AiTitlePanel() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .fillMaxHeight()
                .background(Primary)
        )
        Row(
            modifier = Modifier
                .weight(1f)
                .padding(start = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "NEURAL COACH",
                    color = TextPrimary,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black)
                )
                Text(
                    text = "V2.04",
                    color = Accent,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black)
                )
            }
            LiveChip()
        }
    }
}

@Composable
private fun LiveChip() {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(2.dp))
            .border(BorderStroke(1.dp, Primary), RoundedCornerShape(2.dp))
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(Color(0xFF7BE28D))
        )
        Text(
            text = "LIVE",
            color = TextMuted,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black)
        )
    }
}

@Composable
private fun AiStatusBar() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0x6B2A2A2A))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.CenterEnd
    ) {
        Text(
            text = "CONNECTION_SECURE : ENCRYPTED",
            color = TextMuted,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold)
        )
    }
}

@Composable
private fun WaitingBubble() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .clip(RoundedCornerShape(2.dp))
                .background(Surface)
                .border(BorderStroke(1.dp, Border), RoundedCornerShape(2.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text("COACH", color = Primary, fontWeight = FontWeight.Black)
            WaitingDots()
        }
    }
}

@Composable
private fun WaitingDots() {
    Row(
        modifier = Modifier
            .height(22.dp)
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(3) { index ->
            val transition = rememberInfiniteTransition(label = "waiting-dot-$index")
            val alpha by transition.animateFloat(
                initialValue = 0.35f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 280, delayMillis = index * 150),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "waiting-dot-alpha-$index"
            )
            val scale by transition.animateFloat(
                initialValue = 0.8f,
                targetValue = 1.12f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 280, delayMillis = index * 150),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "waiting-dot-scale-$index"
            )

            Box(
                modifier = Modifier
                    .size(9.dp)
                    .graphicsLayer {
                        this.alpha = alpha
                        scaleX = scale
                        scaleY = scale
                    }
                    .clip(RoundedCornerShape(5.dp))
                    .background(Primary)
            )
        }
    }
}

@Composable
private fun MessageBubble(message: ChatMessage, showCursor: Boolean = false) {
    val isUser = message.role == "user"
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .clip(RoundedCornerShape(2.dp))
                .background(if (isUser) PrimarySoft else Surface)
                .border(BorderStroke(1.dp, if (isUser) Primary else Border), RoundedCornerShape(2.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(if (isUser) "USER" else "COACH", color = if (isUser) Accent else Primary, fontWeight = FontWeight.Black)
            Text(
                text = if (showCursor) "${message.content} |" else message.content,
                color = TextPrimary
            )
        }
    }
}
