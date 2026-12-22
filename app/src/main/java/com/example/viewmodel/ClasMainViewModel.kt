package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppPreferences
import com.example.data.ArticleCategory
import com.example.data.CalendarLayer
import com.example.data.CycleSummary
import com.example.data.DailyLog
import com.example.data.FlowLevel
import com.example.data.HealthArticle
import com.example.data.HealthInsight
import com.example.data.PreferencesRepository
import com.example.data.PregnancyWeekInfo
import com.example.data.SeededCycleRepository
import com.example.data.SimpleDate
import com.example.data.SubscriptionPlan
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ClasUiState(
    val today: SimpleDate = SimpleDate.today(),
    val selectedDate: SimpleDate = SimpleDate.today(),
    val visibleMonthYear: Pair<Int, Int> = SimpleDate.today().let { it.year to it.month },
    val activeLayers: Set<CalendarLayer> = CalendarLayer.entries.toSet(),
    val logs: Map<SimpleDate, DailyLog> = emptyMap(),
    val summary: CycleSummary,
    val insights: List<HealthInsight> = emptyList(),
    val isRefreshingInsights: Boolean = false,
    val insightsError: String? = null,
    val isSavingLog: Boolean = false,
    val articles: List<HealthArticle> = emptyList(),
    val selectedArticleCategory: ArticleCategory = ArticleCategory.ALL,
    val preferences: AppPreferences = AppPreferences(),
    val pregnancyInfo: PregnancyWeekInfo,
    val completedMilestones: Set<String> = emptySet(),
) {
    val selectedDayLog: DailyLog
        get() = logs[selectedDate] ?: DailyLog(date = selectedDate)

    val filteredArticles: List<HealthArticle>
        get() = if (selectedArticleCategory == ArticleCategory.ALL) {
            articles
        } else {
            articles.filter { it.category == selectedArticleCategory }
        }

    val recentSleepSeries: List<Pair<String, Float>>
        get() = (6 downTo 0).map { offset ->
            val d = today.plusDays(-offset)
            val hrs = logs[d]?.sleepHours ?: 0f
            d.arabicWeekdayShort() to hrs
        }

    val recentEnergySeries: List<Pair<String, Float>>
        get() = (6 downTo 0).map { offset ->
            val d = today.plusDays(-offset)
            val eng = (logs[d]?.energyLevel ?: 0).toFloat()
            d.arabicWeekdayShort() to eng
        }
}

class ClasMainViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = SeededCycleRepository()
    private val prefsRepo = PreferencesRepository(application.applicationContext)

    private val today = SimpleDate.today()
    private val _selectedDate = MutableStateFlow(today)
    private val _visibleMonthYear = MutableStateFlow(today.year to today.month)
    private val _activeLayers = MutableStateFlow(CalendarLayer.entries.toSet())
    private val _logs = MutableStateFlow(repo.buildInitialLogs())
    private val _articles = MutableStateFlow(repo.buildArticles())
    private val _selectedCategory = MutableStateFlow(ArticleCategory.ALL)
    private val _isSavingLog = MutableStateFlow(false)
    private val _isRefreshingInsights = MutableStateFlow(false)
    private val _insightsError = MutableStateFlow<String?>(null)
    private val _completedMilestones = MutableStateFlow(setOf("حجز أو مراجعة موعد المتابعة الدورية"))
    private val _preferences = MutableStateFlow(AppPreferences())

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    private val _activeRouteLogDate = MutableStateFlow(today)
    val logTargetDate: StateFlow<SimpleDate> = _activeRouteLogDate.asStateFlow()

    private val initialSummary = repo.computeSummary(_logs.value, today)

    val uiState: StateFlow<ClasUiState> = combine(
        combine(_selectedDate, _visibleMonthYear, _activeLayers, _logs) { sel, month, layers, logs ->
            Quad(sel, month, layers, logs)
        },
        combine(_articles, _selectedCategory, _isSavingLog, _isRefreshingInsights) { arts, cat, saving, refreshing ->
            Quad(arts, cat, saving, refreshing)
        },
        combine(_preferences, _insightsError, _completedMilestones) { prefs, err, done ->
            Triple(prefs, err, done)
        },
    ) { first, second, third ->
        val summary = repo.computeSummary(first.fourth, today)
        val insights = repo.buildInsights(first.fourth, summary)
        ClasUiState(
            today = today,
            selectedDate = first.first,
            visibleMonthYear = first.second,
            activeLayers = first.third,
            logs = first.fourth,
            summary = summary,
            insights = insights,
            isRefreshingInsights = second.fourth,
            insightsError = third.second,
            isSavingLog = second.third,
            articles = second.first,
            selectedArticleCategory = second.second,
            preferences = third.first,
            pregnancyInfo = repo.pregnancyInfoForWeek(third.first.pregnancyWeek),
            completedMilestones = third.third,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = ClasUiState(
            today = today,
            selectedDate = today,
            visibleMonthYear = today.year to today.month,
            logs = _logs.value,
            summary = initialSummary,
            insights = repo.buildInsights(_logs.value, initialSummary),
            articles = _articles.value,
            pregnancyInfo = repo.pregnancyInfoForWeek(18),
        ),
    )

    init {
        viewModelScope.launch {
            prefsRepo.preferencesFlow.collect { prefs ->
                _preferences.value = prefs
            }
        }
    }

    fun selectDate(date: SimpleDate) {
        _selectedDate.value = date
        _visibleMonthYear.value = date.year to date.month
    }

    fun openLogForDate(date: SimpleDate) {
        _selectedDate.value = date
        _activeRouteLogDate.value = date
    }

    fun jumpToToday() {
        _selectedDate.value = today
        _visibleMonthYear.value = today.year to today.month
    }

    fun shiftVisibleMonth(delta: Int) {
        val (y, m) = _visibleMonthYear.value
        _visibleMonthYear.value = SimpleDate.monthOffset(y, m, delta)
    }

    fun toggleCalendarLayer(layer: CalendarLayer) {
        val current = _activeLayers.value
        _activeLayers.value = if (layer in current && current.size > 1) {
            current - layer
        } else {
            current + layer
        }
    }

    fun saveDailyLog(log: DailyLog) {
        viewModelScope.launch {
            _isSavingLog.value = true
            delay(350L) // Brief subtle saving confirmation state
            val updated = _logs.value.toMutableMap()
            updated[log.date] = log
            _logs.value = updated
            _selectedDate.value = log.date
            _isSavingLog.value = false
            _snackbarEvents.tryEmit("تم حفظ سجل ${log.date.formatArabicShort()} بنجاح ✨")
        }
    }

    fun quickTogglePeriodToday() {
        val current = _logs.value[today] ?: DailyLog(date = today)
        val newFlow = if (current.flow == FlowLevel.NONE) FlowLevel.MEDIUM else FlowLevel.NONE
        val updated = _logs.value.toMutableMap()
        updated[today] = current.copy(flow = newFlow)
        _logs.value = updated
        val msg = if (newFlow != FlowLevel.NONE) {
            "تم تسجيل بداية الدورة لهذا اليوم"
        } else {
            "تمت إزالة تسجيل الدورة لهذا اليوم"
        }
        _snackbarEvents.tryEmit(msg)
    }

    fun deleteLogForDate(date: SimpleDate) {
        val updated = _logs.value.toMutableMap()
        updated.remove(date)
        _logs.value = updated
        _snackbarEvents.tryEmit("تم مسح سجل ${date.formatArabicShort()}")
    }

    fun selectArticleCategory(category: ArticleCategory) {
        _selectedCategory.value = category
    }

    fun toggleBookmark(articleId: String) {
        _articles.value = _articles.value.map { art ->
            if (art.id == articleId) art.copy(isBookmarked = !art.isBookmarked) else art
        }
    }

    fun refreshInsights(simulateTransientError: Boolean = false) {
        viewModelScope.launch {
            _isRefreshingInsights.value = true
            _insightsError.value = null
            delay(700L)
            _isRefreshingInsights.value = false
            if (simulateTransientError) {
                _insightsError.value = "تعذّر تحديث الملخص مؤقتاً. يرجى المحاولة مرة أخرى."
            } else {
                _snackbarEvents.tryEmit("تم تحديث الرؤى الذكية بنجاح")
            }
        }
    }

    fun toggleDarkTheme(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setDarkTheme(enabled)
        }
    }

    fun togglePregnancyMode(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setPregnancyMode(enabled)
            _snackbarEvents.tryEmit(
                if (enabled) "تم تفعيل وضع متابعة الحمل" else "تمت العودة إلى وضع تتبع الدورة"
            )
        }
    }

    fun adjustPregnancyWeek(week: Int) {
        viewModelScope.launch {
            prefsRepo.setPregnancyWeek(week)
        }
    }

    fun toggleMilestone(text: String) {
        val current = _completedMilestones.value
        _completedMilestones.value = if (text in current) current - text else current + text
    }

    fun toggleReminders(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setRemindersEnabled(enabled)
        }
    }

    fun selectSubscriptionPlan(plan: SubscriptionPlan) {
        viewModelScope.launch {
            prefsRepo.setSelectedPlan(plan)
            _snackbarEvents.tryEmit("تم اختيار باقة ${plan.labelAr} (معاينة تجريبية)")
        }
    }

    fun clearAllDemoData() {
        _logs.value = emptyMap()
        _snackbarEvents.tryEmit("تم مسح جميع السجلات التجريبية المحلية")
    }

    fun resetSampleData() {
        _logs.value = repo.buildInitialLogs()
        _selectedDate.value = today
        _visibleMonthYear.value = today.year to today.month
        _insightsError.value = null
        _snackbarEvents.tryEmit("تمت استعادة البيانات التجريبية بنجاح")
    }

    private data class Quad<A, B, C, D>(
        val first: A,
        val second: B,
        val third: C,
        val fourth: D,
    )
}
