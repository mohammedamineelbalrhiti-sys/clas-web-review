import React, { useEffect, useMemo, useRef, useState } from 'react';
import {
  createEmptyLog,
  dateKey,
  formatArabicShort,
  monthOffset,
  subscriptionPlanInfo,
  todayDate,
  type AppPreferences,
  type AppRoute,
  type ArticleCategory,
  type CalendarLayer,
  type DailyLog,
  type SimpleDate,
  type SubscriptionPlan,
} from './data/models';
import {
  buildArticles,
  buildInitialLogs,
  buildInsights,
  computeSummary,
  pregnancyInfoForWeek,
} from './data/seededRepository';
import {
  loadStoredBookmarks,
  loadStoredLogs,
  loadStoredMilestones,
  loadStoredPreferences,
  saveStoredBookmarks,
  saveStoredLogs,
  saveStoredMilestones,
  saveStoredPreferences,
} from './data/storage';
import {
  BottomNavigationBar,
  MAIN_TABS,
  NavigationRailChrome,
} from './components/NavigationChrome';
import { TodayScreen } from './screens/TodayScreen';
import { CalendarScreen } from './screens/CalendarScreen';
import { LogScreen } from './screens/LogScreen';
import { ArticleDetailScreen, LearnScreen } from './screens/LearnScreen';
import { PrivacyScreen, ProfileScreen, SubscriptionScreen } from './screens/ProfileScreens';
import {
  FertilityScreen,
  InsightsScreen,
  PregnancyScreen,
  StatisticsScreen,
} from './screens/WellnessSubScreens';

export const App: React.FC = () => {
  const today = useMemo(() => todayDate(), []);
  const [routeStack, setRouteStack] = useState<AppRoute[]>(['today']);
  const [activeArticleId, setActiveArticleId] = useState<string>('art_cycle_phases');

  const [selectedDate, setSelectedDate] = useState<SimpleDate>(today);
  const [logTargetDate, setLogTargetDate] = useState<SimpleDate>(today);
  const [visibleMonthYear, setVisibleMonthYear] = useState({
    year: today.year,
    month: today.month,
  });
  const [activeLayers, setActiveLayers] = useState<CalendarLayer[]>([
    'PERIODS',
    'FERTILE',
    'SYMPTOMS',
  ]);
  const [selectedArticleCategory, setSelectedArticleCategory] = useState<ArticleCategory>('ALL');

  const [logs, setLogs] = useState<Record<string, DailyLog>>(() => loadStoredLogs());
  const [preferences, setPreferences] = useState<AppPreferences>(() => loadStoredPreferences());
  const [bookmarkedIds, setBookmarkedIds] = useState<string[]>(() => loadStoredBookmarks());
  const [completedMilestones, setCompletedMilestones] = useState<string[]>(() =>
    loadStoredMilestones()
  );

  const [isSavingLog, setIsSavingLog] = useState(false);
  const [isRefreshingInsights, setIsRefreshingInsights] = useState(false);
  const [insightsError, setInsightsError] = useState<string | null>(null);
  const [snackbar, setSnackbar] = useState<string | null>(null);
  const snackbarTimer = useRef<number | null>(null);

  const currentRoute = routeStack[routeStack.length - 1];
  const isTopLevelRoute = MAIN_TABS.some((t) => t.route === currentRoute);

  // Sync theme attribute on documentElement
  useEffect(() => {
    document.documentElement.setAttribute(
      'data-theme',
      preferences.isDarkTheme ? 'dark' : 'light'
    );
  }, [preferences.isDarkTheme]);

  // Persist local review prototype state in localStorage
  useEffect(() => saveStoredLogs(logs), [logs]);
  useEffect(() => saveStoredPreferences(preferences), [preferences]);
  useEffect(() => saveStoredBookmarks(bookmarkedIds), [bookmarkedIds]);
  useEffect(() => saveStoredMilestones(completedMilestones), [completedMilestones]);

  const showToast = (msg: string) => {
    setSnackbar(msg);
    if (snackbarTimer.current) window.clearTimeout(snackbarTimer.current);
    snackbarTimer.current = window.setTimeout(() => setSnackbar(null), 2600);
  };

  const navigateTab = (tab: AppRoute) => {
    setRouteStack([tab]);
    window.scrollTo({ top: 0, behavior: 'auto' });
  };

  const pushRoute = (route: AppRoute) => {
    setRouteStack((prev) => [...prev, route]);
    window.scrollTo({ top: 0, behavior: 'auto' });
  };

  const popRoute = () => {
    setRouteStack((prev) => (prev.length > 1 ? prev.slice(0, -1) : ['today']));
    window.scrollTo({ top: 0, behavior: 'auto' });
  };

  const summary = useMemo(() => computeSummary(logs, today), [logs, today]);
  const insights = useMemo(() => buildInsights(logs, summary), [logs, summary]);
  const articles = useMemo(
    () =>
      buildArticles().map((art) => ({
        ...art,
        isBookmarked: bookmarkedIds.includes(art.id),
      })),
    [bookmarkedIds]
  );
  const pregnancyInfo = useMemo(
    () => pregnancyInfoForWeek(preferences.pregnancyWeek),
    [preferences.pregnancyWeek]
  );
  const selectedDayLog = logs[dateKey(selectedDate)] ?? createEmptyLog(selectedDate);

  const handleSelectDate = (date: SimpleDate) => {
    setSelectedDate(date);
    setVisibleMonthYear({ year: date.year, month: date.month });
  };

  const handleOpenLog = (date: SimpleDate) => {
    setSelectedDate(date);
    setLogTargetDate(date);
    navigateTab('log');
  };

  const handleQuickTogglePeriodToday = () => {
    const k = dateKey(today);
    const current = logs[k] ?? createEmptyLog(today);
    const nextFlow = current.flow === 'NONE' ? 'MEDIUM' : 'NONE';
    setLogs((prev) => ({ ...prev, [k]: { ...current, flow: nextFlow } }));
    showToast(
      nextFlow !== 'NONE'
        ? 'تم تسجيل بداية الدورة لهذا اليوم'
        : 'تمت إزالة تسجيل الدورة لهذا اليوم'
    );
  };

  const handleSaveLog = (log: DailyLog) => {
    setIsSavingLog(true);
    window.setTimeout(() => {
      setLogs((prev) => ({ ...prev, [dateKey(log.date)]: log }));
      setSelectedDate(log.date);
      setIsSavingLog(false);
      showToast(`تم حفظ سجل ${formatArabicShort(log.date)} بنجاح ✨`);
    }, 350);
  };

  const handleDeleteLog = (date: SimpleDate) => {
    const k = dateKey(date);
    setLogs((prev) => {
      const next = { ...prev };
      delete next[k];
      return next;
    });
    showToast(`تم مسح سجل ${formatArabicShort(date)}`);
  };

  const handleToggleLayer = (layer: CalendarLayer) => {
    setActiveLayers((prev) => {
      if (prev.includes(layer)) {
        return prev.length > 1 ? prev.filter((l) => l !== layer) : prev;
      }
      return [...prev, layer];
    });
  };

  const handleToggleBookmark = (id: string) => {
    setBookmarkedIds((prev) =>
      prev.includes(id) ? prev.filter((b) => b !== id) : [...prev, id]
    );
  };

  const handleRefreshInsights = () => {
    setIsRefreshingInsights(true);
    setInsightsError(null);
    window.setTimeout(() => {
      setIsRefreshingInsights(false);
      showToast('تم تحديث الرؤى بنجاح');
    }, 700);
  };

  const handleToggleDarkTheme = (enabled: boolean) => {
    setPreferences((prev) => ({ ...prev, isDarkTheme: enabled }));
  };

  const handleTogglePregnancyMode = (enabled: boolean) => {
    setPreferences((prev) => ({ ...prev, isPregnancyMode: enabled }));
    showToast(enabled ? 'تم تفعيل وضع متابعة الحمل' : 'تمت العودة إلى وضع تتبع الدورة');
  };

  const handleSelectPlan = (plan: SubscriptionPlan) => {
    setPreferences((prev) => ({ ...prev, selectedPlan: plan }));
    showToast(`تم اختيار باقة ${subscriptionPlanInfo(plan).labelAr} (معاينة تجريبية)`);
  };

  const handleClearAllDemoData = () => {
    setLogs({});
    showToast('تم مسح جميع السجلات التجريبية المحلية');
  };

  const handleResetSampleData = () => {
    setLogs(buildInitialLogs(today));
    setSelectedDate(today);
    setVisibleMonthYear({ year: today.year, month: today.month });
    setInsightsError(null);
    showToast('تمت استعادة البيانات التجريبية بنجاح');
  };

  const activeArticle =
    articles.find((a) => a.id === activeArticleId) ?? articles[0];

  return (
    <div className="app-shell">
      {isTopLevelRoute && (
        <NavigationRailChrome currentRoute={currentRoute} onSelectTab={navigateTab} />
      )}

      <main className={`main-viewport ${isTopLevelRoute ? 'has-bottom-nav' : ''}`}>
        {/* Subtle Web Review Header Ribbon */}
        <div className="review-ribbon">
          <span>
            <strong>CLAS</strong> — نسخة ويب للمراجعة مطابقة لتطبيق أندرويد
          </span>
          <span>بيانات محلية (localStorage)</span>
        </div>

        {currentRoute === 'today' && (
          <TodayScreen
            today={today}
            selectedDate={selectedDate}
            logs={logs}
            selectedDayLog={selectedDayLog}
            summary={summary}
            insights={insights}
            preferences={preferences}
            pregnancyInfo={pregnancyInfo}
            onSelectDate={handleSelectDate}
            onOpenLog={handleOpenLog}
            onQuickTogglePeriod={handleQuickTogglePeriodToday}
            onOpenFertility={() => pushRoute('fertility')}
            onOpenInsights={() => pushRoute('insights')}
            onOpenPregnancy={() => pushRoute('pregnancy')}
            onTogglePregnancyMode={handleTogglePregnancyMode}
            onToggleDarkTheme={handleToggleDarkTheme}
          />
        )}

        {currentRoute === 'calendar' && (
          <CalendarScreen
            today={today}
            selectedDate={selectedDate}
            visibleMonthYear={visibleMonthYear}
            activeLayers={activeLayers}
            logs={logs}
            summary={summary}
            onSelectDate={handleSelectDate}
            onShiftMonth={(delta) =>
              setVisibleMonthYear((prev) => monthOffset(prev.year, prev.month, delta))
            }
            onJumpToday={() => handleSelectDate(today)}
            onToggleLayer={handleToggleLayer}
            onOpenLog={handleOpenLog}
          />
        )}

        {currentRoute === 'log' && (
          <LogScreen
            today={today}
            targetDate={logTargetDate}
            logs={logs}
            isSaving={isSavingLog}
            onChangeDate={(date) => {
              setSelectedDate(date);
              setLogTargetDate(date);
            }}
            onSaveLog={handleSaveLog}
            onDeleteLog={handleDeleteLog}
          />
        )}

        {currentRoute === 'learn' && (
          <LearnScreen
            articles={articles}
            selectedCategory={selectedArticleCategory}
            onSelectCategory={setSelectedArticleCategory}
            onToggleBookmark={handleToggleBookmark}
            onOpenArticle={(id) => {
              setActiveArticleId(id);
              pushRoute('article');
            }}
          />
        )}

        {currentRoute === 'article' && activeArticle && (
          <ArticleDetailScreen
            article={activeArticle}
            onBack={popRoute}
            onToggleBookmark={() => handleToggleBookmark(activeArticle.id)}
          />
        )}

        {currentRoute === 'profile' && (
          <ProfileScreen
            preferences={preferences}
            onToggleDarkTheme={handleToggleDarkTheme}
            onTogglePregnancyMode={handleTogglePregnancyMode}
            onOpenStats={() => pushRoute('statistics')}
            onOpenInsights={() => pushRoute('insights')}
            onOpenFertility={() => pushRoute('fertility')}
            onOpenPregnancy={() => pushRoute('pregnancy')}
            onOpenPrivacy={() => pushRoute('privacy')}
            onOpenSubscription={() => pushRoute('subscription')}
          />
        )}

        {currentRoute === 'fertility' && (
          <FertilityScreen
            summary={summary}
            onBack={popRoute}
            onOpenCalendar={() => navigateTab('calendar')}
          />
        )}

        {currentRoute === 'insights' && (
          <InsightsScreen
            insights={insights}
            isRefreshing={isRefreshingInsights}
            error={insightsError}
            onRefresh={handleRefreshInsights}
            onOpenLog={() => navigateTab('log')}
            onBack={popRoute}
          />
        )}

        {currentRoute === 'statistics' && (
          <StatisticsScreen
            today={today}
            logs={logs}
            summary={summary}
            onBack={popRoute}
            onOpenLog={() => navigateTab('log')}
          />
        )}

        {currentRoute === 'pregnancy' && (
          <PregnancyScreen
            info={pregnancyInfo}
            completedMilestones={completedMilestones}
            onAdjustWeek={(week) =>
              setPreferences((prev) => ({
                ...prev,
                pregnancyWeek: Math.min(40, Math.max(4, week)),
              }))
            }
            onToggleMilestone={(item) =>
              setCompletedMilestones((prev) =>
                prev.includes(item) ? prev.filter((x) => x !== item) : [...prev, item]
              )
            }
            onSwitchBackToCycle={() => {
              handleTogglePregnancyMode(false);
              popRoute();
            }}
            onBack={popRoute}
          />
        )}

        {currentRoute === 'privacy' && (
          <PrivacyScreen
            preferences={preferences}
            logsCount={Object.keys(logs).length}
            onToggleReminders={(enabled) =>
              setPreferences((prev) => ({ ...prev, remindersEnabled: enabled }))
            }
            onClearAllDemoData={handleClearAllDemoData}
            onResetSampleData={handleResetSampleData}
            onBack={popRoute}
          />
        )}

        {currentRoute === 'subscription' && (
          <SubscriptionScreen
            selectedPlan={preferences.selectedPlan}
            onSelectPlan={handleSelectPlan}
            onBack={popRoute}
          />
        )}
      </main>

      {isTopLevelRoute && (
        <BottomNavigationBar currentRoute={currentRoute} onSelectTab={navigateTab} />
      )}

      {snackbar && (
        <div className="snackbar-wrap" role="status" aria-live="polite">
          <div className="snackbar">{snackbar}</div>
        </div>
      )}
    </div>
  );
};
