import React from 'react';
import {
  CalendarPlus,
  ChevronLeft,
  ChevronRight,
  Droplets,
  Moon,
  Zap,
} from 'lucide-react';
import {
  ARABIC_MONTHS,
  ARABIC_WEEKDAYS_SHORT,
  CALENDAR_LAYERS,
  CYCLE_PHASES,
  dateKey,
  daysInMonth,
  flowLabelAr,
  formatArabicFull,
  logHasContent,
  moodLabelAr,
  phaseForDate,
  sameDate,
  symptomLabelAr,
  arabicWeekdayIndex,
  type CalendarLayer,
  type CycleSummary,
  type DailyLog,
  type SimpleDate,
} from '../data/models';
import {
  ClasCard,
  ClasEmptyStateCard,
  ClasPrimaryButton,
  PhaseBadgePill,
  WellnessDisclaimerBanner,
} from '../components/ClasComponents';

interface CalendarScreenProps {
  today: SimpleDate;
  selectedDate: SimpleDate;
  visibleMonthYear: { year: number; month: number };
  activeLayers: CalendarLayer[];
  logs: Record<string, DailyLog>;
  summary: CycleSummary;
  onSelectDate: (date: SimpleDate) => void;
  onShiftMonth: (delta: number) => void;
  onJumpToday: () => void;
  onToggleLayer: (layer: CalendarLayer) => void;
  onOpenLog: (date: SimpleDate) => void;
}

export const CalendarScreen: React.FC<CalendarScreenProps> = ({
  today,
  selectedDate,
  visibleMonthYear,
  activeLayers,
  logs,
  summary,
  onSelectDate,
  onShiftMonth,
  onJumpToday,
  onToggleLayer,
  onOpenLog,
}) => {
  const { year, month } = visibleMonthYear;
  const monthTitle = `${ARABIC_MONTHS[month - 1]} ${year}`;
  const totalDays = daysInMonth(year, month);
  const leadingBlanks = arabicWeekdayIndex({ year, month, day: 1 });
  const totalCells = Math.ceil((leadingBlanks + totalDays) / 7) * 7;

  const selectedLog = logs[dateKey(selectedDate)];
  const selectedPhase = phaseForDate(summary, selectedDate);
  const showPeriods = activeLayers.includes('PERIODS');
  const showFertile = activeLayers.includes('FERTILE');
  const showSymptoms = activeLayers.includes('SYMPTOMS');

  return (
    <div className="screen-scroll fade-in">
      {/* Header */}
      <div className="row w-full">
        <div className="flex-1">
          <h1 className="t-headline-large c-on-bg">التقويم</h1>
          <p className="t-body-small c-muted">استعرضي دورتكِ وتوقعاتكِ بوضوح وهدوء</p>
        </div>
        <button
          type="button"
          onClick={onJumpToday}
          className="clas-btn-text"
          data-testid="calendar_jump_today"
        >
          اليوم
        </button>
      </div>

      {/* Layer Filter Chips */}
      <div className="chip-row">
        {CALENDAR_LAYERS.map((layer) => {
          const selected = activeLayers.includes(layer.id);
          return (
            <button
              key={layer.id}
              type="button"
              onClick={() => onToggleLayer(layer.id)}
              className={`filter-chip ${selected ? 'selected-container' : ''}`}
              aria-pressed={selected}
              data-testid={`calendar_layer_${layer.id.toLowerCase()}`}
            >
              {layer.labelAr}
            </button>
          );
        })}
      </div>

      {/* Elevated Month Grid Card */}
      <ClasCard style={{ padding: '14px 12px' }}>
        <div className="row-between" style={{ padding: '0 4px', marginBottom: 8 }}>
          <button
            type="button"
            className="icon-btn"
            onClick={() => onShiftMonth(-1)}
            aria-label="الشهر السابق"
            data-testid="calendar_prev_month"
          >
            <ChevronRight size={22} />
          </button>
          <h2 className="t-headline-small c-on-surface">{monthTitle}</h2>
          <button
            type="button"
            className="icon-btn"
            onClick={() => onShiftMonth(1)}
            aria-label="الشهر التالي"
            data-testid="calendar_next_month"
          >
            <ChevronLeft size={22} />
          </button>
        </div>

        <div className="cal-grid" style={{ marginBottom: 6 }}>
          {ARABIC_WEEKDAYS_SHORT.map((wd) => (
            <div key={wd} className="cal-weekday t-label-medium">
              {wd}
            </div>
          ))}
        </div>

        <div className="cal-grid">
          {Array.from({ length: totalCells }).map((_, idx) => {
            const dayNum = idx - leadingBlanks + 1;
            if (dayNum < 1 || dayNum > totalDays) {
              return <div key={`empty-${idx}`} style={{ height: 48 }} />;
            }
            const date: SimpleDate = { year, month, day: dayNum };
            const k = dateKey(date);
            const log = logs[k];
            const isSelected = sameDate(date, selectedDate);
            const isToday = sameDate(date, today);
            const isPeriod = showPeriods && summary.periodDateKeys.has(k);
            const isPredicted = showPeriods && summary.predictedPeriodDateKeys.has(k);
            const isFertile = showFertile && summary.fertileDateKeys.has(k);
            const isOvulation = showFertile && summary.ovulationDateKeys.has(k);
            const hasSymptom =
              showSymptoms && !!log && (log.symptoms.length > 0 || log.moods.length > 0);

            const circleClasses = [
              'cal-cell-circle',
              isFertile && !isPeriod ? 'fertile' : '',
              isPeriod ? 'period' : '',
              !isPeriod && isPredicted ? 'predicted' : '',
              isToday ? 'today' : '',
              isSelected ? 'selected' : '',
            ]
              .filter(Boolean)
              .join(' ');

            return (
              <button
                key={k}
                type="button"
                onClick={() => onSelectDate(date)}
                className="cal-cell"
                aria-label={formatArabicFull(date)}
                data-testid={`calendar_day_${year}_${month}_${dayNum}`}
              >
                <span
                  className={circleClasses}
                  style={{
                    color: isPeriod
                      ? '#ffffff'
                      : isOvulation
                      ? 'var(--ovulation)'
                      : 'var(--on-surface)',
                    fontWeight: isSelected || isToday || isPeriod || isOvulation ? 700 : 400,
                  }}
                >
                  <span className="t-body-medium">{dayNum}</span>
                  {(isOvulation || hasSymptom) && (
                    <span
                      className="cal-cell-dot"
                      style={{
                        background: isPeriod
                          ? 'rgba(255,255,255,0.9)'
                          : isOvulation
                          ? 'var(--ovulation)'
                          : 'var(--sleep)',
                      }}
                    />
                  )}
                </span>
              </button>
            );
          })}
        </div>

        {/* Legend */}
        <div
          className="row"
          style={{
            justifyContent: 'space-evenly',
            padding: '12px 6px 2px',
            flexWrap: 'wrap',
            gap: 10,
          }}
        >
          <LegendDot color="var(--period)" label="الدورة" />
          <LegendDot color="var(--predicted-period)" label="متوقعة" outlined />
          <LegendDot color="var(--fertile-fill)" label="خصوبة" border="var(--fertile)" />
          <LegendDot color="var(--ovulation)" label="إباضة" />
        </div>
      </ClasCard>

      {/* Selected Day Detail Card */}
      {!logHasContent(selectedLog) ? (
        <ClasEmptyStateCard
          icon={<CalendarPlus size={26} />}
          title={`${formatArabicFull(selectedDate)} • لا توجد سجلات`}
          message="يمكنكِ إضافة الأعراض، الحالة المزاجية، ساعات النوم أو بداية الدورة لهذا اليوم."
          actionLabel="سجّلي هذا اليوم"
          onAction={() => onOpenLog(selectedDate)}
        />
      ) : (
        <ClasCard testId="calendar_day_detail_card" className="fade-in">
          <div className="row-between gap-10" style={{ alignItems: 'flex-start' }}>
            <div className="flex-1">
              <div className="t-title-medium c-on-surface">
                {formatArabicFull(selectedDate)}
              </div>
              {selectedLog.flow !== 'NONE' && (
                <div className="row gap-4" style={{ marginTop: 4 }}>
                  <Droplets size={15} color="var(--period)" />
                  <span className="t-body-small c-period" style={{ fontWeight: 600 }}>
                    التدفق: {flowLabelAr(selectedLog.flow)}
                  </span>
                </div>
              )}
            </div>
            <PhaseBadgePill label={CYCLE_PHASES[selectedPhase].titleAr} />
          </div>

          <div className="row gap-12" style={{ marginTop: 12, flexWrap: 'wrap' }}>
            <span
              className="row gap-6 t-label-small c-on-surface"
              style={{
                background: 'color-mix(in srgb, var(--surface-variant) 80%, transparent)',
                padding: '5px 10px',
                borderRadius: 9999,
              }}
            >
              <Moon size={14} color="var(--sleep)" />
              {selectedLog.sleepHours} س نوم
            </span>
            <span
              className="row gap-6 t-label-small c-on-surface"
              style={{
                background: 'color-mix(in srgb, var(--surface-variant) 80%, transparent)',
                padding: '5px 10px',
                borderRadius: 9999,
              }}
            >
              <Zap size={14} color="var(--mood)" />
              طاقة {selectedLog.energyLevel}/5
            </span>
          </div>

          {(selectedLog.symptoms.length > 0 || selectedLog.moods.length > 0) && (
            <div className="chip-row" style={{ marginTop: 12 }}>
              {selectedLog.symptoms.map((s) => (
                <span
                  key={s}
                  className="t-label-small"
                  style={{
                    background: 'var(--primary-container)',
                    color: 'var(--on-primary-container)',
                    padding: '5px 10px',
                    borderRadius: 9999,
                  }}
                >
                  {symptomLabelAr(s)}
                </span>
              ))}
              {selectedLog.moods.map((m) => (
                <span
                  key={m}
                  className="t-label-small"
                  style={{
                    background: 'var(--tertiary-container)',
                    color: 'var(--on-tertiary-container)',
                    padding: '5px 10px',
                    borderRadius: 9999,
                  }}
                >
                  {moodLabelAr(m)}
                </span>
              ))}
            </div>
          )}

          {selectedLog.note.trim().length > 0 && (
            <div
              className="t-body-small c-muted"
              style={{
                marginTop: 12,
                borderRadius: 14,
                background: 'color-mix(in srgb, var(--surface-variant) 65%, transparent)',
                padding: 12,
              }}
            >
              “{selectedLog.note}”
            </div>
          )}

          <div style={{ marginTop: 14 }}>
            <ClasPrimaryButton
              text="تعديل سجل اليوم"
              onClick={() => onOpenLog(selectedDate)}
              className="w-full"
              testId="calendar_edit_day_button"
            />
          </div>
        </ClasCard>
      )}

      <WellnessDisclaimerBanner />
    </div>
  );
};

const LegendDot: React.FC<{
  color: string;
  label: string;
  outlined?: boolean;
  border?: string;
}> = ({ color, label, outlined, border }) => (
  <span className="row gap-6">
    <span
      style={{
        width: 10,
        height: 10,
        borderRadius: '50%',
        background: outlined ? 'transparent' : color,
        border: outlined
          ? `1.5px solid ${color}`
          : border
          ? `1px solid ${border}`
          : 'none',
        display: 'inline-block',
      }}
    />
    <span className="t-label-small c-muted">{label}</span>
  </span>
);
