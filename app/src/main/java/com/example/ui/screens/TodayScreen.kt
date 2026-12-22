package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ChildFriendly
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.Mood
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.FlowLevel
import com.example.data.SimpleDate
import com.example.ui.components.ClasCard
import com.example.ui.components.ClasPrimaryButton
import com.example.ui.components.CycleProgressRing
import com.example.ui.components.PhaseBadgePill
import com.example.ui.components.WellnessDisclaimerBanner
import com.example.ui.theme.ClasTheme
import com.example.viewmodel.ClasUiState

@Composable
fun TodayScreen(
    state: ClasUiState,
    onSelectDate: (SimpleDate) -> Unit,
    onOpenLog: (SimpleDate) -> Unit,
    onQuickTogglePeriod: () -> Unit,
    onOpenFertility: () -> Unit,
    onOpenInsights: () -> Unit,
    onOpenPregnancy: () -> Unit,
    onTogglePregnancyMode: (Boolean) -> Unit,
    onToggleDarkTheme: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = ClasTheme.extendedColors
    val isPreg = state.preferences.isPregnancyMode
    val todayLog = state.logs[state.today]
    val isPeriodToday = todayLog?.flow != null && todayLog.flow != FlowLevel.NONE

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 28.dp),
    ) {
        // Atmospheric Blush Hero Section
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ext.heroBrush)
                    .padding(horizontal = 20.dp)
                    .padding(top = 12.dp, bottom = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "CLAS",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "أهلاً بكِ، ليان",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }

                    // Mode toggle pill (Cycle <-> Pregnancy)
                    Surface(
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(50))
                            .clickable { onTogglePregnancyMode(!isPreg) }
                            .testTag("today_mode_toggle"),
                        shape = RoundedCornerShape(50),
                        color = if (isPreg) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = if (isPreg) Icons.Rounded.ChildFriendly else Icons.Rounded.Favorite,
                                contentDescription = null,
                                tint = if (isPreg) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isPreg) "وضع الحمل" else "الحمل",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isPreg) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }

                    IconButton(
                        onClick = { onToggleDarkTheme(!ext.isDark) },
                        modifier = Modifier.testTag("today_theme_toggle"),
                    ) {
                        Icon(
                            imageVector = if (ext.isDark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                            contentDescription = "تبديل المظهر الفاتح والداكن",
                            tint = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Interactive 7-day quick week strip
                WeekStripRow(
                    state = state,
                    onSelectDate = onSelectDate,
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Flagship Animated Hero Ring (Cycle Mode <-> Pregnancy Mode)
                AnimatedContent(
                    targetState = isPreg,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "hero_mode_switch",
                ) { pregnancyActive ->
                    if (pregnancyActive) {
                        PregnancyHeroRing(
                            week = state.pregnancyInfo.week,
                            trimester = state.pregnancyInfo.trimesterAr,
                            sizeLabel = state.pregnancyInfo.sizeComparisonAr,
                            onTap = onOpenPregnancy,
                        )
                    } else {
                        CycleHeroRing(state = state)
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Primary Actions Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                ) {
                    ClasPrimaryButton(
                        text = if (isPreg) "سجّلي أعراض الحمل" else "تسجيل اليوم",
                        icon = Icons.Rounded.Add,
                        onClick = { onOpenLog(state.selectedDate) },
                        modifier = Modifier.weight(1f),
                        testTag = "today_log_button",
                    )
                    OutlinedButton(
                        onClick = {
                            if (isPreg) onOpenPregnancy() else onQuickTogglePeriod()
                        },
                        modifier = Modifier
                            .height(52.dp)
                            .testTag("today_secondary_action"),
                        shape = RoundedCornerShape(28.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                            contentColor = MaterialTheme.colorScheme.primary,
                        ),
                    ) {
                        Icon(
                            imageVector = if (isPreg) Icons.Rounded.ChildFriendly else Icons.Rounded.WaterDrop,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when {
                                isPreg -> "متابعة الأسبوع"
                                isPeriodToday -> "إزالة الدورة"
                                else -> "بداية الدورة"
                            },
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }

        // Elevated Wellness Cards
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (!isPreg) {
                    // Fertility & Ovulation Snapshot
                    FertilitySnapshotCard(
                        state = state,
                        onClick = onOpenFertility,
                    )
                } else {
                    // Pregnancy Milestone Quick Card
                    ClasCard(
                        onClick = onOpenPregnancy,
                        modifier = Modifier.testTag("today_pregnancy_card"),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(id = R.drawable.img_pregnancy_bloom),
                                contentDescription = stringResource(R.string.cd_pregnancy_bloom),
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop,
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = state.pregnancyInfo.titleAr,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "الحجم التقريبي: ${state.pregnancyInfo.sizeComparisonAr} (${state.pregnancyInfo.lengthCmAr})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }

                // Today's Wellness Summary
                TodayWellnessCard(
                    state = state,
                    onEdit = { onOpenLog(state.selectedDate) },
                )

                // Personalized Insight Spotlight
                val topInsight = state.insights.firstOrNull()
                if (topInsight != null) {
                    ClasCard(
                        onClick = onOpenInsights,
                        modifier = Modifier.testTag("today_insights_card"),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Insights,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = topInsight.tagAr,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Text(
                                    text = topInsight.titleAr,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            PhaseBadgePill(label = topInsight.metricBadgeAr)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = topInsight.bodyAr,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))
                WellnessDisclaimerBanner()
            }
        }
    }
}

@Composable
private fun CycleHeroRing(state: ClasUiState) {
    val summary = state.summary
    CycleProgressRing(
        progress = summary.phaseProgress,
        periodFraction = summary.averagePeriodLength.toFloat() / summary.averageCycleLength.toFloat(),
        fertileStartFraction = ((summary.averageCycleLength - 18).coerceAtLeast(6)).toFloat() / summary.averageCycleLength.toFloat(),
        fertileSweepFraction = 6f / summary.averageCycleLength.toFloat(),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 24.dp),
        ) {
            PhaseBadgePill(label = summary.currentPhase.titleAr)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "اليوم ${summary.currentDay}",
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Text(
                text = if (summary.daysUntilNextPeriod == 0) {
                    "الدورة متوقعة اليوم"
                } else {
                    "متبقي ${summary.daysUntilNextPeriod} يوماً للدورة القادمة"
                },
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun PregnancyHeroRing(
    week: Int,
    trimester: String,
    sizeLabel: String,
    onTap: () -> Unit,
) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .clickable(onClick = onTap),
        contentAlignment = Alignment.Center,
    ) {
        CycleProgressRing(
            progress = week / 40f,
            isPregnancyStyle = true,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 24.dp),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_pregnancy_bloom),
                    contentDescription = stringResource(R.string.cd_pregnancy_bloom),
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "الأسبوع $week",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "$trimester • $sizeLabel",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun WeekStripRow(
    state: ClasUiState,
    onSelectDate: (SimpleDate) -> Unit,
) {
    val ext = ClasTheme.extendedColors
    val days = (-3..3).map { state.today.plusDays(it) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        days.forEach { date ->
            val isSelected = date == state.selectedDate
            val isPeriod = date in state.summary.periodDates
            val isFertile = date in state.summary.fertileDates
            val isToday = date == state.today

            Surface(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 2.dp)
                    .height(66.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onSelectDate(date) }
                    .testTag("week_strip_day_${date.day}"),
                shape = RoundedCornerShape(20.dp),
                color = when {
                    isSelected -> MaterialTheme.colorScheme.primary
                    isToday -> MaterialTheme.colorScheme.surface
                    else -> Color.Transparent
                },
                border = if (isToday && !isSelected) {
                    BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                } else null,
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = date.arabicWeekdayShort(),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = date.day.toString(),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onBackground,
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    isSelected -> MaterialTheme.colorScheme.onPrimary
                                    isPeriod -> ext.period
                                    isFertile -> ext.fertile
                                    else -> Color.Transparent
                                }
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun FertilitySnapshotCard(
    state: ClasUiState,
    onClick: () -> Unit,
) {
    val ext = ClasTheme.extendedColors
    val summary = state.summary
    ClasCard(
        onClick = onClick,
        modifier = Modifier.testTag("today_fertility_card"),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "نافذة الخصوبة والإباضة",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "تقديرات توعوية: ${summary.fertileStart.formatArabicShort()} – ${summary.fertileEnd.formatArabicShort()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            PhaseBadgePill(
                label = summary.fertilityLevelLabelAr,
                containerColor = ext.fertileFill,
                contentColor = ext.ovulation,
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        LinearProgressIndicator(
            progress = {
                when (summary.currentPhase) {
                    com.example.data.CyclePhase.OVULATION -> 0.95f
                    com.example.data.CyclePhase.FERTILE -> 0.72f
                    com.example.data.CyclePhase.FOLLICULAR -> 0.45f
                    else -> 0.16f
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50)),
            color = ext.fertile,
            trackColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
            strokeCap = StrokeCap.Round,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "يوم الإباضة المتوقع: ${summary.ovulationDate.formatArabicShort()}",
                style = MaterialTheme.typography.labelSmall,
                color = ext.ovulation,
            )
            Text(
                text = "عرض التفاصيل",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun TodayWellnessCard(
    state: ClasUiState,
    onEdit: () -> Unit,
) {
    val ext = ClasTheme.extendedColors
    val log = state.selectedDayLog

    ClasCard(
        onClick = onEdit,
        modifier = Modifier.testTag("today_wellness_card"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "ملخص رفاهيتكِ • ${state.selectedDate.formatArabicShort()}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "تعديل",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            WellnessMetricTile(
                icon = Icons.Rounded.Bolt,
                label = "الطاقة",
                value = "${log.energyLevel}/5",
                tint = ext.mood,
                modifier = Modifier.weight(1f),
            )
            WellnessMetricTile(
                icon = Icons.Rounded.Bedtime,
                label = "النوم",
                value = "${log.sleepHours} س",
                tint = ext.sleep,
                modifier = Modifier.weight(1f),
            )
            WellnessMetricTile(
                icon = Icons.Rounded.LocalDrink,
                label = "الماء",
                value = "${log.waterCups} أكواب",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f),
            )
        }
        if (log.moods.isNotEmpty() || log.symptoms.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Mood,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                )
                val summaryText = (log.moods.map { it.labelAr } + log.symptoms.map { it.labelAr })
                    .take(4)
                    .joinToString(" • ")
                Text(
                    text = summaryText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun WellnessMetricTile(
    icon: ImageVector,
    label: String,
    value: String,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
