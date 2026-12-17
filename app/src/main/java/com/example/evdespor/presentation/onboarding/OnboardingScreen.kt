package com.example.evdespor.presentation.onboarding

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Height
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.evdespor.domain.model.FitnessGoal
import com.example.evdespor.domain.model.FitnessLevel
import com.example.evdespor.domain.model.Gender
import com.example.evdespor.presentation.components.AppCard
import com.example.evdespor.presentation.components.GradientCard
import com.example.evdespor.presentation.components.IconBadge
import com.example.evdespor.presentation.util.color
import com.example.evdespor.presentation.util.oneDecimal

@Composable
fun OnboardingScreen(
    isEditMode: Boolean,
    onCompleted: () -> Unit,
    viewModel: OnboardingViewModel = viewModel(
        key = "onboarding_$isEditMode",
        factory = OnboardingViewModel.factory(isEditMode)
    )
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.completed) {
        if (state.completed) onCompleted()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        WelcomeHeader(isEditMode)

        FormSection(title = "Kişisel Bilgiler", icon = Icons.Filled.Person) {
            OutlinedTextField(
                value = state.name,
                onValueChange = viewModel::onNameChange,
                label = { Text("Ad Soyad") },
                leadingIcon = { Icon(Icons.Filled.Badge, contentDescription = null) },
                isError = FormField.NAME in state.errors,
                supportingText = state.errors[FormField.NAME]?.let { { Text(it) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
                OutlinedTextField(
                    value = state.age,
                    onValueChange = viewModel::onAgeChange,
                    label = { Text("Yaş") },
                    isError = FormField.AGE in state.errors,
                    supportingText = state.errors[FormField.AGE]?.let { { Text(it) } },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                    modifier = Modifier.width(110.dp)
                )
                Column(Modifier.weight(1f)) {
                    Text(
                        "Cinsiyet",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Gender.entries.forEach { gender ->
                            SelectChip(
                                text = gender.label,
                                selected = state.gender == gender,
                                onClick = { viewModel.onGenderSelected(gender) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        FormSection(title = "Vücut Ölçüleri", icon = Icons.Filled.MonitorWeight) {
            NumberField(
                value = state.height,
                onValueChange = viewModel::onHeightChange,
                label = "Boy",
                suffix = "cm",
                icon = Icons.Filled.Height,
                error = state.errors[FormField.HEIGHT]
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                NumberField(
                    value = state.weight,
                    onValueChange = viewModel::onWeightChange,
                    label = "Kilo",
                    suffix = "kg",
                    icon = Icons.Filled.MonitorWeight,
                    error = state.errors[FormField.WEIGHT],
                    modifier = Modifier.weight(1f)
                )
                NumberField(
                    value = state.targetWeight,
                    onValueChange = viewModel::onTargetWeightChange,
                    label = "Hedef",
                    suffix = "kg",
                    icon = Icons.Filled.Flag,
                    error = state.errors[FormField.TARGET_WEIGHT],
                    modifier = Modifier.weight(1f)
                )
            }
        }

        FormSection(title = "Spor Amacın", icon = Icons.Filled.Flag) {
            FitnessGoal.entries.forEach { goal ->
                GoalOptionCard(
                    goal = goal,
                    selected = state.goal == goal,
                    onClick = { viewModel.onGoalSelected(goal) }
                )
            }
        }

        FormSection(title = "Seviyen", icon = Icons.Filled.FitnessCenter) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FitnessLevel.entries.forEach { level ->
                    SelectChip(
                        text = level.label,
                        selected = state.level == level,
                        onClick = { viewModel.onLevelSelected(level) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        AnimatedVisibility(visible = state.preview != null) {
            state.preview?.let { preview ->
                AppCard(containerColor = MaterialTheme.colorScheme.secondaryContainer) {
                    Text(
                        "Senin için hesapladık",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                        PreviewValue("VKİ", preview.bmi.oneDecimal(), preview.bmiCategory.label, preview.bmiCategory.color())
                        PreviewValue("Günlük Kalori", "${preview.dailyCalorieTarget}", "kcal", MaterialTheme.colorScheme.primary)
                        PreviewValue("Su Hedefi", "${preview.waterTargetGlasses}", "bardak", MaterialTheme.colorScheme.tertiary)
                    }
                }
            }
        }

        Button(
            onClick = viewModel::submit,
            enabled = !state.isSaving,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = MaterialTheme.shapes.medium
        ) {
            if (state.isSaving) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Icon(Icons.Filled.CheckCircle, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (isEditMode) "Değişiklikleri Kaydet" else "Profili Oluştur ve Başla")
            }
        }

        if (!isEditMode) {
            FilledTonalButton(
                onClick = viewModel::fillSampleAndContinue,
                enabled = !state.isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = MaterialTheme.shapes.medium
            ) {
                Icon(Icons.Filled.Bolt, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Sunum İçin Hızlı Giriş (Örnek Profil Doldur)", textAlign = TextAlign.Center)
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun WelcomeHeader(isEditMode: Boolean) {
    GradientCard {
        IconBadge(
            icon = Icons.Filled.FitnessCenter,
            tint = Color.White,
            background = Color.White.copy(alpha = 0.2f),
            size = 52.dp
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = if (isEditMode) "Profilini Düzenle" else "Evde Spor'a Hoş Geldin! 💪",
            style = MaterialTheme.typography.headlineSmall,
            color = Color.White
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = if (isEditMode) {
                "Bilgilerini güncelle; VKİ ve kalori hedefin yeniden hesaplanacak."
            } else {
                "Birkaç bilgiyle sana özel antrenman ve beslenme planını oluşturalım."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.9f)
        )
    }
}

@Composable
private fun FormSection(
    title: String,
    icon: ImageVector,
    content: @Composable () -> Unit
) {
    AppCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(8.dp))
            Text(title, style = MaterialTheme.typography.titleMedium)
        }
        Spacer(Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) { content() }
    }
}

@Composable
private fun NumberField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    suffix: String,
    icon: ImageVector,
    error: String?,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = { Icon(icon, contentDescription = null) },
        suffix = { Text(suffix) },
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
        modifier = modifier.fillMaxWidth()
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(text, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        },
        modifier = modifier,
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
        )
    )
}

@Composable
private fun GoalOptionCard(goal: FitnessGoal, selected: Boolean, onClick: () -> Unit) {
    val icon = when (goal) {
        FitnessGoal.LOSE_WEIGHT -> Icons.AutoMirrored.Filled.TrendingDown
        FitnessGoal.GAIN_MUSCLE -> Icons.Filled.FitnessCenter
        FitnessGoal.MAINTAIN -> Icons.Filled.SelfImprovement
    }
    val accent = when (goal) {
        FitnessGoal.LOSE_WEIGHT -> MaterialTheme.colorScheme.primary
        FitnessGoal.GAIN_MUSCLE -> MaterialTheme.colorScheme.tertiary
        FitnessGoal.MAINTAIN -> MaterialTheme.colorScheme.secondary
    }
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = if (selected) accent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceContainerHigh
        ),
        border = if (selected) BorderStroke(2.dp, accent) else null
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            IconBadge(icon = icon, tint = accent)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(goal.label, style = MaterialTheme.typography.titleMedium)
                Text(
                    goal.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (selected) {
                Icon(Icons.Filled.CheckCircle, contentDescription = "Seçili", tint = accent)
            }
        }
    }
}

@Composable
private fun PreviewValue(title: String, value: String, unit: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSecondaryContainer)
        Text(value, style = MaterialTheme.typography.headlineSmall, color = color)
        Text(unit, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSecondaryContainer)
    }
}
