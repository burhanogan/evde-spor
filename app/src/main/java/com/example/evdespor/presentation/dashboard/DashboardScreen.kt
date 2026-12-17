package com.example.evdespor.presentation.dashboard

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.IconButton
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.outlined.LocalDrink
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.evdespor.presentation.components.AppCard
import com.example.evdespor.presentation.components.GradientCard
import com.example.evdespor.presentation.components.IconBadge
import com.example.evdespor.presentation.components.LoadingBox
import com.example.evdespor.presentation.components.SectionTitle
import com.example.evdespor.presentation.components.StatItem
import com.example.evdespor.presentation.navigation.Routes
import com.example.evdespor.presentation.theme.WaterBlue
import com.example.evdespor.presentation.util.color
import com.example.evdespor.presentation.util.longLabel
import com.example.evdespor.presentation.util.oneDecimal
import java.time.LocalDate
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun DashboardScreen(
    onNavigate: (String) -> Unit,
    viewModel: DashboardViewModel = viewModel(factory = DashboardViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val quote by viewModel.quote.collectAsStateWithLifecycle()
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    if (state.isLoading) {
        LoadingBox()
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            GreetingHeader(
                firstName = state.profile?.firstName.orEmpty(),
                streak = state.streak,
                isDark = isDark,
                onToggleTheme = { viewModel.toggleTheme(isDark) }
            )
        }
        item { MotivationCard(quote = quote, onNext = viewModel::nextQuote) }
        item { DailySummaryCard(state) }
        item {
            WaterCard(
                glasses = state.waterGlasses,
                target = state.waterTarget,
                onAdd = viewModel::addWater,
                onRemove = viewModel::removeWater
            )
        }
        item { SectionTitle("Bugünün Planı") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                QuickAccessCard(
                    title = "Günün Antrenmanı",
                    value = "%${(state.workout.completionRatio * 100).roundToInt()}",
                    subtitle = "${state.workout.completedCount}/${state.workout.totalCount} hareket",
                    progress = state.workout.completionRatio,
                    icon = Icons.Filled.FitnessCenter,
                    accent = MaterialTheme.colorScheme.tertiary,
                    onClick = { onNavigate(Routes.WORKOUT) },
                    modifier = Modifier.weight(1f)
                )
                QuickAccessCard(
                    title = "Günün Diyeti",
                    value = "${state.meals.eatenCount}/${state.meals.meals.size}",
                    subtitle = "öğün tamamlandı",
                    progress = if (state.meals.meals.isEmpty()) 0f
                    else state.meals.eatenCount.toFloat() / state.meals.meals.size,
                    icon = Icons.Filled.Restaurant,
                    accent = MaterialTheme.colorScheme.secondary,
                    onClick = { onNavigate(Routes.DIET) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
        state.profile?.let { profile ->
            item {
                val diff = profile.weightKg - profile.targetWeightKg
                AppCard(onClick = { onNavigate(Routes.PROFILE) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBadge(Icons.Filled.Flag, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Hedef Kilo: ${profile.targetWeightKg.oneDecimal()} kg", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = if (abs(diff) < 0.1f) "Hedefine ulaştın! 🎉"
                                else "Hedefe ${abs(diff).oneDecimal()} kg kaldı · Şu an ${profile.weightKg.oneDecimal()} kg",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                    }
                }
            }
        }
    }
}

@Composable
private fun GreetingHeader(firstName: String, streak: Int, isDark: Boolean, onToggleTheme: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(
                text = LocalDate.now().longLabel(),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(text = "Merhaba, $firstName 👋", style = MaterialTheme.typography.headlineMedium)
            Text(
                text = "Bugün harika bir gün olacak!",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        FilledTonalIconButton(onClick = onToggleTheme) {
            Icon(
                imageVector = if (isDark) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                contentDescription = if (isDark) "Aydınlık temaya geç" else "Karanlık temaya geç"
            )
        }
        Spacer(Modifier.width(8.dp))
        StreakBadge(streak)
    }
}

@Composable
private fun MotivationCard(quote: String, onNext: () -> Unit) {
    AppCard(containerColor = MaterialTheme.colorScheme.tertiaryContainer) {
        Row(verticalAlignment = Alignment.Top) {
            Icon(
                Icons.Filled.FormatQuote,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.size(32.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "Günün Motivasyonu",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.tertiary
                )
                Spacer(Modifier.height(4.dp))
                AnimatedContent(
                    targetState = quote,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "quote"
                ) { text ->
                    Text(
                        text = text,
                        style = MaterialTheme.typography.bodyLarge,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }
            IconButton(onClick = onNext) {
                Icon(
                    Icons.Filled.Autorenew,
                    contentDescription = "Başka bir söz göster",
                    tint = MaterialTheme.colorScheme.tertiary
                )
            }
        }
    }
}

@Composable
private fun StreakBadge(streak: Int) {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("🔥 $streak", style = MaterialTheme.typography.titleLarge)
            Text("Günlük Seri", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun DailySummaryCard(state: DashboardUiState) {
    GradientCard {
        Text("Günlük Özet", style = MaterialTheme.typography.titleMedium, color = Color.White.copy(alpha = 0.9f))
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = "${state.consumedCalories}",
                style = MaterialTheme.typography.displaySmall,
                color = Color.White
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = "/ ${state.calorieTarget} kcal",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White.copy(alpha = 0.85f),
                modifier = Modifier.padding(bottom = 6.dp)
            )
        }
        Spacer(Modifier.height(10.dp))
        LinearProgressIndicator(
            progress = { state.calorieProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp),
            color = Color.White,
            trackColor = Color.White.copy(alpha = 0.25f),
            strokeCap = StrokeCap.Round,
            gapSize = 0.dp,
            drawStopIndicator = {}
        )
        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            StatItem(
                icon = Icons.Filled.LocalFireDepartment,
                value = "${state.workout.burnedCalories} kcal",
                label = "Yakılan",
                contentColor = Color.White,
                modifier = Modifier.weight(1f)
            )
            StatItem(
                icon = Icons.Filled.EmojiEvents,
                value = "${state.remainingCalories} kcal",
                label = "Kalan",
                contentColor = Color.White,
                modifier = Modifier.weight(1f)
            )
            val profile = state.profile
            StatItem(
                icon = Icons.Filled.MonitorWeight,
                value = profile?.bmi?.oneDecimal() ?: "-",
                label = "VKİ · ${profile?.bmiCategory?.label ?: "-"}",
                contentColor = Color.White,
                modifier = Modifier.weight(1f)
            )
        }
        state.profile?.let { profile ->
            Spacer(Modifier.height(12.dp))
            Surface(shape = RoundedCornerShape(50), color = Color.White.copy(alpha = 0.95f)) {
                Text(
                    text = "VKİ durumun: ${profile.bmiCategory.label}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = profile.bmiCategory.color(),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun WaterCard(glasses: Int, target: Int, onAdd: () -> Unit, onRemove: () -> Unit) {
    AppCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(icon = Icons.Filled.WaterDrop, tint = WaterBlue)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Su Takibi", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "${liters(glasses)} L / ${liters(target)} L hedef",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            FilledTonalIconButton(onClick = onRemove, enabled = glasses > 0) {
                Icon(Icons.Filled.Remove, contentDescription = "Bir bardak azalt")
            }
            Text(
                text = "$glasses",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
            FilledIconButton(
                onClick = onAdd,
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = WaterBlue, contentColor = Color.White)
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Bir bardak ekle")
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            repeat(target) { index ->
                Icon(
                    imageVector = if (index < glasses) Icons.Filled.LocalDrink else Icons.Outlined.LocalDrink,
                    contentDescription = null,
                    tint = if (index < glasses) WaterBlue else MaterialTheme.colorScheme.outlineVariant,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = when {
                glasses >= target -> "Harika! Günlük su hedefini tamamladın 💧"
                else -> "Hedefe ${target - glasses} bardak kaldı (1 bardak = 250 ml)"
            },
            style = MaterialTheme.typography.bodySmall,
            color = if (glasses >= target) WaterBlue else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun liters(glasses: Int): String = (glasses * 0.25f).let {
    if (it % 1f == 0f) it.toInt().toString() else it.toString().replace('.', ',')
}

@Composable
private fun QuickAccessCard(
    title: String,
    value: String,
    subtitle: String,
    progress: Float,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    AppCard(modifier = modifier, onClick = onClick) {
        IconBadge(icon = icon, tint = accent)
        Spacer(Modifier.height(10.dp))
        Text(title, style = MaterialTheme.typography.titleSmall)
        Text(value, style = MaterialTheme.typography.headlineSmall, color = accent)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp),
            color = accent,
            trackColor = accent.copy(alpha = 0.2f),
            strokeCap = StrokeCap.Round,
            gapSize = 0.dp,
            drawStopIndicator = {}
        )
    }
}
