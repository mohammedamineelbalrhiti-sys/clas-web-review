import React, { useEffect, useState } from 'react';
import {
  Check,
  ChevronLeft,
  ChevronRight,
  Droplets,
  GlassWater,
  Minus,
  Moon,
  Plus,
  Star,
  Trash2,
  Zap,
} from 'lucide-react';
import {
  FLOW_LEVELS,
  MOOD_OPTIONS,
  SYMPTOM_OPTIONS,
  dateKey,
  formatArabicFull,
  plusDays,
  sameDate,
  type DailyLog,
  type FlowLevel,
  type MoodOption,
  type SimpleDate,
  type SymptomOption,
} from '../data/models';
import {
  ClasCard,
  ClasPrimaryButton,
  PhaseBadgePill,
  WellnessDisclaimerBanner,
} from '../components/ClasComponents';

interface LogScreenProps {
  today: SimpleDate;
  targetDate: SimpleDate;
  logs: Record<string, DailyLog>;
  isSaving: boolean;
  onChangeDate: (date: SimpleDate) => void;
  onSaveLog: (log: DailyLog) => void;
  onDeleteLog: (date: SimpleDate) => void;
}

export const LogScreen: React.FC<LogScreenProps> = ({
  today,
  targetDate,
  logs,
  isSaving,
  onChangeDate,
  onSaveLog,
  onDeleteLog,
}) => {
  const existing = logs[dateKey(targetDate)];

  const [flow, setFlow] = useState<FlowLevel>(existing?.flow ?? 'NONE');
  const [symptoms, setSymptoms] = useState<SymptomOption[]>(existing?.symptoms ?? []);
  const [moods, setMoods] = useState<MoodOption[]>(existing?.moods ?? []);
  const [energy, setEnergy] = useState<number>(existing?.energyLevel ?? 3);
  const [sleepHours, setSleepHours] = useState<number>(existing?.sleepHours ?? 7.5);
  const [sleepQuality, setSleepQuality] = useState<number>(existing?.sleepQuality ?? 4);
  const [waterCups, setWaterCups] = useState<number>(existing?.waterCups ?? 6);
  const [note, setNote] = useState<string>(existing?.note ?? '');

  useEffect(() => {
    setFlow(existing?.flow ?? 'NONE');
    setSymptoms(existing?.symptoms ?? []);
    setMoods(existing?.moods ?? []);
    setEnergy(existing?.energyLevel ?? 3);
    setSleepHours(existing?.sleepHours ?? 7.5);
    setSleepQuality(existing?.sleepQuality ?? 4);
    setWaterCups(existing?.waterCups ?? 6);
    setNote(existing?.note ?? '');
  }, [targetDate.year, targetDate.month, targetDate.day, existing]);

  const toggleSymptom = (id: SymptomOption) => {
    setSymptoms((prev) => (prev.includes(id) ? prev.filter((s) => s !== id) : [...prev, id]));
  };

  const toggleMood = (id: MoodOption) => {
    setMoods((prev) => (prev.includes(id) ? prev.filter((m) => m !== id) : [...prev, id]));
  };

  const handleReset = () => {
    setFlow('NONE');
    setSymptoms([]);
    setMoods([]);
    setEnergy(3);
    setSleepHours(7.5);
    setSleepQuality(4);
    setWaterCups(6);
    setNote('');
  };

  const handleSave = () => {
    onSaveLog({
      date: targetDate,
      flow,
      symptoms,
      moods,
      energyLevel: energy,
      sleepHours: Math.round(sleepHours * 10) / 10,
      sleepQuality,
      waterCups,
      note: note.trim(),
    });
  };

  return (
    <div className="screen-scroll fade-in">
      {/* Header */}
      <div className="row w-full">
        <div className="flex-1">
          <h1 className="t-headline-large c-on-bg">تسجيل اليوم</h1>
          <p className="t-body-small c-muted">دوّني كيف تشعرين اليوم لمتابعة إيقاع جسمكِ</p>
        </div>
        {existing && (
          <button
            type="button"
            onClick={() => onDeleteLog(targetDate)}
            className="icon-btn"
            aria-label="مسح سجل اليوم"
            data-testid="log_clear_day_button"
            style={{ color: 'var(--on-surface-variant)' }}
          >
            <Trash2 size={20} />
          </button>
        )}
      </div>

      {/* Date Selector Card */}
      <ClasCard className="clas-card-nav">
        <div className="row-between">
          <button
            type="button"
            className="icon-btn"
            onClick={() => onChangeDate(plusDays(targetDate, -1))}
            aria-label="اليوم السابق"
            data-testid="log_prev_day"
          >
            <ChevronRight size={22} />
          </button>
          <div className="text-center">
            <div className="t-title-small c-on-surface">{formatArabicFull(targetDate)}</div>
            {sameDate(targetDate, today) && (
              <div className="t-label-small c-primary">اليوم الحالي</div>
            )}
          </div>
          <button
            type="button"
            className="icon-btn"
            onClick={() => onChangeDate(plusDays(targetDate, 1))}
            aria-label="اليوم التالي"
            data-testid="log_next_day"
          >
            <ChevronLeft size={22} />
          </button>
        </div>
      </ClasCard>

      {/* Period Flow */}
      <ClasCard>
        <div className="row gap-8">
          <Droplets size={20} color="var(--period)" />
          <h2 className="t-title-medium c-on-surface">تدفق الدورة الشهرية</h2>
        </div>
        <div className="chip-row" style={{ marginTop: 10 }}>
          {FLOW_LEVELS.map((level) => {
            const selected = flow === level.id;
            return (
              <button
                key={level.id}
                type="button"
                onClick={() => setFlow(level.id)}
                className={`filter-chip ${selected ? 'selected-period' : ''}`}
                aria-pressed={selected}
                data-testid={`flow_chip_${level.id.toLowerCase()}`}
              >
                {selected && <Check size={15} />}
                <span>{level.labelAr}</span>
              </button>
            );
          })}
        </div>
      </ClasCard>

      {/* Physical Symptoms */}
      <ClasCard>
        <h2 className="t-title-medium c-on-surface">الأعراض الجسدية</h2>
        <p className="t-body-small c-muted" style={{ marginTop: 2 }}>
          اختاري كل ما تشعرين به اليوم
        </p>
        <div className="chip-row" style={{ marginTop: 10 }}>
          {SYMPTOM_OPTIONS.map((option) => {
            const selected = symptoms.includes(option.id);
            return (
              <button
                key={option.id}
                type="button"
                onClick={() => toggleSymptom(option.id)}
                className={`filter-chip ${selected ? 'selected-container' : ''}`}
                aria-pressed={selected}
                data-testid={`symptom_chip_${option.id}`}
              >
                {option.labelAr}
              </button>
            );
          })}
        </div>
      </ClasCard>

      {/* Mood & Energy */}
      <ClasCard>
        <div className="row gap-8">
          <Zap size={20} color="var(--mood)" />
          <h2 className="t-title-medium c-on-surface">المزاج ومستوى الطاقة</h2>
        </div>
        <div className="chip-row" style={{ marginTop: 10 }}>
          {MOOD_OPTIONS.map((mood) => {
            const selected = moods.includes(mood.id);
            return (
              <button
                key={mood.id}
                type="button"
                onClick={() => toggleMood(mood.id)}
                className={`filter-chip ${selected ? 'selected-tertiary' : ''}`}
                aria-pressed={selected}
                data-testid={`mood_chip_${mood.id}`}
              >
                {mood.labelAr}
              </button>
            );
          })}
        </div>
        <div className="row-between" style={{ marginTop: 16 }}>
          <span className="t-title-small c-on-surface">مستوى الطاقة اليوم</span>
          <PhaseBadgePill
            label={`${energy} / 5`}
            containerColor="var(--secondary-container)"
            contentColor="var(--on-secondary-container)"
          />
        </div>
        <input
          type="range"
          min={1}
          max={5}
          step={1}
          value={energy}
          onChange={(e) => setEnergy(Number(e.target.value))}
          className="clas-slider"
          aria-label="مستوى الطاقة اليوم"
          data-testid="log_energy_slider"
        />
      </ClasCard>

      {/* Sleep & Hydration */}
      <ClasCard>
        <div className="row gap-8">
          <Moon size={20} color="var(--sleep)" />
          <h2 className="t-title-medium c-on-surface">النوم والترطيب</h2>
        </div>

        <div className="col gap-6" style={{ marginTop: 12 }}>
          <div className="row-between">
            <span className="t-body-medium c-on-surface">ساعات النوم</span>
            <div className="row gap-4">
              <button
                type="button"
                className="icon-btn"
                onClick={() => setSleepHours((v) => Math.max(1, v - 0.5))}
                aria-label="إنقاص ساعات النوم"
                data-testid="sleep_minus"
              >
                <Minus size={18} />
              </button>
              <span
                className="t-title-medium c-primary"
                style={{ fontWeight: 700, minWidth: 48, textAlign: 'center' }}
              >
                {Math.round(sleepHours * 10) / 10} س
              </span>
              <button
                type="button"
                className="icon-btn"
                onClick={() => setSleepHours((v) => Math.min(14, v + 0.5))}
                aria-label="زيادة ساعات النوم"
                data-testid="sleep_plus"
              >
                <Plus size={18} />
              </button>
            </div>
          </div>

          <div className="row-between">
            <span className="t-body-medium c-on-surface">جودة النوم</span>
            <div className="row">
              {[1, 2, 3, 4, 5].map((star) => (
                <button
                  key={star}
                  type="button"
                  onClick={() => setSleepQuality(star)}
                  className="icon-btn"
                  style={{ width: 42, height: 42 }}
                  aria-label={`تقييم النوم ${star} من 5`}
                  data-testid={`sleep_star_${star}`}
                >
                  <Star
                    size={22}
                    color={star <= sleepQuality ? 'var(--primary)' : 'var(--outline)'}
                    fill={star <= sleepQuality ? 'var(--primary)' : 'none'}
                  />
                </button>
              ))}
            </div>
          </div>

          <div className="row-between">
            <span className="row gap-6 t-body-medium c-on-surface">
              <GlassWater size={18} color="var(--primary)" />
              <span>أكواب الماء</span>
            </span>
            <div className="row gap-4">
              <button
                type="button"
                className="icon-btn"
                onClick={() => setWaterCups((v) => Math.max(0, v - 1))}
                aria-label="إنقاص الماء"
                data-testid="water_minus"
              >
                <Minus size={18} />
              </button>
              <span
                className="t-title-medium c-primary"
                style={{ fontWeight: 700, minWidth: 32, textAlign: 'center' }}
              >
                {waterCups}
              </span>
              <button
                type="button"
                className="icon-btn"
                onClick={() => setWaterCups((v) => Math.min(20, v + 1))}
                aria-label="زيادة الماء"
                data-testid="water_plus"
              >
                <Plus size={18} />
              </button>
            </div>
          </div>
        </div>
      </ClasCard>

      {/* Notes */}
      <ClasCard>
        <h2 className="t-title-medium c-on-surface">ملاحظة شخصية</h2>
        <div style={{ marginTop: 8 }}>
          <textarea
            value={note}
            onChange={(e) => setNote(e.target.value)}
            placeholder="اكتبي شعوركِ أو أي ملاحظة لطيفة لهذا اليوم..."
            className="clas-textarea"
            data-testid="log_note_input"
          />
        </div>
      </ClasCard>

      {/* Save Action */}
      <div>
        {isSaving ? (
          <div
            className="clas-btn-primary w-full"
            style={{ pointerEvents: 'none' }}
            aria-live="polite"
          >
            <span className="spinner" />
            <span>جارٍ الحفظ...</span>
          </div>
        ) : (
          <ClasPrimaryButton
            text="حفظ سجل اليوم"
            icon={<Check size={18} />}
            onClick={handleSave}
            className="w-full"
            testId="log_save_button"
          />
        )}
        <div className="row" style={{ justifyContent: 'center', marginTop: 6 }}>
          <button
            type="button"
            onClick={handleReset}
            className="clas-btn-text"
            style={{ color: 'var(--on-surface-variant)' }}
          >
            إعادة تعيين الحقول
          </button>
        </div>
      </div>

      <WellnessDisclaimerBanner />
    </div>
  );
};
