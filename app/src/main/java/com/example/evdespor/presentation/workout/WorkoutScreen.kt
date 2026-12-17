package com.example.evdespor.presentation.workout

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.evdespor.domain.model.BodyRegion
import com.example.evdespor.domain.model.WorkoutItem
import com.example.evdespor.presentation.components.GradientCard
import com.example.evdespor.presentation.components.IconBadge
import com.example.evdespor.presentation.components.LoadingBox
import com.example.evdespor.presentation.components.ScreenHeader
import com.example.evdespor.presentation.components.StatItem
import com.example.evdespor.presentation.components.TagChip
import com.example.evdespor.presentation.theme.SuccessGreen
import com.example.evdespor.presentation.util.icon
import com.example.evdespor.presentation.util.volumeLabel
import kotlin.math.roundToInt

@Composable
fun WorkoutScreen(viewModel: WorkoutViewModel = viewModel(factory = WorkoutViewModel.Factory)) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var timerExerciseId by rememberSaveable { mutableStateOf<String?>(null) }

    if (state.isLoading) {
        LoadingBox()
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ScreenHeader(title = "Evde Antrenman", subtitle = "Ekipmansız, her yerde yapılabilir 🏠")
        }
        item { ProgressCard(state) }
        item {
            RegionFilterRow(selected = state.selectedRegion, onSelect = viewModel::selectRegion)
        }
        items(state.visibleItems, key = { it.exercise.id }) { item ->
            ExerciseCard(
                item = item,
                onCheckedChange = { checked -> viewModel.setCompleted(item.exercise.id, checked) },
                onStartTimer = { timerExerciseId = item.exercise.id }
            )
        }
    }

    val timerItem = state.progress.items.firstOrNull { it.exercise.id == timerExerciseId }
    if (timerItem != null) {
        WorkoutTimerDialog(
            exercise = timerItem.exercise,
            isCompleted = timerItem.completed,
            onMarkCompleted = { viewModel.setCompleted(timerItem.exercise.id, true) },
            onDismiss = { timerExerciseId = null }
        )
    }
}

@Composable
private fun ProgressCard(state: WorkoutUiState) {
    val progress = state.progress
    GradientCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Günlük Tamamlanma", style = MaterialTheme.typography.titleMedium, color = Color.White)
                Text(
                    "%${(progress.completionRatio * 100).roundToInt()}",
                    style = MaterialTheme.typography.displaySmall,
                    color = Color.White
                )
            }
            StatItem(
                icon = Icons.Filled.CheckCircle,
                value = "${progress.completedCount}/${progress.totalCount}",
                label = "Hareket",
                contentColor = Color.White
            )
            Spacer(Modifier.width(16.dp))
            StatItem(
                icon = Icons.Filled.LocalFireDepartment,
                value = "${progress.burnedCalories}",
                label = "kcal yakıldı",
                contentColor = Color.White
            )
        }
        Spacer(Modifier.height(12.dp))
        LinearProgressIndicator(
            progress = { progress.completionRatio },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp),
            color = Color.White,
            trackColor = Color.White.copy(alpha = 0.25f),
            strokeCap = StrokeCap.Round,
            gapSize = 0.dp,
            drawStopIndicator = {}
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RegionFilterRow(selected: BodyRegion?, onSelect: (BodyRegion?) -> Unit) {
    val options: List<Pair<BodyRegion?, String>> =
        listOf<Pair<BodyRegion?, String>>(null to "Tümü") + BodyRegion.entries.map { it to it.label }
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(options, key = { it.second }) { (region, label) ->
            FilterChip(
                selected = selected == region,
                onClick = { onSelect(region) },
                label = { Text(label) },
                leadingIcon = region?.let { r ->
                    { Icon(r.icon(), contentDescription = null, modifier = Modifier.size(18.dp)) }
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                    selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    }
}

@Composable
private fun ExerciseCard(
    item: WorkoutItem,
    onCheckedChange: (Boolean) -> Unit,
    onStartTimer: () -> Unit
) {
    val exercise = item.exercise
    var expanded by rememberSaveable(exercise.id) { mutableStateOf(false) }
    val containerColor by animateColorAsState(
        targetValue = if (item.completed) SuccessGreen.copy(alpha = 0.12f)
        else MaterialTheme.colorScheme.surfaceContainerLow,
        label = "exerciseCardColor"
    )

    Card(
        onClick = { expanded = !expanded },
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBadge(
                    icon = exercise.region.icon(),
                    tint = if (item.completed) SuccessGreen else MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = exercise.name,
                        style = MaterialTheme.typography.titleMedium,
                        textDecoration = if (item.completed) TextDecoration.LineThrough else null
                    )
                    Text(
                        text = "${exercise.region.label} • ${exercise.volumeLabel()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Checkbox(
                    checked = item.completed,
                    onCheckedChange = onCheckedChange,
                    colors = CheckboxDefaults.colors(checkedColor = SuccessGreen)
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = exercise.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = if (expanded) Int.MAX_VALUE else 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                TagChip(
                    text = "~${exercise.calories} kcal",
                    color = MaterialTheme.colorScheme.primary,
                    icon = Icons.Filled.LocalFireDepartment
                )
                Spacer(Modifier.weight(1f))
                FilledTonalButton(onClick = onStartTimer) {
                    Icon(Icons.Filled.Timer, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Başlat / Dinlen")
                }
            }
        }
    }
}
