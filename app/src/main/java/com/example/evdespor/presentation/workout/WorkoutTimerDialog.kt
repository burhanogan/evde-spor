package com.example.evdespor.presentation.workout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.evdespor.domain.model.Exercise
import com.example.evdespor.presentation.components.TagChip
import com.example.evdespor.presentation.theme.SuccessGreen
import com.example.evdespor.presentation.theme.WaterBlue
import com.example.evdespor.presentation.util.volumeLabel
import kotlinx.coroutines.delay

private enum class TimerMode(val label: String) {
    WORK("Hareket"),
    REST("Dinlenme")
}

private val DurationPresets = listOf(30, 45, 60)

/** Hareket / dinlenme için başlat-duraklat-sıfırla destekli geri sayım penceresi. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutTimerDialog(
    exercise: Exercise,
    isCompleted: Boolean,
    onMarkCompleted: () -> Unit,
    onDismiss: () -> Unit
) {
    val defaultWork = exercise.durationSec?.takeIf { it in DurationPresets } ?: 45
    var mode by rememberSaveable { mutableStateOf(TimerMode.WORK) }
    var totalSeconds by rememberSaveable { mutableIntStateOf(defaultWork) }
    var remaining by rememberSaveable { mutableIntStateOf(defaultWork) }
    var running by rememberSaveable { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current

    LaunchedEffect(running) {
        while (running && remaining > 0) {
            delay(1_000)
            remaining -= 1
        }
        if (running && remaining == 0) {
            running = false
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    fun setDuration(seconds: Int) {
        running = false
        totalSeconds = seconds
        remaining = seconds
    }

    val accent = if (mode == TimerMode.WORK) MaterialTheme.colorScheme.primary else WaterBlue

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(exercise.name, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
                Text(
                    exercise.volumeLabel(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(16.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TimerMode.entries.forEach { m ->
                        FilterChip(
                            selected = mode == m,
                            onClick = {
                                mode = m
                                setDuration(if (m == TimerMode.WORK) defaultWork else 30)
                            },
                            label = { Text(m.label) }
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DurationPresets.forEach { seconds ->
                        FilterChip(
                            selected = totalSeconds == seconds,
                            onClick = { setDuration(seconds) },
                            label = { Text("$seconds sn") }
                        )
                    }
                }
                Spacer(Modifier.height(20.dp))

                Box(contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        progress = { if (totalSeconds == 0) 0f else remaining / totalSeconds.toFloat() },
                        modifier = Modifier.size(200.dp),
                        color = accent,
                        strokeWidth = 14.dp,
                        trackColor = accent.copy(alpha = 0.15f),
                        strokeCap = StrokeCap.Round,
                        gapSize = 0.dp
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "%02d:%02d".format(remaining / 60, remaining % 60),
                            style = MaterialTheme.typography.displaySmall,
                            color = accent
                        )
                        Text(
                            text = when {
                                remaining == 0 -> if (mode == TimerMode.WORK) "Süre doldu! 💪" else "Hazırsın! 🚀"
                                running -> if (mode == TimerMode.WORK) "Devam et!" else "Nefeslen..."
                                else -> mode.label
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(20.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedIconButton(onClick = { setDuration(totalSeconds) }, modifier = Modifier.size(52.dp)) {
                        Icon(Icons.Filled.RestartAlt, contentDescription = "Sıfırla")
                    }
                    Spacer(Modifier.width(20.dp))
                    FilledIconButton(
                        onClick = {
                            if (remaining == 0) remaining = totalSeconds
                            running = !running
                        },
                        modifier = Modifier.size(76.dp),
                        colors = IconButtonDefaults.filledIconButtonColors(containerColor = accent)
                    ) {
                        Icon(
                            imageVector = if (running) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (running) "Duraklat" else "Başlat",
                            modifier = Modifier.size(40.dp)
                        )
                    }
                    Spacer(Modifier.width(72.dp))
                }
                Spacer(Modifier.height(20.dp))

                if (isCompleted) {
                    TagChip(text = "Bu hareket bugün tamamlandı", color = SuccessGreen, icon = Icons.Filled.CheckCircle)
                } else {
                    Button(
                        onClick = {
                            onMarkCompleted()
                            onDismiss()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Hareketi Tamamladım")
                    }
                }
                TextButton(onClick = onDismiss) { Text("Kapat") }
            }
        }
    }
}
