package com.example.evdespor.presentation.diet

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.evdespor.domain.model.CustomMeal
import com.example.evdespor.domain.model.PlannedMeal
import com.example.evdespor.presentation.components.GradientCard
import com.example.evdespor.presentation.components.IconBadge
import com.example.evdespor.presentation.components.LoadingBox
import com.example.evdespor.presentation.components.MacroPill
import com.example.evdespor.presentation.components.ScreenHeader
import com.example.evdespor.presentation.components.SectionTitle
import com.example.evdespor.presentation.components.TagChip
import com.example.evdespor.presentation.theme.CarbsColor
import com.example.evdespor.presentation.theme.FatColor
import com.example.evdespor.presentation.theme.ProteinColor
import com.example.evdespor.presentation.theme.SuccessGreen
import com.example.evdespor.presentation.util.icon
import java.io.File

@Composable
fun DietScreen(viewModel: DietViewModel = viewModel(factory = DietViewModel.Factory)) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val photoState by viewModel.photoState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Kamera, çektiği fotoğrafı uygulamanın önbelleğindeki bu dosyaya yazar
    var pendingCameraUri by rememberSaveable { mutableStateOf<String?>(null) }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { saved ->
        val uri = pendingCameraUri
        if (saved && uri != null) viewModel.onPhotoSelected(uri)
        pendingCameraUri = null
    }
    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) viewModel.onPhotoSelected(uri.toString())
    }

    photoState?.let { photo ->
        PhotoMealSheet(
            state = photo,
            allFoods = viewModel.allFoods,
            onSelectFood = viewModel::selectFood,
            onSelectPortion = viewModel::selectPortion,
            onToggleAllFoods = viewModel::toggleAllFoods,
            onConfirm = viewModel::confirmPhotoMeal,
            onDismiss = viewModel::dismissPhoto
        )
    }

    if (state.isLoading) {
        LoadingBox()
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ScreenHeader(
                title = "Günlük Diyet",
                subtitle = "Hedefine uygun hazır menün 🥗",
                trailing = state.plan.goal?.let { goal ->
                    { TagChip(text = goal.label, color = MaterialTheme.colorScheme.primary, icon = Icons.Filled.Flag) }
                }
            )
        }
        item { NutritionSummaryCard(state) }
        item {
            PhotoEntryCard(
                onCamera = {
                    val dir = File(context.cacheDir, "meal_photos").apply { mkdirs() }
                    val file = File(dir, "meal_${System.currentTimeMillis()}.jpg")
                    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                    pendingCameraUri = uri.toString()
                    cameraLauncher.launch(uri)
                },
                onGallery = {
                    galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
            )
        }
        if (state.plan.customMeals.isNotEmpty()) {
            item { SectionTitle("Eklediğin Öğünler") }
            items(state.plan.customMeals, key = { "custom_${it.id}" }) { meal ->
                CustomMealCard(meal = meal, onDelete = { viewModel.deleteCustomMeal(meal) })
            }
            item { SectionTitle("Günün Menüsü") }
        }
        items(state.plan.meals, key = { it.type.name }) { meal ->
            MealCard(
                meal = meal,
                onToggleEaten = { viewModel.toggleEaten(meal) },
                onSuggestAlternative = { viewModel.suggestAlternative(meal) }
            )
        }
        item {
            Text(
                text = "Menünün toplamı ${state.plannedCalories} kcal · Günlük hedefin ${state.calorieTarget} kcal. " +
                    "Değerler ortalama porsiyonlara göre tahminidir.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }
}

@Composable
private fun NutritionSummaryCard(state: DietUiState) {
    val plan = state.plan
    GradientCard {
        Text("Bugün Alınan", style = MaterialTheme.typography.titleMedium, color = Color.White.copy(alpha = 0.9f))
        Row(verticalAlignment = Alignment.Bottom) {
            Text("${plan.consumedCalories}", style = MaterialTheme.typography.displaySmall, color = Color.White)
            Spacer(Modifier.width(6.dp))
            Text(
                "/ ${state.calorieTarget} kcal",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White.copy(alpha = 0.85f),
                modifier = Modifier.padding(bottom = 6.dp)
            )
        }
        Spacer(Modifier.height(8.dp))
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
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            MacroSummary("Protein", plan.consumedProtein, ProteinColor)
            MacroSummary("Karbonhidrat", plan.consumedCarbs, CarbsColor)
            MacroSummary("Yağ", plan.consumedFat, FatColor)
            MacroSummary("Öğün", null, Color.White, text = "${plan.eatenCount}/${plan.meals.size}")
        }
    }
}

@Composable
private fun MacroSummary(label: String, grams: Int?, dotColor: Color, text: String? = null) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = text ?: "${grams}g",
            style = MaterialTheme.typography.titleMedium,
            color = Color.White
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (grams != null) {
                Icon(
                    Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = dotColor,
                    modifier = Modifier.size(10.dp)
                )
                Spacer(Modifier.width(3.dp))
            }
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
        }
    }
}

@Composable
private fun MealCard(
    meal: PlannedMeal,
    onToggleEaten: () -> Unit,
    onSuggestAlternative: () -> Unit
) {
    val container by animateColorAsState(
        targetValue = if (meal.eaten) SuccessGreen.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceContainerLow,
        label = "mealCardColor"
    )
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = container)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBadge(
                    icon = meal.type.icon(),
                    tint = if (meal.eaten) SuccessGreen else MaterialTheme.colorScheme.secondary
                )
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(meal.type.label, style = MaterialTheme.typography.titleMedium)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.Schedule,
                            contentDescription = null,
                            modifier = Modifier.size(12.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            meal.type.timeHint,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        "${meal.meal.calories}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text("kcal", style = MaterialTheme.typography.labelSmall)
                }
            }
            Spacer(Modifier.height(12.dp))

            AnimatedContent(
                targetState = meal.meal,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "mealContent"
            ) { content ->
                Column {
                    Text(content.name, style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(2.dp))
                    Text(
                        content.items,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        MacroPill("P", content.proteinG, ProteinColor)
                        MacroPill("K", content.carbsG, CarbsColor)
                        MacroPill("Y", content.fatG, FatColor)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Button(
                    onClick = onToggleEaten,
                    modifier = Modifier.weight(1f),
                    colors = if (meal.eaten) {
                        ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                    } else {
                        ButtonDefaults.buttonColors()
                    }
                ) {
                    Icon(
                        if (meal.eaten) Icons.Filled.CheckCircle else Icons.Filled.Check,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(if (meal.eaten) "Yenildi" else "Yedim")
                }
                OutlinedButton(
                    onClick = onSuggestAlternative,
                    enabled = !meal.eaten && meal.optionCount > 1,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.Autorenew, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Alternatif Öner")
                }
            }
            Text(
                text = "Seçenek ${meal.variantIndex + 1}/${meal.optionCount}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .align(Alignment.End)
                    .padding(top = 6.dp)
            )
        }
    }
}

@Composable
private fun PhotoEntryCard(onCamera: () -> Unit, onGallery: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBadge(icon = Icons.Filled.PhotoCamera, tint = MaterialTheme.colorScheme.tertiary)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        "Fotoğrafla Kalori Hesapla",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                    Text(
                        "Menü dışı bir şey mi yedin? Fotoğrafını çek, kalorisini tahmin edelim.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f)
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onCamera,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                ) {
                    Icon(Icons.Filled.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Kamera")
                }
                OutlinedButton(onClick = onGallery, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Galeri")
                }
            }
        }
    }
}

@Composable
private fun CustomMealCard(meal: CustomMeal, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = SuccessGreen.copy(alpha = 0.12f))
    ) {
        Column(Modifier.padding(start = 16.dp, top = 12.dp, bottom = 14.dp, end = 4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBadge(icon = Icons.Filled.PhotoCamera, tint = SuccessGreen, size = 40.dp)
                Spacer(Modifier.width(12.dp))
                Text(meal.name, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                Text(
                    "${meal.calories} kcal",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Öğünü sil", tint = MaterialTheme.colorScheme.error)
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(start = 52.dp)) {
                MacroPill("P", meal.proteinG, ProteinColor)
                MacroPill("K", meal.carbsG, CarbsColor)
                MacroPill("Y", meal.fatG, FatColor)
            }
        }
    }
}
