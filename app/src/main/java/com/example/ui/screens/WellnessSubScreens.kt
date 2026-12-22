package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CyclePhase
import com.example.ui.components.ClasCard
import com.example.ui.components.ClasEmptyStateCard
import com.example.ui.components.ClasPrimaryButton
import com.example.ui.components.ClasScreenTopBar
import com.example.ui.components.CycleProgressRing
import com.example.ui.components.PhaseBadgePill
import com.example.ui.components.WellnessDisclaimerBanner
import com.example.ui.theme.ClasTheme
import com.example.viewmodel.ClasUiState
import kotlin.math.roundToInt

@Composable
fun FertilityScreen(
    state: ClasUiState,
    onBack: () -> Unit,
    onOpenCalendar: () -> Unit,
) {
    val ext = ClasTheme.extendedColors
    val summary = state.summary

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ext.heroBrush),
    ) {
        ClasScreenTopBar(
            title = "الخصوبة والإباضة",
            subtitle = "نافذة تقديرية توعوية مبنية على دوراتكِ",
            onBack = onBack,
        )
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                ClasCard(containerColor = ext.fertileFill.copy(alpha = if (ext.isDark) 0.7f else 0.85f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surface),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Favorite,
                                contentDescription = null,
                                tint = ext.ovulation,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "مستوى الخصوبة اليوم",
                                style = MaterialTheme.typography.labelMedium,
                                color = ext.ovulation,
                            )
                            Text(
                                text = summary.fertilityLevelLabelAr,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "النافذة المقدّرة: ${summary.fertileStart.formatArabicShort()} إلى ${summary.fertileEnd.formatArabicShort()}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "يوم الإباضة المتوقع: ${summary.ovulationDate.formatArabicFull()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            item {
                ClasCard {
                    Text(
                        text = "مراحل دورتكِ الحالية",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    listOf(
                        CyclePhase.MENSTRUAL to "الأيام 1–${summary.averagePeriodLength}",
                        CyclePhase.FOLLICULAR to "الأيام ${summary.averagePeriodLength + 1}–${(summary.averageCycleLength - 19).coerceAtLeast(8)}",
                        CyclePhase.FERTILE to "الأيام ${(summary.averageCycleLength - 18).coerceAtLeast(9)}–${summary.averageCycleLength - 13}",
                        CyclePhase.LUTEAL to "الأيام ${summary.averageCycleLength - 12}–${summary.averageCycleLength}",
                    ).forEach { (phase, range) ->
                        val active = summary.currentPhase == phase ||
                            (summary.currentPhase == CyclePhase.OVULATION && phase == CyclePhase.FERTILE)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = if (active) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = phase.titleAr,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = phase.subtitleAr,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            PhaseBadgePill(label = range)
                        }
                    }
                }
            }

            item {
                ClasPrimaryButton(
                    text = "استعراض نافذة الخصوبة في التقويم",
                    onClick = onOpenCalendar,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "fertility_open_calendar",
                )
            }

            item {
                WellnessDisclaimerBanner(
                    text = "تنويه مهم: هذه التقديرات للتوعية الشخصية فقط ولا تُعدّ وسيلةً لمنع الحمل أو تشخيصاً طبياً للخصوبة."
                )
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
fun InsightsScreen(
    state: ClasUiState,
    onRefresh: () -> Unit,
    onOpenLog: () -> Unit,
    onBack: () -> Unit,
) {
    val ext = ClasTheme.extendedColors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ext.heroBrush),
    ) {
        ClasScreenTopBar(
            title = "رؤى صحية",
            subtitle = "ملخصات أنماط مستخلصة من سجلاتكِ التجريبية",
            onBack = onBack,
            actions = {
                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier.testTag("insights_refresh_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "تحديث الرؤى",
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            },
        )
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (state.isRefreshingInsights) {
                item {
                    ClasCard {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.primary,
                                strokeWidth = 2.dp,
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "جارٍ تحليل أنماط دورتكِ...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            if (state.insightsError != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = ext.errorFill,
                        border = BorderStroke(1.dp, ext.error.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = ext.error)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(state.insightsError, color = ext.error, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            TextButton(onClick = onRefresh) { Text("إعادة") }
                        }
                    }
                }
            }

            if (state.insights.isEmpty()) {
                item {
                    ClasEmptyStateCard(
                        icon = Icons.Outlined.Insights,
                        title = "لا توجد رؤى متاحة بعد",
                        message = "ابدئي بتسجيل أيام دورتكِ، مزاجكِ، ونومكِ لتظهر لكِ الأنماط والملخصات.",
                        actionLabel = "إضافة أول سجل",
                        onAction = onOpenLog,
                    )
                }
            } else {
                items(state.insights, key = { it.id }) { insight ->
                    ClasCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = insight.tagAr,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            PhaseBadgePill(label = insight.metricBadgeAr)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = insight.titleAr,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = insight.bodyAr,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            item {
                WellnessDisclaimerBanner()
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
fun StatisticsScreen(
    state: ClasUiState,
    onBack: () -> Unit,
    onOpenLog: () -> Unit,
) {
    val ext = ClasTheme.extendedColors
    val history = state.summary.cycleHistory
    var showExportDialog by remember { mutableStateOf(false) }

    val symptomCounts = remember(state.logs) {
        state.logs.values
            .flatMap { it.symptoms }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .take(5)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ext.heroBrush),
    ) {
        ClasScreenTopBar(
            title = "الإحصاءات والتقارير",
            subtitle = "رسوم بيانية توضح اتجاهات دورتكِ ورفاهيتكِ",
            onBack = onBack,
            actions = {
                IconButton(
                    onClick = { showExportDialog = true },
                    modifier = Modifier.testTag("stats_export_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = "معاينة التقرير",
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            },
        )

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (state.logs.isEmpty()) {
                item {
                    ClasEmptyStateCard(
                        icon = Icons.Outlined.Analytics,
                        title = "لا توجد بيانات لعرض الرسوم البيانية",
                        message = "أضيفي سجلات يومية أو استعيدي البيانات التجريبية من صفحة الخصوصية.",
                        actionLabel = "تسجيل اليوم",
                        onAction = onOpenLog,
                    )
                }
            } else {
                // Summary KPI Row
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ClasCard(modifier = Modifier.weight(1f), padding = PaddingValues(14.dp)) {
                            Text("متوسط الدورة", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("${state.summary.averageCycleLength} يوماً", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
                        }
                        ClasCard(modifier = Modifier.weight(1f), padding = PaddingValues(14.dp)) {
                            Text("متوسط الحيض", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("${state.summary.averagePeriodLength} أيام", style = MaterialTheme.typography.headlineSmall, color = ext.period)
                        }
                    }
                }

                // Cycle Length Bar Chart
                item {
                    ClasCard {
                        Text(
                            text = "طول الدورات السابقة (أيام)",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        val barColor = MaterialTheme.colorScheme.primary
                        val track = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        val barValues = history.map { it.cycleLength }
                        val maxVal = (barValues.maxOrNull() ?: 32).coerceAtLeast(32)

                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                        ) {
                            val count = barValues.size.coerceAtLeast(1)
                            val slotWidth = size.width / count
                            val barWidth = (slotWidth * 0.45f).coerceAtMost(36.dp.toPx())
                            barValues.forEachIndexed { idx, value ->
                                val x = slotWidth * idx + (slotWidth - barWidth) / 2f
                                val h = (value.toFloat() / maxVal.toFloat()) * (size.height - 16.dp.toPx())
                                drawRoundRect(
                                    color = track,
                                    topLeft = Offset(x, 0f),
                                    size = Size(barWidth, size.height),
                                    cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
                                )
                                drawRoundRect(
                                    color = barColor,
                                    topLeft = Offset(x, size.height - h),
                                    size = Size(barWidth, h),
                                    cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                            history.forEach { rec ->
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("${rec.cycleLength}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    Text(rec.startDate.arabicMonthName().take(5), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }

                // Sleep Trend Line Chart (last 7 days)
                item {
                    val series = state.recentSleepSeries
                    ClasCard {
                        Text(
                            text = "ساعات النوم (آخر 7 أيام)",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        val lineColor = ext.sleep
                        val fillTop = ext.sleep.copy(alpha = 0.25f)
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                        ) {
                            val maxH = 10f
                            val stepX = if (series.size > 1) size.width / (series.size - 1) else size.width
                            val points = series.mapIndexed { i, (_, hrs) ->
                                val y = size.height - ((hrs.coerceIn(0f, maxH) / maxH) * (size.height - 14.dp.toPx()))
                                Offset(i * stepX, y)
                            }
                            if (points.size >= 2) {
                                val path = Path().apply {
                                    moveTo(points.first().x, points.first().y)
                                    for (i in 1 until points.size) lineTo(points[i].x, points[i].y)
                                }
                                val areaPath = Path().apply {
                                    addPath(path)
                                    lineTo(points.last().x, size.height)
                                    lineTo(points.first().x, size.height)
                                    close()
                                }
                                drawPath(
                                    path = areaPath,
                                    brush = Brush.verticalGradient(listOf(fillTop, Color.Transparent)),
                                )
                                drawPath(
                                    path = path,
                                    color = lineColor,
                                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
                                )
                            }
                            points.forEach { pt ->
                                drawCircle(color = lineColor, radius = 4.5.dp.toPx(), center = pt)
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            series.forEach { (dayLabel, hrs) ->
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(if (hrs > 0f) "${(hrs * 10).roundToInt() / 10f}" else "-", style = MaterialTheme.typography.labelSmall, color = ext.sleep)
                                    Text(dayLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }

                // Symptom Frequency
                if (symptomCounts.isNotEmpty()) {
                    item {
                        ClasCard {
                            Text(
                                text = "الأعراض الأكثر تسجيلاً",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            val maxCount = symptomCounts.first().value.coerceAtLeast(1)
                            symptomCounts.forEach { (sym, count) ->
                                Column(modifier = Modifier.padding(vertical = 5.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(sym.labelAr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                                        Text("$count مرات", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    LinearProgressIndicator(
                                        progress = { count.toFloat() / maxCount.toFloat() },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(7.dp)
                                            .clip(RoundedCornerShape(50)),
                                        color = MaterialTheme.colorScheme.primary,
                                        trackColor = MaterialTheme.colorScheme.primaryContainer,
                                        strokeCap = StrokeCap.Round,
                                    )
                                }
                            }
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

    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text("ملخص التقرير التجريبي") },
            text = {
                Text(
                    "متوسط الدورة: ${state.summary.averageCycleLength} يوماً\n" +
                        "متوسط الحيض: ${state.summary.averagePeriodLength} أيام\n" +
                        "إجمالي الأيام المسجلة: ${state.logs.size}\n\n" +
                        "هذه معاينة محلية للعرض فقط ولا تحتوي على بيانات طبية حقيقية."
                )
            },
            confirmButton = {
                TextButton(onClick = { showExportDialog = false }) { Text("حسناً") }
            },
        )
    }
}

@Composable
fun PregnancyScreen(
    state: ClasUiState,
    onAdjustWeek: (Int) -> Unit,
    onToggleMilestone: (String) -> Unit,
    onSwitchBackToCycle: () -> Unit,
    onBack: () -> Unit,
) {
    val ext = ClasTheme.extendedColors
    val info = state.pregnancyInfo

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ext.heroBrush),
    ) {
        ClasScreenTopBar(
            title = "وضع متابعة الحمل",
            subtitle = info.trimesterAr,
            onBack = onBack,
        )
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            item {
                CycleProgressRing(progress = info.week / 40f, isPregnancyStyle = true) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Image(
                            painter = painterResource(id = R.drawable.img_pregnancy_bloom),
                            contentDescription = stringResource(R.string.cd_pregnancy_bloom),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape),
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "الأسبوع ${info.week}",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = info.sizeComparisonAr,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }

            // Week Stepper
            item {
                ClasCard(padding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = { onAdjustWeek(info.week - 1) },
                            modifier = Modifier.testTag("preg_week_minus"),
                        ) {
                            Icon(Icons.Rounded.Remove, contentDescription = "الأسبوع السابق")
                        }
                        Text(
                            text = "استعراض الأسبوع ${info.week} من 40",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        IconButton(
                            onClick = { onAdjustWeek(info.week + 1) },
                            modifier = Modifier.testTag("preg_week_plus"),
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "الأسبوع التالي")
                        }
                    }
                }
            }

            item {
                ClasCard {
                    Text(info.titleAr, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(info.summaryAr, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "نصيحة للعناية: ${info.selfCareTipAr}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }
            }

            item {
                ClasCard {
                    Text(
                        text = "قائمة العناية الأسبوعية",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    info.milestones.forEach { itemText ->
                        val checked = itemText in state.completedMilestones
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onToggleMilestone(itemText) }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { onToggleMilestone(itemText) },
                                colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary),
                            )
                            Text(
                                text = itemText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }

            item {
                TextButton(
                    onClick = onSwitchBackToCycle,
                    modifier = Modifier.testTag("preg_switch_back_cycle"),
                ) {
                    Text("العودة إلى وضع تتبع الدورة الشهرية", color = MaterialTheme.colorScheme.primary)
                }
                WellnessDisclaimerBanner()
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}
