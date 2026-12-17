package com.example.evdespor.presentation.stats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.evdespor.domain.model.Achievement
import com.example.evdespor.domain.model.AchievementType
import com.example.evdespor.domain.model.WeeklyStats
import com.example.evdespor.presentation.components.AppCard
import com.example.evdespor.presentation.components.IconBadge
import com.example.evdespor.presentation.components.LoadingBox
import com.example.evdespor.presentation.components.ScreenHeader
import com.example.evdespor.presentation.components.SectionTitle
import com.example.evdespor.presentation.components.TagChip
import com.example.evdespor.presentation.theme.CarbsColor
import com.example.evdespor.presentation.theme.SuccessGreen
import com.example.evdespor.presentation.theme.WaterBlue
import com.example.evdespor.presentation.util.dayShortLabel

@Composable
fun StatsScreen(viewModel: StatsViewModel = viewModel(factory = StatsViewModel.Factory)) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    if (state.isLoading) {
        LoadingBox()
        return
    }
    val weekly = state.weekly
    val labels = weekly.days.mapIndexed { index, day ->
        if (index == weekly.days.lastIndex) "Bugün" else day.date.dayShortLabel()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { ScreenHeader(title = "İstatistik", subtitle = "Son 7 gün ve kazandığın rozetler 🏅") }
        item { WeeklySummaryRow(weekly) }
        item {
            ChartCard(
                title = "Alınan Kalori",
                subtitle = "Ortalama ${weekly.averageCalories} kcal · Hedef ${weekly.calorieTarget} kcal",
                icon = Icons.Filled.Restaurant,
                color = MaterialTheme.colorScheme.primary
            ) {
                WeeklyBarChart(
                    values = weekly.days.map { it.caloriesConsumed },
                    labels = labels,
                    color = MaterialTheme.colorScheme.primary,
                    target = weekly.calorieTarget
                )
            }
        }
        item {
            ChartCard(
                title = "Su (bardak)",
                subtitle = "${weekly.waterGoalDays}/7 gün hedef tamamlandı · Hedef ${weekly.waterTarget} bardak",
                icon = Icons.Filled.WaterDrop,
                color = WaterBlue
            ) {
                WeeklyBarChart(
                    values = weekly.days.map { it.waterGlasses },
                    labels = labels,
                    color = WaterBlue,
                    target = weekly.waterTarget
                )
            }
        }
        item {
            ChartCard(
                title = "Yakılan Kalori",
                subtitle = "Bu hafta ${weekly.totalExercises} hareket · ${weekly.totalBurned} kcal",
                icon = Icons.Filled.LocalFireDepartment,
                color = CarbsColor
            ) {
                WeeklyBarChart(
                    values = weekly.days.map { it.caloriesBurned },
                    labels = labels,
                    color = CarbsColor
                )
            }
        }
        item {
            SectionTitle("Rozetler") {
                TagChip(
                    text = "${state.unlockedCount}/${state.achievements.size}",
                    color = MaterialTheme.colorScheme.tertiary,
                    icon = Icons.Filled.EmojiEvents
                )
            }
        }
        items(state.achievements.chunked(3)) { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { achievement ->
                    AchievementTile(achievement, Modifier.weight(1f))
                }
                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun WeeklySummaryRow(weekly: WeeklyStats) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        SummaryTile(Icons.Filled.CalendarMonth, "${weekly.activeDays}/7", "Aktif gün", MaterialTheme.colorScheme.tertiary, Modifier.weight(1f))
        SummaryTile(Icons.Filled.FitnessCenter, "${weekly.totalExercises}", "Hareket", SuccessGreen, Modifier.weight(1f))
        SummaryTile(Icons.Filled.LocalFireDepartment, "${weekly.totalBurned}", "kcal yakıldı", CarbsColor, Modifier.weight(1f))
    }
}

@Composable
private fun SummaryTile(icon: ImageVector, value: String, label: String, color: Color, modifier: Modifier) {
    AppCard(modifier = modifier) {
        IconBadge(icon = icon, tint = color, size = 36.dp)
        Spacer(Modifier.height(8.dp))
        Text(value, style = MaterialTheme.typography.titleLarge, color = color)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ChartCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    color: Color,
    chart: @Composable () -> Unit
) {
    AppCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(icon = icon, tint = color, size = 36.dp)
            Spacer(Modifier.size(10.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.height(12.dp))
        chart()
    }
}

private fun AchievementType.icon(): ImageVector = when (this) {
    AchievementType.FIRST_WORKOUT -> Icons.AutoMirrored.Filled.DirectionsRun
    AchievementType.WORKOUT_50 -> Icons.Filled.FitnessCenter
    AchievementType.STREAK_3 -> Icons.Filled.LocalFireDepartment
    AchievementType.STREAK_7 -> Icons.Filled.Whatshot
    AchievementType.WATER_3 -> Icons.Filled.WaterDrop
    AchievementType.MEALS_20 -> Icons.Filled.Restaurant
    AchievementType.PERFECT_DAY -> Icons.Filled.Star
    AchievementType.WEIGHT_2 -> Icons.AutoMirrored.Filled.TrendingDown
    AchievementType.GOAL_REACHED -> Icons.Filled.EmojiEvents
}

@Composable
private fun AchievementType.color(): Color = when (this) {
    AchievementType.FIRST_WORKOUT, AchievementType.WORKOUT_50 -> SuccessGreen
    AchievementType.STREAK_3, AchievementType.STREAK_7 -> MaterialTheme.colorScheme.primary
    AchievementType.WATER_3 -> WaterBlue
    AchievementType.MEALS_20, AchievementType.PERFECT_DAY -> CarbsColor
    AchievementType.WEIGHT_2, AchievementType.GOAL_REACHED -> MaterialTheme.colorScheme.tertiary
}

@Composable
private fun AchievementTile(achievement: Achievement, modifier: Modifier = Modifier) {
    val type = achievement.type
    val accent = if (achievement.unlocked) type.color() else MaterialTheme.colorScheme.outline
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = if (achievement.unlocked) accent.copy(alpha = 0.12f)
            else MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box {
                IconBadge(icon = type.icon(), tint = accent, size = 48.dp)
                if (!achievement.unlocked) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHighest,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .offset(x = 4.dp, y = 4.dp)
                    ) {
                        Icon(
                            Icons.Filled.Lock,
                            contentDescription = "Kilitli",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .padding(3.dp)
                                .size(12.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                type.title,
                style = MaterialTheme.typography.labelLarge,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                type.description,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(8.dp))
            if (achievement.unlocked) {
                Text("Kazanıldı ✓", style = MaterialTheme.typography.labelMedium, color = accent)
            } else {
                LinearProgressIndicator(
                    progress = { achievement.progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp),
                    color = type.color(),
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    strokeCap = StrokeCap.Round,
                    gapSize = 0.dp,
                    drawStopIndicator = {}
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    achievement.progressLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
