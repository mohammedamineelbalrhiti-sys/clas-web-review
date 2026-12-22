package com.example.data

import java.util.Calendar
import kotlin.math.abs

/**
 * Lightweight API-24-safe calendar date (avoids java.time desugaring issues).
 */
data class SimpleDate(
    val year: Int,
    val month: Int, // 1..12
    val day: Int,   // 1..31
) : Comparable<SimpleDate> {

    override fun compareTo(other: SimpleDate): Int {
        if (year != other.year) return year.compareTo(other.year)
        if (month != other.month) return month.compareTo(other.month)
        return day.compareTo(other.day)
    }

    fun toCalendar(): Calendar = Calendar.getInstance().apply {
        clear()
        set(Calendar.YEAR, year)
        set(Calendar.MONTH, month - 1)
        set(Calendar.DAY_OF_MONTH, day)
        set(Calendar.HOUR_OF_DAY, 12)
    }

    fun plusDays(days: Int): SimpleDate {
        val cal = toCalendar()
        cal.add(Calendar.DAY_OF_MONTH, days)
        return SimpleDate(
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH) + 1,
            day = cal.get(Calendar.DAY_OF_MONTH),
        )
    }

    fun daysUntil(other: SimpleDate): Int {
        val diffMs = other.toCalendar().timeInMillis - this.toCalendar().timeInMillis
        return Math.round(diffMs / 86_400_000.0).toInt()
    }

    /** 0 = Saturday .. 6 = Friday (Arabic week ordering) */
    fun arabicWeekdayIndex(): Int {
        val calDow = toCalendar().get(Calendar.DAY_OF_WEEK) // Sun=1 .. Sat=7
        return when (calDow) {
            Calendar.SATURDAY -> 0
            Calendar.SUNDAY -> 1
            Calendar.MONDAY -> 2
            Calendar.TUESDAY -> 3
            Calendar.WEDNESDAY -> 4
            Calendar.THURSDAY -> 5
            else -> 6
        }
    }

    fun arabicWeekdayName(): String = ARABIC_WEEKDAYS[arabicWeekdayIndex()]
    fun arabicWeekdayShort(): String = ARABIC_WEEKDAYS_SHORT[arabicWeekdayIndex()]
    fun arabicMonthName(): String = ARABIC_MONTHS[(month - 1).coerceIn(0, 11)]

    fun formatArabicShort(): String = "$day ${arabicMonthName()}"
    fun formatArabicFull(): String = "${arabicWeekdayName()}، $day ${arabicMonthName()} $year"
    fun key(): String = "$year-${month.toString().padStart(2, '0')}-${day.toString().padStart(2, '0')}"

    companion object {
        val ARABIC_MONTHS = listOf(
            "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
            "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
        )
        val ARABIC_WEEKDAYS = listOf(
            "السبت", "الأحد", "الاثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة"
        )
        val ARABIC_WEEKDAYS_SHORT = listOf(
            "س", "ح", "ن", "ث", "ر", "خ", "ج"
        )

        fun today(): SimpleDate {
            val cal = Calendar.getInstance()
            return SimpleDate(
                year = cal.get(Calendar.YEAR),
                month = cal.get(Calendar.MONTH) + 1,
                day = cal.get(Calendar.DAY_OF_MONTH),
            )
        }

        fun daysInMonth(year: Int, month: Int): Int {
            val cal = Calendar.getInstance()
            cal.clear()
            cal.set(Calendar.YEAR, year)
            cal.set(Calendar.MONTH, month - 1)
            cal.set(Calendar.DAY_OF_MONTH, 1)
            return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        }

        fun monthOffset(baseYear: Int, baseMonth: Int, deltaMonths: Int): Pair<Int, Int> {
            val cal = Calendar.getInstance()
            cal.clear()
            cal.set(Calendar.YEAR, baseYear)
            cal.set(Calendar.MONTH, baseMonth - 1)
            cal.set(Calendar.DAY_OF_MONTH, 1)
            cal.add(Calendar.MONTH, deltaMonths)
            return (cal.get(Calendar.YEAR) to (cal.get(Calendar.MONTH) + 1))
        }
    }
}

enum class FlowLevel(val labelAr: String, val score: Int) {
    NONE("بدون", 0),
    SPOTTING("تبقيع خفيف", 1),
    LIGHT("خفيف", 2),
    MEDIUM("متوسط", 3),
    HEAVY("غزير", 4),
}

enum class CyclePhase(
    val titleAr: String,
    val subtitleAr: String,
    val tipAr: String,
) {
    MENSTRUAL(
        titleAr = "المرحلة الحيضية",
        subtitleAr = "وقت للراحة والدفء والعناية اللطيفة",
        tipAr = "احرصي على شرب مشروبات دافئة وأخذ قسط إضافي من النوم المريح.",
    ),
    FOLLICULAR(
        titleAr = "المرحلة الجريبية",
        subtitleAr = "طاقتكِ تتجدد وصفاؤكِ الذهني يرتفع",
        tipAr = "وقت مثالي للبدايات الجديدة والتمارين الخفيفة إلى المتوسطة.",
    ),
    FERTILE(
        titleAr = "نافذة الخصوبة",
        subtitleAr = "ذروة الحيوية والإشراقة الطبيعية",
        tipAr = "حافظي على ترطيب جسمكِ وراقبي إشارات جسمكِ اليومية بهدوء.",
    ),
    OVULATION(
        titleAr = "يوم الإباضة المتوقع",
        subtitleAr = "تقدير توعوي بناءً على متوسط دورتكِ",
        tipAr = "قد تلاحظين ارتفاعاً في الطاقة والثقة. تذكّري أن الموعد تقديري.",
    ),
    LUTEAL(
        titleAr = "المرحلة الأصفريّة",
        subtitleAr = "وقت الهدوء والتوازن واللطف مع الذات",
        tipAr = "قلّلي الكافيين مساءً وأضيفي أطعمة غنية بالمغنيسيوم والنوم العميق.",
    ),
}

enum class SymptomOption(val id: String, val labelAr: String) {
    CRAMPS("cramps", "تقلّصات"),
    HEADACHE("headache", "صداع"),
    BLOATING("bloating", "انتفاخ"),
    FATIGUE("fatigue", "إرهاق"),
    BACKACHE("backache", "ألم أسفل الظهر"),
    TENDER_BREASTS("tender", "حساسية الصدر"),
    ACNE("acne", "بثور خفيفة"),
    CRAVINGS("cravings", "رغبة بحلويات"),
    INSOMNIA("insomnia", "أرق"),
    NAUSEA("nausea", "غثيان خفيف"),
}

enum class MoodOption(val id: String, val labelAr: String) {
    CALM("calm", "هادئة"),
    HAPPY("happy", "مشرقة"),
    ENERGETIC("energetic", "نشيطة"),
    SENSITIVE("sensitive", "حساسة"),
    ANXIOUS("anxious", "متوترة"),
    TIRED("tired", "متعبة"),
    FOCUSED("focused", "مركّزة"),
    GRATEFUL("grateful", "ممتنّة"),
}

enum class CalendarLayer(val labelAr: String) {
    PERIODS("الدورة"),
    FERTILE("الخصوبة"),
    SYMPTOMS("الأعراض"),
}

data class DailyLog(
    val date: SimpleDate,
    val flow: FlowLevel = FlowLevel.NONE,
    val symptoms: Set<SymptomOption> = emptySet(),
    val moods: Set<MoodOption> = emptySet(),
    val energyLevel: Int = 3, // 1..5
    val sleepHours: Float = 7.5f,
    val sleepQuality: Int = 4, // 1..5
    val waterCups: Int = 6,
    val note: String = "",
) {
    val hasContent: Boolean
        get() = flow != FlowLevel.NONE || symptoms.isNotEmpty() || moods.isNotEmpty() || note.isNotBlank()
}

data class CycleRecord(
    val startDate: SimpleDate,
    val periodLength: Int,
    val cycleLength: Int,
) {
    val endDate: SimpleDate
        get() = startDate.plusDays((periodLength - 1).coerceAtLeast(0))
}

data class CycleSummary(
    val currentDay: Int,
    val averageCycleLength: Int,
    val averagePeriodLength: Int,
    val daysUntilNextPeriod: Int,
    val nextPeriodDate: SimpleDate,
    val fertileStart: SimpleDate,
    val fertileEnd: SimpleDate,
    val ovulationDate: SimpleDate,
    val currentPhase: CyclePhase,
    val phaseProgress: Float, // 0f..1f across cycle
    val periodDates: Set<SimpleDate>,
    val predictedPeriodDates: Set<SimpleDate>,
    val fertileDates: Set<SimpleDate>,
    val ovulationDates: Set<SimpleDate>,
    val cycleHistory: List<CycleRecord>,
    val lastPeriodStart: SimpleDate,
) {
    fun phaseForDate(date: SimpleDate): CyclePhase {
        if (date in periodDates || date in predictedPeriodDates) return CyclePhase.MENSTRUAL
        if (date in ovulationDates) return CyclePhase.OVULATION
        if (date in fertileDates) return CyclePhase.FERTILE
        val dayInCycle = abs(lastPeriodStart.daysUntil(date)) % averageCycleLength + 1
        return if (dayInCycle < 14) CyclePhase.FOLLICULAR else CyclePhase.LUTEAL
    }

    val fertilityLevelLabelAr: String
        get() = when (currentPhase) {
            CyclePhase.OVULATION -> "مرتفعة جداً (تقديرياً)"
            CyclePhase.FERTILE -> "مرتفعة (تقديرياً)"
            CyclePhase.FOLLICULAR -> "متوسطة"
            CyclePhase.LUTEAL, CyclePhase.MENSTRUAL -> "منخفضة"
        }
}

data class PregnancyWeekInfo(
    val week: Int,
    val trimesterAr: String,
    val sizeComparisonAr: String,
    val lengthCmAr: String,
    val titleAr: String,
    val summaryAr: String,
    val selfCareTipAr: String,
    val milestones: List<String>,
)

enum class ArticleCategory(val labelAr: String) {
    ALL("الكل"),
    CYCLE("علوم الدورة"),
    NUTRITION("التغذية"),
    SLEEP("النوم والراحة"),
    FERTILITY("الخصوبة"),
    PREGNANCY("الحمل"),
    MINDFULNESS("الهدوء النفسي"),
}

data class HealthArticle(
    val id: String,
    val titleAr: String,
    val summaryAr: String,
    val category: ArticleCategory,
    val readMinutes: Int,
    val isHero: Boolean = false,
    val useAlternateArt: Boolean = false,
    val sections: List<Pair<String, String>>,
    val isBookmarked: Boolean = false,
)

data class HealthInsight(
    val id: String,
    val tagAr: String,
    val titleAr: String,
    val bodyAr: String,
    val metricBadgeAr: String,
)

enum class SubscriptionPlan(val labelAr: String, val priceAr: String, val billingNoteAr: String) {
    FREE("الأساسية", "مجاناً", "التتبع اليومي والتقويم والملخصات الأساسية"),
    MONTHLY("CLAS Plus الشهري", "29 ر.س / شهرياً", "مرن ويمكن الإلغاء في أي وقت (معاينة فقط)"),
    ANNUAL("CLAS Plus السنوي", "199 ر.س / سنوياً", "توفير 42% مع تقارير شاملة (معاينة فقط)"),
}

data class AppPreferences(
    val isDarkTheme: Boolean = false,
    val isPregnancyMode: Boolean = false,
    val pregnancyWeek: Int = 18,
    val remindersEnabled: Boolean = true,
    val selectedPlan: SubscriptionPlan = SubscriptionPlan.ANNUAL,
)
