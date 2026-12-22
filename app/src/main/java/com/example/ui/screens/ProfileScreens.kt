package com.example.ui.screens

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
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChildFriendly
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.SubscriptionPlan
import com.example.ui.components.ClasCard
import com.example.ui.components.ClasPrimaryButton
import com.example.ui.components.ClasScreenTopBar
import com.example.ui.components.PhaseBadgePill
import com.example.ui.components.WellnessDisclaimerBanner
import com.example.ui.theme.ClasTheme
import com.example.viewmodel.ClasUiState

@Composable
fun ProfileScreen(
    state: ClasUiState,
    onToggleDarkTheme: (Boolean) -> Unit,
    onTogglePregnancyMode: (Boolean) -> Unit,
    onOpenStats: () -> Unit,
    onOpenInsights: () -> Unit,
    onOpenFertility: () -> Unit,
    onOpenPregnancy: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenSubscription: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = ClasTheme.extendedColors
    val prefs = state.preferences

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ext.heroBrush),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Text(
                text = "حسابي",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }

        // User Profile Identity Card
        item {
            ClasCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.img_profile_avatar),
                        contentDescription = stringResource(R.string.cd_profile_avatar),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape),
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ليان المنصور",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "حساب تجريبي محلي • بدون مزامنة سحابية",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        PhaseBadgePill(label = prefs.selectedPlan.labelAr)
                    }
                }
            }
        }

        // Quick Preferences Card
        item {
            ClasCard(padding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)) {
                SwitchRow(
                    icon = Icons.Outlined.DarkMode,
                    title = "المظهر الداكن الوردي",
                    subtitle = "تبديل بين الثيم الفاتح والداكن",
                    checked = prefs.isDarkTheme,
                    onCheckedChange = onToggleDarkTheme,
                    testTag = "profile_dark_theme_switch",
                )
                HorizontalDivider(color = ext.softDivider)
                SwitchRow(
                    icon = Icons.Rounded.ChildFriendly,
                    title = "وضع متابعة الحمل",
                    subtitle = "استبدال واجهة الدورة برحلة الأسبوع",
                    checked = prefs.isPregnancyMode,
                    onCheckedChange = onTogglePregnancyMode,
                    testTag = "profile_pregnancy_switch",
                )
            }
        }

        // Wellness Sections Menu
        item {
            ClasCard(padding = PaddingValues(vertical = 6.dp)) {
                MenuRow(Icons.Rounded.BarChart, "الإحصاءات والتقارير", "الرسوم البيانية وتحليل الدورات", onOpenStats, "menu_stats")
                HorizontalDivider(color = ext.softDivider, modifier = Modifier.padding(horizontal = 16.dp))
                MenuRow(Icons.Rounded.Insights, "الرؤى الصحية", "ملخصات أنماط النوم والطاقة", onOpenInsights, "menu_insights")
                HorizontalDivider(color = ext.softDivider, modifier = Modifier.padding(horizontal = 16.dp))
                MenuRow(Icons.Rounded.Favorite, "الخصوبة والإباضة", "توقعات نافذة الخصوبة التوعوية", onOpenFertility, "menu_fertility")
                HorizontalDivider(color = ext.softDivider, modifier = Modifier.padding(horizontal = 16.dp))
                MenuRow(Icons.Rounded.ChildFriendly, "تفاصيل متابعة الحمل", "الأسبوع ${prefs.pregnancyWeek} من 40", onOpenPregnancy, "menu_pregnancy")
            }
        }

        // Privacy & Subscription Menu
        item {
            ClasCard(padding = PaddingValues(vertical = 6.dp)) {
                MenuRow(Icons.Rounded.Shield, "الخصوصية وإدارة البيانات", "تحكمي بسجلاتكِ التجريبية المحلية", onOpenPrivacy, "menu_privacy")
                HorizontalDivider(color = ext.softDivider, modifier = Modifier.padding(horizontal = 16.dp))
                MenuRow(Icons.Rounded.WorkspacePremium, "الاشتراك وباقات CLAS Plus", "استعراض الباقات (معاينة فقط)", onOpenSubscription, "menu_subscription")
            }
        }

        item {
            WellnessDisclaimerBanner(text = stringResource(R.string.synthetic_data_notice))
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
fun PrivacyScreen(
    state: ClasUiState,
    onToggleReminders: (Boolean) -> Unit,
    onClearAllDemoData: () -> Unit,
    onResetSampleData: () -> Unit,
    onBack: () -> Unit,
) {
    val ext = ClasTheme.extendedColors
    var confirmClear by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ext.heroBrush),
    ) {
        ClasScreenTopBar(
            title = "الخصوصية والبيانات",
            subtitle = "شفافية كاملة حول بياناتكِ المحلية",
            onBack = onBack,
        )
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                ClasCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.PrivacyTip, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("خصوصية تصميمية كاملة", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.synthetic_data_notice),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            item {
                ClasCard(padding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)) {
                    SwitchRow(
                        icon = Icons.Outlined.Notifications,
                        title = "تذكيرات لطيفة (معاينة)",
                        subtitle = "تفعيل واجهة التذكير اليومي داخل التطبيق",
                        checked = state.preferences.remindersEnabled,
                        onCheckedChange = onToggleReminders,
                        testTag = "privacy_reminders_switch",
                    )
                }
            }

            item {
                ClasCard {
                    Text("إدارة السجلات المحلية", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "عدد الأيام المسجلة حالياً: ${state.logs.size}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    ClasPrimaryButton(
                        text = "استعادة البيانات التجريبية",
                        icon = Icons.Outlined.Restore,
                        onClick = onResetSampleData,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "privacy_restore_data",
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { confirmClear = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("privacy_clear_data"),
                        shape = RoundedCornerShape(28.dp),
                        border = BorderStroke(1.dp, ext.error.copy(alpha = 0.5f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ext.error),
                    ) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("مسح جميع السجلات (تجربة الحالة الفارغة)")
                    }
                }
            }
        }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("مسح السجلات التجريبية؟") },
            text = { Text("سيؤدي ذلك إلى تفريغ السجلات محلياً ويمكنكِ استعادتها بنقرة واحدة في أي وقت.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmClear = false
                        onClearAllDemoData()
                    }
                ) { Text("مسح", color = ext.error) }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) { Text("إلغاء") }
            },
        )
    }
}

@Composable
fun SubscriptionScreen(
    state: ClasUiState,
    onSelectPlan: (SubscriptionPlan) -> Unit,
    onBack: () -> Unit,
) {
    val ext = ClasTheme.extendedColors
    val selected = state.preferences.selectedPlan

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ext.heroBrush),
    ) {
        ClasScreenTopBar(
            title = "باقات CLAS Plus",
            subtitle = "معاينة تصميمية فقط — لا يوجد أي دفع حقيقي",
            onBack = onBack,
        )
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                ClasCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f)) {
                    Text(
                        text = "اعتني بنفسكِ بوعي وهدوء ✨",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "تقارير أعمق للدورات، مقالات متخصصة، وتتبع أوسع للخصوبة والرفاهية اليومية.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
            }

            SubscriptionPlan.entries.forEach { plan ->
                val isSelected = selected == plan
                item {
                    ClasCard(
                        onClick = { onSelectPlan(plan) },
                        borderColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                        modifier = Modifier.testTag("plan_${plan.name.lowercase()}"),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = plan.labelAr,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    if (plan == SubscriptionPlan.ANNUAL) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        PhaseBadgePill(label = "الأكثر توفيراً")
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = plan.priceAr,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Text(
                                    text = plan.billingNoteAr,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "الباقة المختارة",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(26.dp),
                                )
                            }
                        }
                    }
                }
            }

            item {
                WellnessDisclaimerBanner(
                    text = "تنويه: شاشة الاشتراك للعرض التجريبي فقط ولا يتم تحصيل أي رسوم أو ربطها ببوابة دفع."
                )
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun SwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = MaterialTheme.colorScheme.primary,
            ),
            modifier = Modifier.testTag(testTag),
        )
    }
}

@Composable
private fun MenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
