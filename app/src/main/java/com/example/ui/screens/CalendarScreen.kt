package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.EditCalendar
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.CalendarLayer
import com.example.data.FlowLevel
import com.example.data.SimpleDate
import com.example.ui.components.ClasCard
import com.example.ui.components.ClasEmptyStateCard
import com.example.ui.components.ClasPrimaryButton
import com.example.ui.components.PhaseBadgePill
import com.example.ui.components.WellnessDisclaimerBanner
import com.example.ui.theme.ClasTheme
import com.example.viewmodel.ClasUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CalendarScreen(
    state: ClasUiState,
    onSelectDate: (SimpleDate) -> Unit,
    onShiftMonth: (Int) -> Unit,
    onJumpToday: () -> Unit,
    onToggleLayer: (CalendarLayer) -> Unit,
    onOpenLog: (SimpleDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = ClasTheme.extendedColors
    val (year, month) = state.visibleMonthYear
    val monthTitle = "${SimpleDate.ARABIC_MONTHS[(month - 1).coerceIn(0, 11)]} $year"

    val daysInMonth = SimpleDate.daysInMonth(year, month)
    val firstDay = SimpleDate(year, month, 1)
    val leadingBlanks = firstDay.arabicWeekdayIndex()
    val totalCells = leadingBlanks + daysInMonth
    val rows = (totalCells + 6) / 7

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ext.heroBrush),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Header + Month Navigation
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "التقويم",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "استعرضي دورتكِ وتوقعاتكِ بوضوح وهدوء",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                TextButton(
                    onClick = onJumpToday,
                    modifier = Modifier.testTag("calendar_jump_today"),
                ) {
                    Text(
                        text = "اليوم",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        // Layer Filter Chips
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CalendarLayer.entries.forEach { layer ->
                    val selected = layer in state.activeLayers
                    FilterChip(
                        selected = selected,
                        onClick = { onToggleLayer(layer) },
                        label = { Text(layer.labelAr, style = MaterialTheme.typography.labelMedium) },
                        shape = RoundedCornerShape(50),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = MaterialTheme.colorScheme.outline,
                            selectedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                        ),
                        modifier = Modifier.testTag("calendar_layer_${layer.name.lowercase()}"),
                    )
                }
            }
        }

        // Elevated Month Grid Card
        item {
            ClasCard(padding = PaddingValues(horizontal = 12.dp, vertical = 14.dp)) {
                // Month Switcher Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = { onShiftMonth(-1) },
                        modifier = Modifier.testTag("calendar_prev_month"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "الشهر السابق",
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Text(
                        text = monthTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    IconButton(
                        onClick = { onShiftMonth(1) },
                        modifier = Modifier.testTag("calendar_next_month"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = "الشهر التالي",
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Arabic Weekday Headers
                Row(modifier = Modifier.fillMaxWidth()) {
                    SimpleDate.ARABIC_WEEKDAYS_SHORT.forEach { dayName ->
                        Text(
                            text = dayName,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Day Rows
                for (r in 0 until rows) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        for (c in 0 until 7) {
                            val cellIndex = r * 7 + c
                            val dayNum = cellIndex - leadingBlanks + 1
                            if (dayNum in 1..daysInMonth) {
                                val date = SimpleDate(year, month, dayNum)
                                val log = state.logs[date]
                                CalendarDayCell(
                                    date = date,
                                    isSelected = date == state.selectedDate,
                                    isToday = date == state.today,
                                    isPeriod = CalendarLayer.PERIODS in state.activeLayers && date in state.summary.periodDates,
                                    isPredicted = CalendarLayer.PERIODS in state.activeLayers && date in state.summary.predictedPeriodDates,
                                    isFertile = CalendarLayer.FERTILE in state.activeLayers && date in state.summary.fertileDates,
                                    isOvulation = CalendarLayer.FERTILE in state.activeLayers && date in state.summary.ovulationDates,
                                    hasSymptom = CalendarLayer.SYMPTOMS in state.activeLayers && log != null && (log.symptoms.isNotEmpty() || log.moods.isNotEmpty()),
                                    onClick = { onSelectDate(date) },
                                    modifier = Modifier.weight(1f),
                                )
                            } else {
                                Spacer(modifier = Modifier.weight(1f).height(48.dp))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Harmony Legend
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    LegendDot(color = ext.period, label = "الدورة")
                    LegendDot(color = ext.predictedPeriod, label = "متوقعة", outlined = true)
                    LegendDot(color = ext.fertileFill, label = "خصوبة", border = ext.fertile)
                    LegendDot(color = ext.ovulation, label = "إباضة")
                }
            }
        }

        // Animated Selected Day Detail Panel
        item {
            AnimatedContent(
                targetState = state.selectedDate,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "calendar_day_detail",
            ) { date ->
                val log = state.logs[date]
                val phase = state.summary.phaseForDate(date)

                if (log == null || !log.hasContent) {
                    ClasEmptyStateCard(
                        icon = Icons.Outlined.EditCalendar,
                        title = "${date.formatArabicFull()} • لا توجد سجلات",
                        message = "يمكنكِ إضافة الأعراض، الحالة المزاجية، ساعات النوم أو بداية الدورة لهذا اليوم.",
                        actionLabel = "سجّلي هذا اليوم",
                        onAction = { onOpenLog(date) },
                    )
                } else {
                    ClasCard(modifier = Modifier.testTag("calendar_day_detail_card")) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = date.formatArabicFull(),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                if (log.flow != FlowLevel.NONE) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Rounded.WaterDrop,
                                            contentDescription = null,
                                            tint = ext.period,
                                            modifier = Modifier.size(15.dp),
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "التدفق: ${log.flow.labelAr}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ext.period,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                }
                            }
                            PhaseBadgePill(label = phase.titleAr)
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            MiniStatChip(icon = Icons.Rounded.Bedtime, text = "${log.sleepHours} س نوم", tint = ext.sleep)
                            MiniStatChip(icon = Icons.Rounded.Bolt, text = "طاقة ${log.energyLevel}/5", tint = ext.mood)
                        }

                        if (log.symptoms.isNotEmpty() || log.moods.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                log.symptoms.forEach { s ->
                                    TagPill(text = s.labelAr, container = MaterialTheme.colorScheme.primaryContainer, content = MaterialTheme.colorScheme.onPrimaryContainer)
                                }
                                log.moods.forEach { m ->
                                    TagPill(text = m.labelAr, container = MaterialTheme.colorScheme.tertiaryContainer, content = MaterialTheme.colorScheme.onTertiaryContainer)
                                }
                            }
                        }

                        if (log.note.isNotBlank()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "“${log.note}”",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(12.dp),
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        ClasPrimaryButton(
                            text = "تعديل سجل اليوم",
                            onClick = { onOpenLog(date) },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "calendar_edit_day_button",
                        )
                    }
                }
            }
        }

        item {
            WellnessDisclaimerBanner()
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun CalendarDayCell(
    date: SimpleDate,
    isSelected: Boolean,
    isToday: Boolean,
    isPeriod: Boolean,
    isPredicted: Boolean,
    isFertile: Boolean,
    isOvulation: Boolean,
    hasSymptom: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = ClasTheme.extendedColors
    val primaryColor = MaterialTheme.colorScheme.primary
    val predictedColor = ext.predictedPeriod
    val fertileFillColor = ext.fertileFill
    val ovulationColor = ext.ovulation
    val periodColor = ext.period

    Box(
        modifier = modifier
            .height(48.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag("calendar_day_${date.year}_${date.month}_${date.day}"),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(40.dp)) {
            val radius = size.minDimension / 2f
            val center = Offset(size.width / 2f, size.height / 2f)

            if (isFertile && !isPeriod) {
                drawCircle(color = fertileFillColor, radius = radius - 1.dp.toPx(), center = center)
            }
            if (isPeriod) {
                drawCircle(color = periodColor, radius = radius - 1.dp.toPx(), center = center)
            } else if (isPredicted) {
                drawCircle(
                    color = predictedColor,
                    radius = radius - 2.dp.toPx(),
                    center = center,
                    style = Stroke(
                        width = 1.6.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)),
                    ),
                )
            }
            if (isSelected) {
                drawCircle(
                    color = primaryColor,
                    radius = radius,
                    center = center,
                    style = Stroke(width = 2.2.dp.toPx()),
                )
            } else if (isToday && !isPeriod) {
                drawCircle(
                    color = primaryColor.copy(alpha = 0.45f),
                    radius = radius - 1.dp.toPx(),
                    center = center,
                    style = Stroke(width = 1.4.dp.toPx()),
                )
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = date.day.toString(),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isSelected || isToday || isPeriod || isOvulation) FontWeight.Bold else FontWeight.Normal,
                color = when {
                    isPeriod -> Color.White
                    isOvulation -> ovulationColor
                    else -> MaterialTheme.colorScheme.onSurface
                },
            )
            if (isOvulation || hasSymptom) {
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isPeriod -> Color.White.copy(alpha = 0.9f)
                                isOvulation -> ovulationColor
                                else -> ext.sleep
                            }
                        )
                )
            }
        }
    }
}

@Composable
private fun LegendDot(
    color: Color,
    label: String,
    outlined: Boolean = false,
    border: Color? = null,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(
            modifier = Modifier.size(10.dp),
            shape = CircleShape,
            color = if (outlined) Color.Transparent else color,
            border = when {
                outlined -> BorderStroke(1.5.dp, color)
                border != null -> BorderStroke(1.dp, border)
                else -> null
            },
        ) {}
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun MiniStatChip(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String, tint: Color) {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(5.dp))
            Text(text = text, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun TagPill(text: String, container: Color, content: Color) {
    Surface(shape = RoundedCornerShape(50), color = container) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = content,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
        )
    }
}
