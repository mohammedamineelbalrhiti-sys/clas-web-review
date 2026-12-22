package com.example.data

import kotlin.math.roundToInt

class SeededCycleRepository {

    private val today: SimpleDate = SimpleDate.today()

    fun buildInitialLogs(): Map<SimpleDate, DailyLog> {
        val logs = mutableMapOf<SimpleDate, DailyLog>()
        // Seed 6 realistic cycles ending 10 days ago (so today is Cycle Day 11 — Follicular approaching fertile window!)
        val cycleLengths = listOf(28, 29, 27, 28, 30, 28)
        var cursor = today.plusDays(-10)
        val starts = mutableListOf(cursor)
        for (len in cycleLengths.reversed()) {
            cursor = cursor.plusDays(-len)
            starts.add(cursor)
        }

        starts.forEachIndexed { idx, start ->
            val periodLen = if (idx % 2 == 0) 5 else 4
            for (d in 0 until periodLen) {
                val date = start.plusDays(d)
                val flow = when (d) {
                    0 -> FlowLevel.MEDIUM
                    1 -> FlowLevel.HEAVY
                    2 -> FlowLevel.MEDIUM
                    3 -> FlowLevel.LIGHT
                    else -> FlowLevel.SPOTTING
                }
                val symptoms = when (d) {
                    0 -> setOf(SymptomOption.CRAMPS, SymptomOption.FATIGUE)
                    1 -> setOf(SymptomOption.CRAMPS, SymptomOption.BACKACHE, SymptomOption.BLOATING)
                    2 -> setOf(SymptomOption.HEADACHE)
                    else -> emptySet()
                }
                val moods = when (d) {
                    0, 1 -> setOf(MoodOption.TIRED, MoodOption.SENSITIVE)
                    else -> setOf(MoodOption.CALM)
                }
                logs[date] = DailyLog(
                    date = date,
                    flow = flow,
                    symptoms = symptoms,
                    moods = moods,
                    energyLevel = if (d <= 1) 2 else 3,
                    sleepHours = if (d <= 1) 6.5f else 7.5f,
                    sleepQuality = if (d <= 1) 3 else 4,
                    waterCups = if (d <= 1) 5 else 7,
                    note = if (idx == 0 && d == 0) "بدأت الدورة بهدوء هذا الشهر، مشروب البابونج ساعدني كثيراً." else "",
                )
            }
        }

        // Seed recent daily wellness logs leading up to today
        val recentDays = listOf(
            -5 to DailyLog(
                date = today.plusDays(-5),
                moods = setOf(MoodOption.CALM, MoodOption.GRATEFUL),
                energyLevel = 3,
                sleepHours = 7.5f,
                sleepQuality = 4,
                waterCups = 7,
                note = "مشي هادئ لمدة 25 دقيقة في المساء.",
            ),
            -4 to DailyLog(
                date = today.plusDays(-4),
                moods = setOf(MoodOption.HAPPY, MoodOption.FOCUSED),
                energyLevel = 4,
                sleepHours = 8.0f,
                sleepQuality = 5,
                waterCups = 8,
            ),
            -3 to DailyLog(
                date = today.plusDays(-3),
                symptoms = setOf(SymptomOption.HEADACHE),
                moods = setOf(MoodOption.FOCUSED),
                energyLevel = 4,
                sleepHours = 7.0f,
                sleepQuality = 4,
                waterCups = 6,
            ),
            -2 to DailyLog(
                date = today.plusDays(-2),
                moods = setOf(MoodOption.ENERGETIC, MoodOption.HAPPY),
                energyLevel = 5,
                sleepHours = 8.2f,
                sleepQuality = 5,
                waterCups = 9,
                note = "نوم ممتاز وطاقة رائعة طوال اليوم.",
            ),
            -1 to DailyLog(
                date = today.plusDays(-1),
                moods = setOf(MoodOption.CALM, MoodOption.HAPPY),
                energyLevel = 4,
                sleepHours = 7.8f,
                sleepQuality = 4,
                waterCups = 8,
            ),
            0 to DailyLog(
                date = today,
                moods = setOf(MoodOption.CALM, MoodOption.ENERGETIC),
                energyLevel = 4,
                sleepHours = 7.8f,
                sleepQuality = 4,
                waterCups = 7,
                note = "شعور متوازن وصباح مشرق.",
            ),
        )
        recentDays.forEach { (_, log) ->
            logs[log.date] = log
        }

        // Seed a couple of pre-period luteal symptom logs from previous cycle
        val lastLuteal = today.plusDays(-14)
        logs[lastLuteal] = DailyLog(
            date = lastLuteal,
            symptoms = setOf(SymptomOption.BLOATING, SymptomOption.CRAVINGS, SymptomOption.FATIGUE),
            moods = setOf(MoodOption.SENSITIVE, MoodOption.TIRED),
            energyLevel = 2,
            sleepHours = 6.2f,
            sleepQuality = 3,
            waterCups = 5,
        )
        val lastLuteal2 = today.plusDays(-12)
        logs[lastLuteal2] = DailyLog(
            date = lastLuteal2,
            symptoms = setOf(SymptomOption.INSOMNIA, SymptomOption.ACNE),
            moods = setOf(MoodOption.ANXIOUS),
            energyLevel = 2,
            sleepHours = 5.8f,
            sleepQuality = 2,
            waterCups = 6,
        )

        return logs
    }

    fun computeSummary(logs: Map<SimpleDate, DailyLog>, referenceToday: SimpleDate = today): CycleSummary {
        // Detect period start dates from logs with flow != NONE (contiguous groups separated by > 2 days)
        val flowDates = logs.values
            .filter { it.flow != FlowLevel.NONE }
            .map { it.date }
            .sorted()

        val periodStarts = mutableListOf<SimpleDate>()
        var prevDate: SimpleDate? = null
        val groupLengths = mutableListOf<Int>()
        var currentLen = 0

        for (d in flowDates) {
            if (prevDate == null || prevDate.daysUntil(d) > 3) {
                if (currentLen > 0) groupLengths.add(currentLen)
                periodStarts.add(d)
                currentLen = 1
            } else {
                currentLen += prevDate.daysUntil(d).coerceAtLeast(1)
            }
            prevDate = d
        }
        if (currentLen > 0) groupLengths.add(currentLen)

        val fallbackStart = referenceToday.plusDays(-10)
        val lastPeriodStart = periodStarts.lastOrNull() ?: fallbackStart

        val cycleLengths = mutableListOf<Int>()
        for (i in 1 until periodStarts.size) {
            val len = periodStarts[i - 1].daysUntil(periodStarts[i])
            if (len in 18..45) cycleLengths.add(len)
        }
        val avgCycle = if (cycleLengths.isNotEmpty()) cycleLengths.average().roundToInt() else 28
        val avgPeriod = if (groupLengths.isNotEmpty()) groupLengths.average().roundToInt().coerceIn(2, 8) else 5

        val history = periodStarts.takeLast(6).mapIndexed { idx, start ->
            val len = if (idx < periodStarts.takeLast(6).lastIndex) {
                val next = periodStarts.takeLast(6)[idx + 1]
                start.daysUntil(next).coerceIn(20, 42)
            } else {
                avgCycle
            }
            val pLen = groupLengths.takeLast(6).getOrNull(idx)?.coerceIn(2, 8) ?: avgPeriod
            CycleRecord(startDate = start, periodLength = pLen, cycleLength = len)
        }

        val currentDayRaw = lastPeriodStart.daysUntil(referenceToday) + 1
        val currentDay = if (currentDayRaw >= 1) currentDayRaw else 1

        var nextPeriodStart = lastPeriodStart.plusDays(avgCycle)
        while (nextPeriodStart <= referenceToday) {
            nextPeriodStart = nextPeriodStart.plusDays(avgCycle)
        }
        val daysUntilNext = referenceToday.daysUntil(nextPeriodStart).coerceAtLeast(0)

        val ovulationDate = nextPeriodStart.plusDays(-14)
        val fertileStart = ovulationDate.plusDays(-4)
        val fertileEnd = ovulationDate.plusDays(1)

        val periodDates = logs.values.filter { it.flow != FlowLevel.NONE }.map { it.date }.toSet()

        val predictedPeriodDates = mutableSetOf<SimpleDate>()
        val fertileDates = mutableSetOf<SimpleDate>()
        val ovulationDates = mutableSetOf<SimpleDate>()

        // Project 3 upcoming cycles for rich calendar exploration
        for (c in 0..2) {
            val pStart = lastPeriodStart.plusDays(avgCycle * (c + 1))
            for (d in 0 until avgPeriod) {
                predictedPeriodDates.add(pStart.plusDays(d))
            }
            val ov = pStart.plusDays(-14)
            ovulationDates.add(ov)
            for (d in -4..1) {
                fertileDates.add(ov.plusDays(d))
            }
        }
        // Also mark previous ovulation in current history window
        val currentOv = lastPeriodStart.plusDays(avgCycle - 14)
        ovulationDates.add(currentOv)
        for (d in -4..1) fertileDates.add(currentOv.plusDays(d))

        val currentPhase = when {
            referenceToday in periodDates -> CyclePhase.MENSTRUAL
            referenceToday == ovulationDate -> CyclePhase.OVULATION
            referenceToday in fertileStart..fertileEnd -> CyclePhase.FERTILE
            currentDay < (avgCycle - 14) -> CyclePhase.FOLLICULAR
            else -> CyclePhase.LUTEAL
        }

        val phaseProgress = ((currentDay - 1).toFloat() / avgCycle.toFloat()).coerceIn(0.03f, 1f)

        return CycleSummary(
            currentDay = currentDay,
            averageCycleLength = avgCycle,
            averagePeriodLength = avgPeriod,
            daysUntilNextPeriod = daysUntilNext,
            nextPeriodDate = nextPeriodStart,
            fertileStart = fertileStart,
            fertileEnd = fertileEnd,
            ovulationDate = ovulationDate,
            currentPhase = currentPhase,
            phaseProgress = phaseProgress,
            periodDates = periodDates,
            predictedPeriodDates = predictedPeriodDates,
            fertileDates = fertileDates,
            ovulationDates = ovulationDates,
            cycleHistory = history,
            lastPeriodStart = lastPeriodStart,
        )
    }

    fun buildInsights(logs: Map<SimpleDate, DailyLog>, summary: CycleSummary): List<HealthInsight> {
        if (logs.isEmpty()) return emptyList()
        val avgSleep = logs.values.map { it.sleepHours }.average().let { (it * 10).roundToInt() / 10f }
        val avgEnergy = logs.values.map { it.energyLevel }.average().let { (it * 10).roundToInt() / 10f }
        val topSymptom = logs.values
            .flatMap { it.symptoms }
            .groupingBy { it }
            .eachCount()
            .maxByOrNull { it.value }
            ?.key

        val list = mutableListOf(
            HealthInsight(
                id = "regularity",
                tagAr = "انتظام الدورة",
                titleAr = "إيقاع دورتكِ مستقر بشكل مطمئن",
                bodyAr = "تتراوح دوراتكِ التجريبية حول ${summary.averageCycleLength} يوماً بمتوسط ${summary.averagePeriodLength} أيام للحيض، ما يساعد على تحسين التقديرات التوعوية القادمة.",
                metricBadgeAr = "${summary.averageCycleLength} يوماً",
            ),
            HealthInsight(
                id = "sleep",
                tagAr = "نمط النوم",
                titleAr = "متوسط نومكِ في تحسن ملحوظ",
                bodyAr = "سجّلتِ متوسط $avgSleep ساعة نوم في الليلة. تميل جودة النوم للارتفاع خلال المرحلة الجريبية عندما تهدأ التقلّصات.",
                metricBadgeAr = "$avgSleep س",
            ),
            HealthInsight(
                id = "energy",
                tagAr = "الطاقة والمزاج",
                titleAr = "ذروة نشاطكِ تقترب خلال الأيام القادمة",
                bodyAr = "متوسط طاقتكِ المسجّل هو $avgEnergy من 5. يمكنكِ استغلال هذا الأسبوع للمهام الإبداعية أو المشي المنشّط.",
                metricBadgeAr = "$avgEnergy / 5",
            ),
        )
        if (topSymptom != null) {
            list.add(
                HealthInsight(
                    id = "symptom",
                    tagAr = "الأعراض المتكررة",
                    titleAr = "أكثر عرض سجّلته: ${topSymptom.labelAr}",
                    bodyAr = "تكرار تسجيل الأعراض يساعدكِ على ملاحظة الأنماط المرتبطة بكل مرحلة ومشاركتها مع طبيبتكِ عند الحاجة.",
                    metricBadgeAr = topSymptom.labelAr,
                )
            )
        }
        return list
    }

    fun buildArticles(): List<HealthArticle> = listOf(
        HealthArticle(
            id = "art_cycle_phases",
            titleAr = "دليلكِ الهادئ لفهم مراحل الدورة الشهرية الأربع",
            summaryAr = "تعرّفي على كيف تتغيّر طاقتكِ ومزاجكِ واحتياجات جسمكِ من اليوم الأول وحتى بداية الدورة الجديدة.",
            category = ArticleCategory.CYCLE,
            readMinutes = 4,
            isHero = true,
            sections = listOf(
                "ما هي مراحل الدورة؟" to "تمرّ الدورة الشهرية الطبيعية بأربع مراحل متناغمة: الحيضية، والجريبية، والإباضة، والأصفريّة. فهم كل مرحلة يمنحكِ مساحة أوسع للتعامل مع نفسكِ بلطف ووعي.",
                "المرحلة الجريبية: طاقة تتجدد" to "بعد انتهاء أيام الحيض، تبدأ الطاقة والتركيز في الارتفاع تدريجياً، وقد تجدين رغبة أكبر في التخطيط أو الحركة الخفيفة.",
                "متى تستشيرين المختصة؟" to "إذا لاحظتِ تغيّرات مفاجئة أو ألماً يعيق يومكِ، فتُعدّ استشارة طبيبة النساء الخيار الأمثل والأكثر أماناً.",
            ),
        ),
        HealthArticle(
            id = "art_sleep_luteal",
            titleAr = "طقوس نوم دافئة للأيام التي تسبق دورتكِ",
            summaryAr = "خطوات بسيطة لتهدئة التوتر الليلي وتحسين عمق النوم في المرحلة الأصفريّة.",
            category = ArticleCategory.SLEEP,
            readMinutes = 3,
            useAlternateArt = true,
            sections = listOf(
                "لماذا يتأثر النوم أحياناً؟" to "تغيّر حرارة الجسم وتقلّب المزاج الخفيف قبل الدورة قد يجعل الاستغراق في النوم أبطأ لبعض النساء.",
                "روتين مسائي لطيف" to "جرّبي إطفاء الشاشات الساطعة قبل النوم بنصف ساعة، مع كوب دافئ خالٍ من الكافيين وتنفس بطيء لخمس دقائق.",
            ),
        ),
        HealthArticle(
            id = "art_nutrition_balance",
            titleAr = "أطعمة وردية وغنية بالمغنيسيوم لتخفيف الإرهاق",
            summaryAr = "أفكار وجبات خفيفة ومتوازنة تدعم راحتكِ اليومية دون أنظمة غذائية قاسية.",
            category = ArticleCategory.NUTRITION,
            readMinutes = 5,
            useAlternateArt = false,
            sections = listOf(
                "الترطيب أولاً" to "شرب الماء بانتظام والمشروبات العشبية الدافئة قد يساعد على تخفيف الشعور بالانتفاخ خلال الأسبوع الأخير من الدورة.",
                "عناصر داعمة" to "المكسرات غير المملحة، والشوفان، والتوت، والخضروات الورقية تضيف توازناً لطيفاً لوجباتكِ اليومية.",
            ),
        ),
        HealthArticle(
            id = "art_fertility_basics",
            titleAr = "كيف تقرئين نافذة الخصوبة التقديرية بوعي؟",
            summaryAr = "معلومات توعوية حول فترة الخصوبة ولماذا تبقى التوقعات الرقمية إرشادية فقط.",
            category = ArticleCategory.FERTILITY,
            readMinutes = 4,
            useAlternateArt = true,
            sections = listOf(
                "طبيعة التقدير الرقمي" to "تعتمد تطبيقات التتبع على متوسطات الدورات السابقة، لكن موعد الإباضة قد يتأثر بالتوتر أو السفر أو تغيّر النوم.",
                "تذكير هام" to "هذا التطبيق لا يُستخدم وسيلةً لمنع الحمل أو بديلاً عن التقييم الطبي المتخصص.",
            ),
        ),
        HealthArticle(
            id = "art_pregnancy_calm",
            titleAr = "العناية بنفسكِ خلال الثلث الثاني من الحمل",
            summaryAr = "أفكار عملية للراحة الجسدية والمتابعة الهادئة مع الطبيب في مرحلة الازدهار.",
            category = ArticleCategory.PREGNANCY,
            readMinutes = 4,
            useAlternateArt = false,
            sections = listOf(
                "طاقة أكثر استقراراً" to "تشعر كثير من الأمهات بتحسن في النشاط وتراجع الغثيان الصباحي مع بداية الثلث الثاني.",
                "الاستماع لإشارات الجسم" to "احرصي على مواعيد المتابعة الدورية واستشيري طبيبكِ حول أي أعراض جديدة.",
            ),
        ),
        HealthArticle(
            id = "art_mindfulness",
            titleAr = "خمس دقائق من التنفس الهادئ لتصفية الذهن",
            summaryAr = "تمرين بسيط يساعد على خفض التوتر وتجديد حضوركِ الذهني في أي وقت من اليوم.",
            category = ArticleCategory.MINDFULNESS,
            readMinutes = 3,
            useAlternateArt = true,
            sections = listOf(
                "تقنية ٤-٤-٦" to "استنشقي ببطء لأربع ثوانٍ، احبسي أنفاسكِ برفق لأربع ثوانٍ، ثم أطلقي الزفير لست ثوانٍ مع إرخاء الكتفين.",
            ),
        ),
    )

    fun pregnancyInfoForWeek(week: Int): PregnancyWeekInfo {
        val w = week.coerceIn(4, 40)
        val trimester = when {
            w <= 13 -> "الثلث الأول"
            w <= 27 -> "الثلث الثاني"
            else -> "الثلث الثالث"
        }
        val sizePair = when {
            w <= 8 -> "توتة صغيرة" to "1.6 سم"
            w <= 12 -> "ليمونة خضراء" to "5.4 سم"
            w <= 16 -> "ثمرة أفوكادو" to "11.6 سم"
            w <= 20 -> "ثمرة مانجو" to "16.4 سم"
            w <= 24 -> "حبة رمان كبيرة" to "30 سم"
            w <= 28 -> "ثمرة جوز هند" to "37.6 سم"
            w <= 34 -> "ثمرة أناناس" to "45 سم"
            else -> "بطيخة ناعمة" to "50 سم"
        }
        return PregnancyWeekInfo(
            week = w,
            trimesterAr = trimester,
            sizeComparisonAr = sizePair.first,
            lengthCmAr = sizePair.second,
            titleAr = "الأسبوع $w من رحلة الحمل",
            summaryAr = "معلومات عامة وتوعوية مخصصة للأسبوع $w. ينمو طفلكِ بهدوء ويبلغ حجمه تقريباً حجم ${sizePair.first} (طول تقديري ${sizePair.second}).",
            selfCareTipAr = "خصّصي لحظات يومية للراحة وشرب الماء وتدوين أسئلتكِ لزيارة الطبيبة القادمة.",
            milestones = listOf(
                "حجز أو مراجعة موعد المتابعة الدورية",
                "تدوين مستوى النوم والراحة هذا الأسبوع",
                "شرب 8 أكواب ماء يومياً والانتباه للترطيب",
                "مشاركة أي أعراض جديدة مع طبيبتكِ المختصة",
            ),
        )
    }
}
