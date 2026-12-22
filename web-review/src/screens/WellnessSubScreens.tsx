import React, { useMemo, useState } from 'react';
import {
  AlertCircle,
  BarChart2,
  CheckCircle2,
  Circle,
  Heart,
  Lightbulb,
  Minus,
  Plus,
  RefreshCw,
  Share2,
} from 'lucide-react';
import {
  CYCLE_PHASES,
  arabicMonthName,
  arabicWeekdayShort,
  dateKey,
  fertilityLevelLabelAr,
  formatArabicFull,
  formatArabicShort,
  plusDays,
  symptomLabelAr,
  type CyclePhase,
  type CycleSummary,
  type DailyLog,
  type HealthInsight,
  type PregnancyWeekInfo,
  type SimpleDate,
  type SymptomOption,
} from '../data/models';
import {
  ClasCard,
  ClasDialog,
  ClasEmptyStateCard,
  ClasPrimaryButton,
  ClasScreenTopBar,
  PhaseBadgePill,
  WellnessDisclaimerBanner,
} from '../components/ClasComponents';
import { CycleProgressRing } from '../components/CycleProgressRing';

/* ------------------- Fertility Screen ------------------- */
export const FertilityScreen: React.FC<{
  summary: CycleSummary;
  onBack: () => void;
  onOpenCalendar: () => void;
}> = ({ summary, onBack, onOpenCalendar }) => {
  const phaseRows: { phase: CyclePhase; range: string }[] = [
    { phase: 'MENSTRUAL', range: `الأيام 1–${summary.averagePeriodLength}` },
    {
      phase: 'FOLLICULAR',
      range: `الأيام ${summary.averagePeriodLength + 1}–${Math.max(8, summary.averageCycleLength - 19)}`,
    },
    {
      phase: 'FERTILE',
      range: `الأيام ${Math.max(9, summary.averageCycleLength - 18)}–${summary.averageCycleLength - 13}`,
    },
    {
      phase: 'LUTEAL',
      range: `الأيام ${summary.averageCycleLength - 12}–${summary.averageCycleLength}`,
    },
  ];

  return (
    <div className="fade-in">
      <ClasScreenTopBar
        title="الخصوبة والإباضة"
        subtitle="نافذة تقديرية توعوية مبنية على دوراتكِ"
        onBack={onBack}
      />
      <div className="screen-scroll" style={{ paddingTop: 4 }}>
        <ClasCard backgroundColor="color-mix(in srgb, var(--fertile-fill) 85%, transparent)">
          <div className="row gap-14">
            <div
              style={{
                width: 52,
                height: 52,
                borderRadius: '50%',
                background: 'var(--surface)',
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
                flexShrink: 0,
              }}
            >
              <Heart size={26} color="var(--ovulation)" fill="var(--ovulation)" />
            </div>
            <div className="flex-1">
              <div className="t-label-medium c-ovulation">مستوى الخصوبة اليوم</div>
              <div className="t-headline-small c-on-surface">
                {fertilityLevelLabelAr(summary.currentPhase)}
              </div>
            </div>
          </div>
          <div style={{ marginTop: 14 }}>
            <div className="t-body-medium c-on-surface">
              النافذة المقدّرة: {formatArabicShort(summary.fertileStart)} إلى{' '}
              {formatArabicShort(summary.fertileEnd)}
            </div>
            <div className="t-body-small c-muted">
              يوم الإباضة المتوقع: {formatArabicFull(summary.ovulationDate)}
            </div>
          </div>
        </ClasCard>

        <ClasCard>
          <h2 className="t-title-medium c-on-surface" style={{ marginBottom: 10 }}>
            مراحل دورتكِ الحالية
          </h2>
          {phaseRows.map(({ phase, range }) => {
            const active =
              summary.currentPhase === phase ||
              (summary.currentPhase === 'OVULATION' && phase === 'FERTILE');
            const info = CYCLE_PHASES[phase];
            return (
              <div key={phase} className="row gap-10" style={{ padding: '8px 0' }}>
                {active ? (
                  <CheckCircle2 size={20} color="var(--primary)" style={{ flexShrink: 0 }} />
                ) : (
                  <Circle size={20} color="var(--outline)" style={{ flexShrink: 0 }} />
                )}
                <div className="flex-1">
                  <div
                    className="t-title-small"
                    style={{ color: active ? 'var(--primary)' : 'var(--on-surface)' }}
                  >
                    {info.titleAr}
                  </div>
                  <div className="t-body-small c-muted">{info.subtitleAr}</div>
                </div>
                <PhaseBadgePill label={range} />
              </div>
            );
          })}
        </ClasCard>

        <ClasPrimaryButton
          text="استعراض نافذة الخصوبة في التقويم"
          onClick={onOpenCalendar}
          className="w-full"
          testId="fertility_open_calendar"
        />

        <WellnessDisclaimerBanner text="تنويه مهم: هذه التقديرات للتوعية الشخصية فقط ولا تُعدّ وسيلةً لمنع الحمل أو تشخيصاً طبياً للخصوبة." />
      </div>
    </div>
  );
};

/* ------------------- Insights Screen ------------------- */
export const InsightsScreen: React.FC<{
  insights: HealthInsight[];
  isRefreshing: boolean;
  error: string | null;
  onRefresh: () => void;
  onOpenLog: () => void;
  onBack: () => void;
}> = ({ insights, isRefreshing, error, onRefresh, onOpenLog, onBack }) => (
  <div className="fade-in">
    <ClasScreenTopBar
      title="رؤى صحية"
      subtitle="ملخصات أنماط مستخلصة من سجلاتكِ التجريبية"
      onBack={onBack}
      actions={
        <button
          type="button"
          className="icon-btn"
          onClick={onRefresh}
          aria-label="تحديث الرؤى"
          data-testid="insights_refresh_button"
        >
          <RefreshCw size={20} color="var(--primary)" />
        </button>
      }
    />
    <div className="screen-scroll" style={{ paddingTop: 4 }}>
      {isRefreshing && (
        <ClasCard>
          <div className="row gap-10" style={{ justifyContent: 'center', padding: '12px 0' }}>
            <span className="spinner" style={{ color: 'var(--primary)' }} />
            <span className="t-body-medium c-muted">جارٍ تحليل أنماط دورتكِ...</span>
          </div>
        </ClasCard>
      )}

      {error && (
        <div
          className="row gap-8"
          style={{
            borderRadius: 18,
            background: 'var(--error-fill)',
            border: '1px solid color-mix(in srgb, var(--error) 40%, transparent)',
            padding: 14,
            color: 'var(--error)',
          }}
          role="alert"
        >
          <AlertCircle size={20} />
          <span className="t-body-small flex-1">{error}</span>
          <button type="button" className="clas-btn-text" onClick={onRefresh}>
            إعادة
          </button>
        </div>
      )}

      {insights.length === 0 ? (
        <ClasEmptyStateCard
          icon={<Lightbulb size={26} />}
          title="لا توجد رؤى متاحة بعد"
          message="ابدئي بتسجيل أيام دورتكِ، مزاجكِ، ونومكِ لتظهر لكِ الأنماط والملخصات."
          actionLabel="إضافة أول سجل"
          onAction={onOpenLog}
        />
      ) : (
        insights.map((insight) => (
          <ClasCard key={insight.id}>
            <div className="row-between gap-10">
              <span className="t-label-medium c-primary">{insight.tagAr}</span>
              <PhaseBadgePill label={insight.metricBadgeAr} />
            </div>
            <h3 className="t-title-medium c-on-surface" style={{ marginTop: 6 }}>
              {insight.titleAr}
            </h3>
            <p className="t-body-medium c-muted" style={{ marginTop: 6 }}>
              {insight.bodyAr}
            </p>
          </ClasCard>
        ))
      )}

      <WellnessDisclaimerBanner />
    </div>
  </div>
);

/* ------------------- Statistics Screen ------------------- */
export const StatisticsScreen: React.FC<{
  today: SimpleDate;
  logs: Record<string, DailyLog>;
  summary: CycleSummary;
  onBack: () => void;
  onOpenLog: () => void;
}> = ({ today, logs, summary, onBack, onOpenLog }) => {
  const [showExportDialog, setShowExportDialog] = useState(false);
  const logValues = Object.values(logs);
  const history = summary.cycleHistory;

  const symptomCounts = useMemo(() => {
    const map = new Map<SymptomOption, number>();
    logValues.forEach((l) => l.symptoms.forEach((s) => map.set(s, (map.get(s) ?? 0) + 1)));
    return Array.from(map.entries())
      .sort((a, b) => b[1] - a[1])
      .slice(0, 5);
  }, [logValues]);

  const sleepSeries = useMemo(
    () =>
      [6, 5, 4, 3, 2, 1, 0].map((offset) => {
        const d = plusDays(today, -offset);
        return {
          label: arabicWeekdayShort(d),
          hours: logs[dateKey(d)]?.sleepHours ?? 0,
        };
      }),
    [today, logs]
  );

  const maxBar = Math.max(32, ...history.map((h) => h.cycleLength));
  const maxSymptom = symptomCounts[0]?.[1] ?? 1;

  // Build SVG path for sleep trend line
  const svgW = 320;
  const svgH = 120;
  const sleepPoints = sleepSeries.map((pt, i) => ({
    x: sleepSeries.length > 1 ? (i * (svgW - 16)) / (sleepSeries.length - 1) + 8 : svgW / 2,
    y: svgH - 8 - (Math.min(10, Math.max(0, pt.hours)) / 10) * (svgH - 22),
  }));
  const linePath = sleepPoints
    .map((p, i) => `${i === 0 ? 'M' : 'L'} ${p.x} ${p.y}`)
    .join(' ');
  const areaPath =
    sleepPoints.length >= 2
      ? `${linePath} L ${sleepPoints[sleepPoints.length - 1].x} ${svgH} L ${sleepPoints[0].x} ${svgH} Z`
      : '';

  return (
    <div className="fade-in">
      <ClasScreenTopBar
        title="الإحصاءات والتقارير"
        subtitle="رسوم بيانية توضح اتجاهات دورتكِ ورفاهيتكِ"
        onBack={onBack}
        actions={
          <button
            type="button"
            className="icon-btn"
            onClick={() => setShowExportDialog(true)}
            aria-label="معاينة التقرير"
            data-testid="stats_export_button"
          >
            <Share2 size={20} color="var(--primary)" />
          </button>
        }
      />
      <div className="screen-scroll" style={{ paddingTop: 4 }}>
        {logValues.length === 0 ? (
          <ClasEmptyStateCard
            icon={<BarChart2 size={26} />}
            title="لا توجد بيانات لعرض الرسوم البيانية"
            message="أضيفي سجلات يومية أو استعيدي البيانات التجريبية من صفحة الخصوصية."
            actionLabel="تسجيل اليوم"
            onAction={onOpenLog}
          />
        ) : (
          <>
            {/* KPI Row */}
            <div className="kpi-grid">
              <ClasCard style={{ padding: 14 }}>
                <div className="t-label-small c-muted">متوسط الدورة</div>
                <div className="t-headline-small c-primary" style={{ marginTop: 4 }}>
                  {summary.averageCycleLength} يوماً
                </div>
              </ClasCard>
              <ClasCard style={{ padding: 14 }}>
                <div className="t-label-small c-muted">متوسط الحيض</div>
                <div className="t-headline-small c-period" style={{ marginTop: 4 }}>
                  {summary.averagePeriodLength} أيام
                </div>
              </ClasCard>
            </div>

            {/* Cycle Length Bar Chart */}
            <ClasCard>
              <h2 className="t-title-medium c-on-surface" style={{ marginBottom: 14 }}>
                طول الدورات السابقة (أيام)
              </h2>
              <div
                style={{
                  display: 'flex',
                  alignItems: 'flex-end',
                  justifyContent: 'space-around',
                  height: 150,
                  gap: 10,
                }}
              >
                {history.map((rec, idx) => {
                  const pct = Math.min(100, Math.round((rec.cycleLength / maxBar) * 100));
                  return (
                    <div
                      key={`${rec.startDate.year}-${rec.startDate.month}-${idx}`}
                      className="col"
                      style={{ alignItems: 'center', flex: 1, height: '100%' }}
                    >
                      <div
                        style={{
                          width: '100%',
                          maxWidth: 36,
                          flex: 1,
                          borderRadius: 12,
                          background: 'color-mix(in srgb, var(--primary-container) 55%, transparent)',
                          display: 'flex',
                          alignItems: 'flex-end',
                          overflow: 'hidden',
                        }}
                      >
                        <div
                          style={{
                            width: '100%',
                            height: `${pct}%`,
                            borderRadius: 12,
                            background: 'var(--primary)',
                            transition: 'height 0.35s ease',
                          }}
                        />
                      </div>
                    </div>
                  );
                })}
              </div>
              <div
                className="row"
                style={{ justifyContent: 'space-around', marginTop: 8, gap: 10 }}
              >
                {history.map((rec, idx) => (
                  <div
                    key={`lbl-${idx}`}
                    className="col"
                    style={{ alignItems: 'center', flex: 1 }}
                  >
                    <span className="t-label-small c-primary" style={{ fontWeight: 700 }}>
                      {rec.cycleLength}
                    </span>
                    <span className="t-label-small c-muted">
                      {arabicMonthName(rec.startDate.month).slice(0, 5)}
                    </span>
                  </div>
                ))}
              </div>
            </ClasCard>

            {/* Sleep Trend Line Chart */}
            <ClasCard>
              <h2 className="t-title-medium c-on-surface" style={{ marginBottom: 14 }}>
                ساعات النوم (آخر 7 أيام)
              </h2>
              <svg
                viewBox={`0 0 ${svgW} ${svgH}`}
                style={{ width: '100%', height: 120, display: 'block', direction: 'ltr' }}
                aria-label="رسم بياني لساعات النوم في آخر 7 أيام"
              >
                <defs>
                  <linearGradient id="clasSleepFill" x1="0" y1="0" x2="0" y2="1">
                    <stop offset="0%" stopColor="var(--sleep)" stopOpacity="0.28" />
                    <stop offset="100%" stopColor="var(--sleep)" stopOpacity="0" />
                  </linearGradient>
                </defs>
                {areaPath && <path d={areaPath} fill="url(#clasSleepFill)" />}
                {linePath && (
                  <path
                    d={linePath}
                    fill="none"
                    stroke="var(--sleep)"
                    strokeWidth={3}
                    strokeLinecap="round"
                    strokeLinejoin="round"
                  />
                )}
                {sleepPoints.map((pt, i) => (
                  <circle key={i} cx={pt.x} cy={pt.y} r={4.5} fill="var(--sleep)" />
                ))}
              </svg>
              <div className="row-between" style={{ marginTop: 6, direction: 'ltr' }}>
                {sleepSeries.map((item, idx) => (
                  <div key={idx} className="col" style={{ alignItems: 'center' }}>
                    <span className="t-label-small c-sleep">
                      {item.hours > 0 ? Math.round(item.hours * 10) / 10 : '-'}
                    </span>
                    <span className="t-label-small c-muted">{item.label}</span>
                  </div>
                ))}
              </div>
            </ClasCard>

            {/* Most Logged Symptoms */}
            {symptomCounts.length > 0 && (
              <ClasCard>
                <h2 className="t-title-medium c-on-surface" style={{ marginBottom: 12 }}>
                  الأعراض الأكثر تسجيلاً
                </h2>
                <div className="col gap-10">
                  {symptomCounts.map(([sym, count]) => (
                    <div key={sym}>
                      <div className="row-between" style={{ marginBottom: 4 }}>
                        <span className="t-body-small c-on-surface">{symptomLabelAr(sym)}</span>
                        <span className="t-label-small c-primary">{count} مرات</span>
                      </div>
                      <div className="linear-progress" style={{ height: 7 }}>
                        <div
                          className="linear-progress-bar"
                          style={{
                            width: `${(count / maxSymptom) * 100}%`,
                            background: 'var(--primary)',
                          }}
                        />
                      </div>
                    </div>
                  ))}
                </div>
              </ClasCard>
            )}
          </>
        )}

        <WellnessDisclaimerBanner />
      </div>

      {showExportDialog && (
        <ClasDialog
          title="ملخص التقرير التجريبي"
          onDismiss={() => setShowExportDialog(false)}
          actions={
            <button
              type="button"
              className="clas-btn-text"
              onClick={() => setShowExportDialog(false)}
            >
              حسناً
            </button>
          }
        >
          {`متوسط الدورة: ${summary.averageCycleLength} يوماً\nمتوسط الحيض: ${summary.averagePeriodLength} أيام\nإجمالي الأيام المسجلة: ${logValues.length}\n\nهذه معاينة محلية للعرض فقط ولا تحتوي على بيانات طبية حقيقية.`}
        </ClasDialog>
      )}
    </div>
  );
};

/* ------------------- Pregnancy Screen ------------------- */
export const PregnancyScreen: React.FC<{
  info: PregnancyWeekInfo;
  completedMilestones: string[];
  onAdjustWeek: (week: number) => void;
  onToggleMilestone: (text: string) => void;
  onSwitchBackToCycle: () => void;
  onBack: () => void;
}> = ({
  info,
  completedMilestones,
  onAdjustWeek,
  onToggleMilestone,
  onSwitchBackToCycle,
  onBack,
}) => (
  <div className="fade-in">
    <ClasScreenTopBar title="وضع متابعة الحمل" subtitle={info.trimesterAr} onBack={onBack} />
    <div className="screen-scroll" style={{ paddingTop: 4, alignItems: 'center' }}>
      <CycleProgressRing progress={info.week / 40} isPregnancyStyle>
        <img
          src="/assets/img_pregnancy_bloom.jpg"
          alt="زهرة متابعة الحمل"
          style={{
            width: 76,
            height: 76,
            borderRadius: '50%',
            objectFit: 'cover',
            marginBottom: 6,
          }}
        />
        <div className="t-headline-large c-on-surface">الأسبوع {info.week}</div>
        <div className="t-label-medium c-primary">{info.sizeComparisonAr}</div>
      </CycleProgressRing>

      {/* Week Stepper */}
      <ClasCard className="clas-card-nav">
        <div className="row-between">
          <button
            type="button"
            className="icon-btn"
            onClick={() => onAdjustWeek(Math.max(4, info.week - 1))}
            aria-label="الأسبوع السابق"
            data-testid="preg_week_minus"
          >
            <Minus size={20} />
          </button>
          <span className="t-title-small c-on-surface">
            استعراض الأسبوع {info.week} من 40
          </span>
          <button
            type="button"
            className="icon-btn"
            onClick={() => onAdjustWeek(Math.min(40, info.week + 1))}
            aria-label="الأسبوع التالي"
            data-testid="preg_week_plus"
          >
            <Plus size={20} />
          </button>
        </div>
      </ClasCard>

      <ClasCard>
        <h2 className="t-title-medium c-primary">{info.titleAr}</h2>
        <p className="t-body-medium c-on-surface" style={{ marginTop: 6 }}>
          {info.summaryAr}
        </p>
        <div
          className="t-body-small"
          style={{
            marginTop: 10,
            borderRadius: 14,
            background: 'color-mix(in srgb, var(--secondary-container) 70%, transparent)',
            color: 'var(--on-secondary-container)',
            padding: 12,
          }}
        >
          نصيحة للعناية: {info.selfCareTipAr}
        </div>
      </ClasCard>

      <ClasCard>
        <h2 className="t-title-medium c-on-surface" style={{ marginBottom: 8 }}>
          قائمة العناية الأسبوعية
        </h2>
        {info.milestones.map((itemText) => {
          const checked = completedMilestones.includes(itemText);
          return (
            <label
              key={itemText}
              className="row gap-10"
              style={{
                padding: '8px 6px',
                borderRadius: 12,
                cursor: 'pointer',
              }}
            >
              <input
                type="checkbox"
                checked={checked}
                onChange={() => onToggleMilestone(itemText)}
                style={{
                  width: 18,
                  height: 18,
                  accentColor: 'var(--primary)',
                  cursor: 'pointer',
                }}
              />
              <span className="t-body-medium c-on-surface">{itemText}</span>
            </label>
          );
        })}
      </ClasCard>

      <button
        type="button"
        onClick={onSwitchBackToCycle}
        className="clas-btn-text"
        data-testid="preg_switch_back_cycle"
      >
        العودة إلى وضع تتبع الدورة الشهرية
      </button>

      <WellnessDisclaimerBanner />
    </div>
  </div>
);
