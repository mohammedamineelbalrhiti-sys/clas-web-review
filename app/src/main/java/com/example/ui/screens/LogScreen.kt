package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.DailyLog
import com.example.data.FlowLevel
import com.example.data.MoodOption
import com.example.data.SimpleDate
import com.example.data.SymptomOption
import com.example.ui.components.ClasCard
import com.example.ui.components.ClasPrimaryButton
import com.example.ui.components.PhaseBadgePill
import com.example.ui.components.WellnessDisclaimerBanner
import com.example.ui.theme.ClasTheme
import com.example.viewmodel.ClasUiState
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LogScreen(
    state: ClasUiState,
    targetDate: SimpleDate,
    onChangeDate: (SimpleDate) -> Unit,
    onSaveLog: (DailyLog) -> Unit,
    onDeleteLog: (SimpleDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = ClasTheme.extendedColors
    val existing = state.logs[targetDate]

    var flow by remember(targetDate, existing) { mutableStateOf(existing?.flow ?: FlowLevel.NONE) }
    var symptoms by remember(targetDate, existing) { mutableStateOf(existing?.symptoms ?: emptySet()) }
    var moods by remember(targetDate, existing) { mutableStateOf(existing?.moods ?: emptySet()) }
    var energy by remember(targetDate, existing) { mutableIntStateOf(existing?.energyLevel ?: 3) }
    var sleepHours by remember(targetDate, existing) { mutableFloatStateOf(existing?.sleepHours ?: 7.5f) }
    var sleepQuality by remember(targetDate, existing) { mutableIntStateOf(existing?.sleepQuality ?: 4) }
    var waterCups by remember(targetDate, existing) { mutableIntStateOf(existing?.waterCups ?: 6) }
    var note by remember(targetDate, existing) { mutableStateOf(existing?.note ?: "") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ext.heroBrush),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "تسجيل اليوم",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "دوّني كيف تشعرين اليوم لمتابعة إيقاع جسمكِ",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (existing != null) {
                    IconButton(
                        onClick = { onDeleteLog(targetDate) },
                        modifier = Modifier.testTag("log_clear_day_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "مسح سجل اليوم",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        // Date Selector Card
        item {
            ClasCard(padding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = { onChangeDate(targetDate.plusDays(-1)) },
                        modifier = Modifier.testTag("log_prev_day"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "اليوم السابق",
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = targetDate.formatArabicFull(),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        if (targetDate == state.today) {
                            Text(
                                text = "اليوم الحالي",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                    IconButton(
                        onClick = { onChangeDate(targetDate.plusDays(1)) },
                        modifier = Modifier.testTag("log_next_day"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = "اليوم التالي",
                        )
                    }
                }
            }
        }

        // Period Flow Card
        item {
            ClasCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.WaterDrop,
                        contentDescription = null,
                        tint = ext.period,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "تدفق الدورة الشهرية",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    FlowLevel.entries.forEach { level ->
                        val selected = flow == level
                        FilterChip(
                            selected = selected,
                            onClick = { flow = level },
                            label = { Text(level.labelAr, style = MaterialTheme.typography.labelMedium) },
                            leadingIcon = if (selected) {
                                { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null,
                            shape = RoundedCornerShape(50),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ext.period,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                            modifier = Modifier.testTag("flow_chip_${level.name.lowercase()}"),
                        )
                    }
                }
            }
        }

        // Physical Symptoms Card
        item {
            ClasCard {
                Text(
                    text = "الأعراض الجسدية",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "اختاري كل ما تشعرين به اليوم",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    SymptomOption.entries.forEach { option ->
                        val selected = option in symptoms
                        FilterChip(
                            selected = selected,
                            onClick = {
                                symptoms = if (selected) symptoms - option else symptoms + option
                            },
                            label = { Text(option.labelAr, style = MaterialTheme.typography.labelMedium) },
                            shape = RoundedCornerShape(50),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            ),
                            modifier = Modifier.testTag("symptom_chip_${option.id}"),
                        )
                    }
                }
            }
        }

        // Mood & Energy Card
        item {
            ClasCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = null,
                        tint = ext.mood,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "المزاج ومستوى الطاقة",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    MoodOption.entries.forEach { mood ->
                        val selected = mood in moods
                        FilterChip(
                            selected = selected,
                            onClick = {
                                moods = if (selected) moods - mood else moods + mood
                            },
                            label = { Text(mood.labelAr, style = MaterialTheme.typography.labelMedium) },
                            shape = RoundedCornerShape(50),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onTertiaryContainer,
                            ),
                            modifier = Modifier.testTag("mood_chip_${mood.id}"),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "مستوى الطاقة اليوم",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    PhaseBadgePill(
                        label = "$energy / 5",
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
                Slider(
                    value = energy.toFloat(),
                    onValueChange = { energy = it.roundToInt().coerceIn(1, 5) },
                    valueRange = 1f..5f,
                    steps = 3,
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.primary,
                        inactiveTrackColor = MaterialTheme.colorScheme.primaryContainer,
                    ),
                    modifier = Modifier.testTag("log_energy_slider"),
                )
            }
        }

        // Sleep & Hydration Card
        item {
            ClasCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Bedtime,
                        contentDescription = null,
                        tint = ext.sleep,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "النوم والترطيب",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))

                // Sleep Hours Stepper
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "ساعات النوم",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { sleepHours = (sleepHours - 0.5f).coerceAtLeast(1f) },
                            modifier = Modifier.testTag("sleep_minus"),
                        ) {
                            Icon(Icons.Rounded.Remove, contentDescription = "إنقاص ساعات النوم")
                        }
                        Text(
                            text = "${(sleepHours * 10).roundToInt() / 10f} س",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        IconButton(
                            onClick = { sleepHours = (sleepHours + 0.5f).coerceAtMost(14f) },
                            modifier = Modifier.testTag("sleep_plus"),
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "زيادة ساعات النوم")
                        }
                    }
                }

                // Sleep Quality Stars (48dp touch targets!)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "جودة النوم",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Row {
                        for (star in 1..5) {
                            IconButton(
                                onClick = { sleepQuality = star },
                                modifier = Modifier.testTag("sleep_star_$star"),
                            ) {
                                Icon(
                                    imageVector = if (star <= sleepQuality) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                    contentDescription = "تقييم النوم $star من 5",
                                    tint = if (star <= sleepQuality) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }
                    }
                }

                // Water Cups Stepper
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.LocalDrink,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "أكواب الماء",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { waterCups = (waterCups - 1).coerceAtLeast(0) },
                            modifier = Modifier.testTag("water_minus"),
                        ) {
                            Icon(Icons.Rounded.Remove, contentDescription = "إنقاص الماء")
                        }
                        Text(
                            text = "$waterCups",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        IconButton(
                            onClick = { waterCups = (waterCups + 1).coerceAtMost(20) },
                            modifier = Modifier.testTag("water_plus"),
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "زيادة الماء")
                        }
                    }
                }
            }
        }

        // Notes Card
        item {
            ClasCard {
                Text(
                    text = "ملاحظة شخصية",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    placeholder = { Text("اكتبي شعوركِ أو أي ملاحظة لطيفة لهذا اليوم...") },
                    minLines = 3,
                    maxLines = 5,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("log_note_input"),
                )
            }
        }

        // Save Action Button
        item {
            if (state.isSavingLog) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp,
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "جارٍ الحفظ...",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    }
                }
            } else {
                ClasPrimaryButton(
                    text = "حفظ سجل اليوم",
                    icon = Icons.Rounded.Check,
                    onClick = {
                        onSaveLog(
                            DailyLog(
                                date = targetDate,
                                flow = flow,
                                symptoms = symptoms,
                                moods = moods,
                                energyLevel = energy,
                                sleepHours = (sleepHours * 10).roundToInt() / 10f,
                                sleepQuality = sleepQuality,
                                waterCups = waterCups,
                                note = note.trim(),
                            )
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "log_save_button",
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
            ) {
                TextButton(
                    onClick = {
                        flow = FlowLevel.NONE
                        symptoms = emptySet()
                        moods = emptySet()
                        energy = 3
                        sleepHours = 7.5f
                        sleepQuality = 4
                        waterCups = 6
                        note = ""
                    },
                ) {
                    Text("إعادة تعيين الحقول", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            WellnessDisclaimerBanner()
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
