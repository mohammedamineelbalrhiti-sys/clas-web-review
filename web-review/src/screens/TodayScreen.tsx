import React from 'react';
import {
  Baby,
  ChevronLeft,
  Droplets,
  GlassWater,
  Heart,
  Lightbulb,
  Moon,
  Plus,
  Smile,
  Sun,
  Zap,
} from 'lucide-react';
import {
  CYCLE_PHASES,
  arabicWeekdayShort,
  dateKey,
  fertilityLevelLabelAr,
  formatArabicShort,
  moodLabelAr,
  plusDays,
  sameDate,
  symptomLabelAr,
  type AppPreferences,
  type CycleSummary,
  type DailyLog,
  type HealthInsight,
  type PregnancyWeekInfo,
  type SimpleDate,
} from '../data/models';
import {
  ClasCard,
  ClasPrimaryButton,
  PhaseBadgePill,
  WellnessDisclaimerBanner,
} from '../components/ClasComponents';
import { CycleProgressRing } from '../components/CycleProgressRing';

interface TodayScreenProps {
  today: SimpleDate;
  selectedDate: SimpleDate;
  logs: Record<string, DailyLog>;
  selectedDayLog: DailyLog;
  summary: CycleSummary;
  insights: HealthInsight[];
  preferences: AppPreferences;
  pregnancyInfo: PregnancyWeekInfo;
  onSelectDate: (date: SimpleDate) => void;
  onOpenLog: (date: SimpleDate) => void;
  onQuickTogglePeriod: () => void;
  onOpenFertility: () => void;
  onOpenInsights: () => void;
  onOpenPregnancy: () => void;
  onTogglePregnancyMode: (enabled: boolean) => void;
  onToggleDarkTheme: (enabled: boolean) => void;
}

export const TodayScreen: React.FC<TodayScreenProps> = ({
  today,
  selectedDate,
  logs,
  selectedDayLog,
  summary,
  insights,
  preferences,
  pregnancyInfo,
  onSelectDate,
  onOpenLog,
  onQuickTogglePeriod,
  onOpenFertility,
  onOpenInsights,
  onOpenPregnancy,
  onTogglePregnancyMode,
  onToggleDarkTheme,
}) => {
  const isPreg = preferences.isPregnancyMode;
  const todayLog = logs[dateKey(today)];
  const isPeriodToday = !!todayLog && todayLog.flow !== 'NONE';
  const topInsight = insights[0];
  const weekDays = [-3, -2, -1, 0, 1, 2, 3].map((offset) => plusDays(today, offset));

  const fertilityProgress =
    summary.currentPhase === 'OVULATION'
      ? 95
      : summary.currentPhase === 'FERTILE'
      ? 72
      : summary.currentPhase === 'FOLLICULAR'
      ? 45
      : 16;

  const moodAndSymptomLabels = [
    ...selectedDayLog.moods.map(moodLabelAr),
    ...selectedDayLog.symptoms.map(symptomLabelAr),
  ].slice(0, 4);

  return (
    <div className="fade-in" style={{ background: 'var(--background)' }}>
      {/* Atmospheric Blush Hero Section */}
      <section className="today-hero">
        <div className="today-hero-inner">
          {/* Header Row */}
          <div className="row w-full gap-8">
            <div className="flex-1">
              <div
                className="t-label-medium c-primary"
                style={{ fontWeight: 700, letterSpacing: '0.06em' }}
              >
                CLAS
              </div>
              <h1 className="t-headline-large c-on-bg">أهلاً بكِ، ليان</h1>
            </div>

            <button
              type="button"
              onClick={() => onTogglePregnancyMode(!isPreg)}
              data-testid="today_mode_toggle"
              className="row gap-6"
              style={{
                height: 48,
                padding: '0 14px',
                borderRadius: 9999,
                background: isPreg
                  ? 'var(--primary)'
                  : 'color-mix(in srgb, var(--surface) 85%, transparent)',
                color: isPreg ? 'var(--on-primary)' : 'var(--on-surface)',
                border: '1px solid var(--outline)',
                flexShrink: 0,
              }}
            >
              {isPreg ? (
                <Baby size={16} />
              ) : (
                <Heart size={16} color="var(--primary)" />
              )}
              <span className="t-label-medium">{isPreg ? 'وضع الحمل' : 'الحمل'}</span>
            </button>

            <button
              type="button"
              onClick={() => onToggleDarkTheme(!preferences.isDarkTheme)}
              className="icon-btn"
              aria-label="تبديل المظهر الفاتح والداكن"
              data-testid="today_theme_toggle"
            >
              {preferences.isDarkTheme ? <Sun size={21} /> : <Moon size={21} />}
            </button>
          </div>

          <div style={{ height: 14 }} />

          {/* 7-day quick week strip */}
          <div className="week-strip">
            {weekDays.map((date) => {
              const k = dateKey(date);
              const isSelected = sameDate(date, selectedDate);
              const isToday = sameDate(date, today);
              const isPeriod = summary.periodDateKeys.has(k);
              const isFertile = summary.fertileDateKeys.has(k);

              return (
                <button
                  key={k}
                  type="button"
                  onClick={() => onSelectDate(date)}
                  className={`week-day ${isSelected ? 'selected' : isToday ? 'today' : ''}`}
                  data-testid={`week_strip_day_${date.day}`}
                >
                  <span
                    className="t-label-small"
                    style={{
                      color: isSelected
                        ? 'color-mix(in srgb, var(--on-primary) 85%, transparent)'
                        : 'var(--on-surface-variant)',
                    }}
                  >
                    {arabicWeekdayShort(date)}
                  </span>
                  <span
                    className="t-title-small"
                    style={{ fontWeight: isSelected || isToday ? 700 : 500 }}
                  >
                    {date.day}
                  </span>
                  <span
                    className="week-day-dot"
                    style={{
                      background: isSelected
                        ? 'var(--on-primary)'
                        : isPeriod
                        ? 'var(--period)'
                        : isFertile
                        ? 'var(--fertile)'
                        : 'transparent',
                    }}
                  />
                </button>
              );
            })}
          </div>

          <div style={{ height: 20 }} />

          {/* Flagship Hero Ring */}
          {isPreg ? (
            <button
              type="button"
              onClick={onOpenPregnancy}
              style={{ borderRadius: '50%' }}
              aria-label="عرض تفاصيل متابعة الحمل"
            >
              <CycleProgressRing progress={pregnancyInfo.week / 40} isPregnancyStyle>
                <img
                  src="/assets/img_pregnancy_bloom.jpg"
                  alt="زهرة متابعة الحمل"
                  style={{
                    width: 56,
                    height: 56,
                    borderRadius: '50%',
                    objectFit: 'cover',
                    marginBottom: 4,
                  }}
                />
                <div className="t-headline-large c-on-surface">
                  الأسبوع {pregnancyInfo.week}
                </div>
                <div className="t-label-small c-primary">
                  {pregnancyInfo.trimesterAr} • {pregnancyInfo.sizeComparisonAr}
                </div>
              </CycleProgressRing>
            </button>
          ) : (
            <CycleProgressRing
              progress={summary.phaseProgress}
              periodFraction={summary.averagePeriodLength / summary.averageCycleLength}
              fertileStartFraction={
                Math.max(6, summary.averageCycleLength - 18) / summary.averageCycleLength
              }
              fertileSweepFraction={6 / summary.averageCycleLength}
            >
              <PhaseBadgePill label={CYCLE_PHASES[summary.currentPhase].titleAr} />
              <div style={{ height: 6 }} />
              <div className="t-display-medium c-on-surface">
                اليوم {summary.currentDay}
              </div>
              <div className="t-label-medium c-muted">
                {summary.daysUntilNextPeriod === 0
                  ? 'الدورة متوقعة اليوم'
                  : `متبقي ${summary.daysUntilNextPeriod} يوماً للدورة القادمة`}
              </div>
            </CycleProgressRing>
          )}

          <div style={{ height: 20 }} />

          {/* Primary Actions Row */}
          <div className="row w-full gap-12" style={{ justifyContent: 'center' }}>
            <ClasPrimaryButton
              text={isPreg ? 'سجّلي أعراض الحمل' : 'تسجيل اليوم'}
              icon={<Plus size={18} />}
              onClick={() => onOpenLog(selectedDate)}
              className="flex-1"
              testId="today_log_button"
            />
            <button
              type="button"
              onClick={isPreg ? onOpenPregnancy : onQuickTogglePeriod}
              className="clas-btn-outlined"
              data-testid="today_secondary_action"
            >
              {isPreg ? <Baby size={18} /> : <Droplets size={18} />}
              <span>
                {isPreg
                  ? 'متابعة الأسبوع'
                  : isPeriodToday
                  ? 'إزالة الدورة'
                  : 'بداية الدورة'}
              </span>
            </button>
          </div>
        </div>
      </section>

      {/* Elevated Wellness Cards */}
      <div className="today-body">
        {!isPreg ? (
          <ClasCard onClick={onOpenFertility} testId="today_fertility_card">
            <div className="row w-full gap-10">
              <div className="flex-1">
                <div className="t-title-medium c-on-surface">نافذة الخصوبة والإباضة</div>
                <div className="t-body-small c-muted" style={{ marginTop: 2 }}>
                  تقديرات توعوية: {formatArabicShort(summary.fertileStart)} –{' '}
                  {formatArabicShort(summary.fertileEnd)}
                </div>
              </div>
              <PhaseBadgePill
                label={fertilityLevelLabelAr(summary.currentPhase)}
                containerColor="var(--fertile-fill)"
                contentColor="var(--ovulation)"
              />
            </div>
            <div style={{ height: 14 }} />
            <div className="linear-progress">
              <div
                className="linear-progress-bar"
                style={{
                  width: `${fertilityProgress}%`,
                  background: 'var(--fertile)',
                }}
              />
            </div>
            <div style={{ height: 8 }} />
            <div className="row-between">
              <span className="t-label-small c-ovulation">
                يوم الإباضة المتوقع: {formatArabicShort(summary.ovulationDate)}
              </span>
              <span className="t-label-small c-primary" style={{ fontWeight: 700 }}>
                عرض التفاصيل
              </span>
            </div>
          </ClasCard>
        ) : (
          <ClasCard onClick={onOpenPregnancy} testId="today_pregnancy_card">
            <div className="row w-full gap-14">
              <img
                src="/assets/img_pregnancy_bloom.jpg"
                alt="زهرة متابعة الحمل"
                style={{
                  width: 56,
                  height: 56,
                  borderRadius: '50%',
                  objectFit: 'cover',
                  flexShrink: 0,
                }}
              />
              <div className="flex-1">
                <div className="t-title-medium c-on-surface">{pregnancyInfo.titleAr}</div>
                <div className="t-body-small c-muted" style={{ marginTop: 2 }}>
                  الحجم التقريبي: {pregnancyInfo.sizeComparisonAr} ({pregnancyInfo.lengthCmAr})
                </div>
              </div>
              <ChevronLeft size={20} color="var(--primary)" />
            </div>
          </ClasCard>
        )}

        {/* Today's Wellness Summary */}
        <ClasCard onClick={() => onOpenLog(selectedDate)} testId="today_wellness_card">
          <div className="row-between w-full">
            <span className="t-title-medium c-on-surface">
              ملخص رفاهيتكِ • {formatArabicShort(selectedDate)}
            </span>
            <span className="t-label-medium c-primary">تعديل</span>
          </div>
          <div style={{ height: 14 }} />
          <div className="metric-grid w-full">
            <div className="metric-tile">
              <Zap size={20} color="var(--mood)" />
              <div className="t-title-small c-on-surface">
                {selectedDayLog.energyLevel}/5
              </div>
              <div className="t-label-small c-muted">الطاقة</div>
            </div>
            <div className="metric-tile">
              <Moon size={20} color="var(--sleep)" />
              <div className="t-title-small c-on-surface">
                {selectedDayLog.sleepHours} س
              </div>
              <div className="t-label-small c-muted">النوم</div>
            </div>
            <div className="metric-tile">
              <GlassWater size={20} color="var(--primary)" />
              <div className="t-title-small c-on-surface">
                {selectedDayLog.waterCups} أكواب
              </div>
              <div className="t-label-small c-muted">الماء</div>
            </div>
          </div>
          {moodAndSymptomLabels.length > 0 && (
            <div className="row gap-6" style={{ marginTop: 12 }}>
              <Smile size={16} color="var(--primary)" />
              <span className="t-body-small c-muted">
                {moodAndSymptomLabels.join(' • ')}
              </span>
            </div>
          )}
        </ClasCard>

        {/* Personalized Insight Spotlight */}
        {topInsight && (
          <ClasCard onClick={onOpenInsights} testId="today_insights_card">
            <div className="row w-full gap-12">
              <div
                style={{
                  width: 44,
                  height: 44,
                  borderRadius: 14,
                  background: 'var(--primary-container)',
                  display: 'flex',
                  alignItems: 'center',
                  justifyContent: 'center',
                  flexShrink: 0,
                }}
              >
                <Lightbulb size={22} color="var(--primary)" />
              </div>
              <div className="flex-1">
                <div className="t-label-small c-primary">{topInsight.tagAr}</div>
                <div className="t-title-small c-on-surface">{topInsight.titleAr}</div>
              </div>
              <PhaseBadgePill label={topInsight.metricBadgeAr} />
            </div>
            <p className="t-body-small c-muted" style={{ marginTop: 10 }}>
              {topInsight.bodyAr}
            </p>
          </ClasCard>
        )}

        <div style={{ height: 2 }} />
        <WellnessDisclaimerBanner />
      </div>
    </div>
  );
};
