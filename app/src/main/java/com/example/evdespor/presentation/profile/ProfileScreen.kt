package com.example.evdespor.presentation.profile

import androidx.compose.foundation.background
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import com.example.evdespor.domain.model.ThemeMode
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingFlat
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Height
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.evdespor.domain.model.UserProfile
import com.example.evdespor.domain.model.WeightEntry
import com.example.evdespor.presentation.components.AppCard
import com.example.evdespor.presentation.components.GradientCard
import com.example.evdespor.presentation.components.IconBadge
import com.example.evdespor.presentation.components.LoadingBox
import com.example.evdespor.presentation.components.ScreenHeader
import com.example.evdespor.presentation.components.SectionTitle
import com.example.evdespor.presentation.theme.DangerRed
import com.example.evdespor.presentation.theme.SuccessGreen
import com.example.evdespor.presentation.theme.WaterBlue
import com.example.evdespor.presentation.util.color
import com.example.evdespor.presentation.util.compact
import com.example.evdespor.presentation.util.oneDecimal
import com.example.evdespor.presentation.util.shortLabel
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun ProfileScreen(
    onEditProfile: () -> Unit,
    onProfileReset: () -> Unit,
    viewModel: ProfileViewModel = viewModel(factory = ProfileViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    var showResetDialog by rememberSaveable { mutableStateOf(false) }

    val profile = state.profile
    if (state.isLoading || profile == null) {
        LoadingBox()
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { ScreenHeader(title = "Profil & İlerleme", subtitle = "Gelişimini takip et 📈") }
        item { ProfileHeaderCard(profile) }
        item { BodyStatsCard(profile) }
        item { GoalProgressCard(profile, startWeight = state.startWeight ?: profile.weightKg, progress = state.goalProgress) }
        item {
            WeightUpdateCard(
                form = state.form,
                onInputChange = viewModel::onWeightInputChange,
                onSave = viewModel::saveWeight
            )
        }
        item {
            AppCard {
                SectionTitle("Kilo Geçmişi") {
                    Icon(Icons.Filled.Insights, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
                Spacer(Modifier.height(12.dp))
                if (state.history.isEmpty()) {
                    Text("Henüz kilo kaydı yok.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    WeightLineChart(entries = state.history, targetWeight = profile.targetWeightKg)
                    Spacer(Modifier.height(12.dp))
                    WeightHistoryList(state.history)
                }
            }
        }
        item { ThemeCard(selected = themeMode, onSelect = viewModel::setThemeMode) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = onEditProfile, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Profili Düzenle")
                }
                OutlinedButton(
                    onClick = { showResetDialog = true },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerRed)
                ) {
                    Icon(Icons.Filled.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Sıfırla")
                }
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            icon = { Icon(Icons.Filled.Warning, contentDescription = null, tint = DangerRed) },
            title = { Text("Tüm veriler silinsin mi?") },
            text = {
                Text("Profilin, kilo geçmişin, su, antrenman ve öğün kayıtların kalıcı olarak silinecek. Bu işlem geri alınamaz.")
            },
            confirmButton = {
                TextButton(onClick = {
                    showResetDialog = false
                    viewModel.resetAll(onDone = onProfileReset)
                }) { Text("Evet, sıfırla", color = DangerRed) }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("Vazgeç") }
            }
        )
    }
}

@Composable
private fun ProfileHeaderCard(profile: UserProfile) {
    GradientCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = profile.name.split(" ").filter { it.isNotBlank() }.take(2)
                        .joinToString("") { it.first().uppercase() },
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White
                )
            }
            Spacer(Modifier.width(16.dp))
            Column {
                Text(profile.name, style = MaterialTheme.typography.titleLarge, color = Color.White)
                Text(
                    "${profile.age} yaş · ${profile.gender.label}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.9f)
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "🎯 ${profile.goal.label} · ${profile.level.label} seviye",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun BodyStatsCard(profile: UserProfile) {
    AppCard {
        SectionTitle("Vücut Bilgileri")
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth()) {
            StatTile(Icons.Filled.Height, "Boy", "${profile.heightCm.compact()} cm", MaterialTheme.colorScheme.tertiary, Modifier.weight(1f))
            StatTile(Icons.Filled.MonitorWeight, "Kilo", "${profile.weightKg.compact()} kg", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
            StatTile(Icons.Filled.Flag, "Hedef", "${profile.targetWeightKg.compact()} kg", MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth()) {
            StatTile(
                Icons.Filled.Insights, "VKİ · ${profile.bmiCategory.label}", profile.bmi.oneDecimal(),
                profile.bmiCategory.color(), Modifier.weight(1f)
            )
            StatTile(
                Icons.Filled.LocalFireDepartment, "Günlük Kalori", "${profile.dailyCalorieTarget}",
                MaterialTheme.colorScheme.primary, Modifier.weight(1f)
            )
            StatTile(
                Icons.Filled.WaterDrop, "Su Hedefi", "${profile.waterTargetGlasses} bardak",
                WaterBlue, Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun StatTile(icon: ImageVector, label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        IconBadge(icon = icon, tint = color, size = 40.dp)
        Spacer(Modifier.height(6.dp))
        Text(value, style = MaterialTheme.typography.titleMedium, color = color)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun GoalProgressCard(profile: UserProfile, startWeight: Float, progress: Float) {
    AppCard {
        SectionTitle("Hedef İlerlemesi")
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            LabeledValue("Başlangıç", "${startWeight.compact()} kg")
            LabeledValue("Şu an", "${profile.weightKg.compact()} kg", MaterialTheme.colorScheme.primary)
            LabeledValue("Hedef", "${profile.targetWeightKg.compact()} kg", MaterialTheme.colorScheme.secondary)
        }
        Spacer(Modifier.height(10.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp),
            color = SuccessGreen,
            trackColor = SuccessGreen.copy(alpha = 0.18f),
            strokeCap = StrokeCap.Round,
            gapSize = 0.dp,
            drawStopIndicator = {}
        )
        Spacer(Modifier.height(6.dp))
        val remaining = abs(profile.weightKg - profile.targetWeightKg)
        Text(
            text = if (remaining < 0.1f) "Tebrikler, hedefine ulaştın! 🏆"
            else "Yolun %${(progress * 100).roundToInt()}'i tamam · ${remaining.oneDecimal()} kg kaldı",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun LabeledValue(label: String, value: String, color: Color = MaterialTheme.colorScheme.onSurface) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleMedium, color = color)
    }
}

@Composable
private fun WeightUpdateCard(
    form: WeightFormState,
    onInputChange: (String) -> Unit,
    onSave: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    AppCard {
        SectionTitle("Kilo Güncelle")
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = form.input,
                onValueChange = onInputChange,
                label = { Text("Yeni kilon") },
                suffix = { Text("kg") },
                leadingIcon = { Icon(Icons.Filled.MonitorWeight, contentDescription = null) },
                isError = form.error != null,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = {
                    focusManager.clearFocus()
                    onSave()
                }),
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(10.dp))
            Button(
                onClick = {
                    focusManager.clearFocus()
                    onSave()
                },
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp)
            ) {
                Icon(Icons.Filled.Save, contentDescription = "Kaydet")
            }
        }
        val message = form.error ?: form.savedMessage
        if (message != null) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = if (form.error != null) MaterialTheme.colorScheme.error else SuccessGreen
            )
        }
    }
}

@Composable
private fun WeightHistoryList(history: List<WeightEntry>) {
    val recent = history.withIndex().toList().takeLast(6).reversed()
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        recent.forEach { (index, entry) ->
            val previous = history.getOrNull(index - 1)
            val diff = previous?.let { entry.weightKg - it.weightKg }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    entry.date.shortLabel(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                Text("${entry.weightKg.oneDecimal()} kg", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.width(12.dp))
                DiffBadge(diff)
            }
        }
    }
}

@Composable
private fun DiffBadge(diff: Float?) {
    val (icon, color, text) = when {
        diff == null -> Triple(Icons.AutoMirrored.Filled.TrendingFlat, MaterialTheme.colorScheme.outline, "ilk")
        diff < -0.05f -> Triple(Icons.AutoMirrored.Filled.TrendingDown, SuccessGreen, diff.oneDecimal())
        diff > 0.05f -> Triple(Icons.AutoMirrored.Filled.TrendingUp, DangerRed, "+${diff.oneDecimal()}")
        else -> Triple(Icons.AutoMirrored.Filled.TrendingFlat, MaterialTheme.colorScheme.outline, "0")
    }
    Row(
        modifier = Modifier.width(72.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.End
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Text(text, style = MaterialTheme.typography.labelMedium, color = color)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ThemeCard(selected: ThemeMode, onSelect: (ThemeMode) -> Unit) {
    AppCard {
        SectionTitle("Görünüm")
        Text(
            "Uygulamanın temasını seç",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ThemeMode.entries.forEach { mode ->
                val icon = when (mode) {
                    ThemeMode.SYSTEM -> Icons.Filled.BrightnessAuto
                    ThemeMode.LIGHT -> Icons.Filled.LightMode
                    ThemeMode.DARK -> Icons.Filled.DarkMode
                }
                FilterChip(
                    selected = selected == mode,
                    onClick = { onSelect(mode) },
                    label = { Text(mode.label, maxLines = 1) },
                    leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.weight(1f),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
        }
    }
}
