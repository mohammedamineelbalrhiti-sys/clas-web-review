// Faithful TypeScript port of ClasModels.kt

export const ARABIC_MONTHS = [
  'يناير',
  'فبراير',
  'مارس',
  'أبريل',
  'مايو',
  'يونيو',
  'يوليو',
  'أغسطس',
  'سبتمبر',
  'أكتوبر',
  'نوفمبر',
  'ديسمبر',
] as const;

export const ARABIC_WEEKDAYS = [
  'السبت',
  'الأحد',
  'الاثنين',
  'الثلاثاء',
  'الأربعاء',
  'الخميس',
  'الجمعة',
] as const;

export const ARABIC_WEEKDAYS_SHORT = ['س', 'ح', 'ن', 'ث', 'ر', 'خ', 'ج'] as const;

export interface SimpleDate {
  year: number;
  month: number; // 1..12
  day: number; // 1..31
}

export function dateKey(d: SimpleDate): string {
  return `${d.year}-${String(d.month).padStart(2, '0')}-${String(d.day).padStart(2, '0')}`;
}

export function parseDateKey(key: string): SimpleDate {
  const [y, m, d] = key.split('-').map(Number);
  return { year: y, month: m, day: d };
}

export function todayDate(): SimpleDate {
  const now = new Date();
  return {
    year: now.getFullYear(),
    month: now.getMonth() + 1,
    day: now.getDate(),
  };
}

function toNoonDate(d: SimpleDate): Date {
  return new Date(d.year, d.month - 1, d.day, 12, 0, 0, 0);
}

export function plusDays(d: SimpleDate, days: number): SimpleDate {
  const dt = toNoonDate(d);
  dt.setDate(dt.getDate() + days);
  return { year: dt.getFullYear(), month: dt.getMonth() + 1, day: dt.getDate() };
}

export function daysUntil(from: SimpleDate, to: SimpleDate): number {
  const diffMs = toNoonDate(to).getTime() - toNoonDate(from).getTime();
  return Math.round(diffMs / 86_400_000);
}

export function sameDate(a: SimpleDate, b: SimpleDate): boolean {
  return a.year === b.year && a.month === b.month && a.day === b.day;
}

export function compareDates(a: SimpleDate, b: SimpleDate): number {
  if (a.year !== b.year) return a.year - b.year;
  if (a.month !== b.month) return a.month - b.month;
  return a.day - b.day;
}

/** 0 = Saturday .. 6 = Friday (Arabic week ordering) */
export function arabicWeekdayIndex(d: SimpleDate): number {
  const jsDow = toNoonDate(d).getDay(); // Sun=0 .. Sat=6
  return jsDow === 6 ? 0 : jsDow + 1;
}

export function arabicWeekdayName(d: SimpleDate): string {
  return ARABIC_WEEKDAYS[arabicWeekdayIndex(d)];
}

export function arabicWeekdayShort(d: SimpleDate): string {
  return ARABIC_WEEKDAYS_SHORT[arabicWeekdayIndex(d)];
}

export function arabicMonthName(month: number): string {
  return ARABIC_MONTHS[Math.max(0, Math.min(11, month - 1))];
}

export function formatArabicShort(d: SimpleDate): string {
  return `${d.day} ${arabicMonthName(d.month)}`;
}

export function formatArabicFull(d: SimpleDate): string {
  return `${arabicWeekdayName(d)}، ${d.day} ${arabicMonthName(d.month)} ${d.year}`;
}

export function daysInMonth(year: number, month: number): number {
  return new Date(year, month, 0).getDate();
}

export function monthOffset(
  baseYear: number,
  baseMonth: number,
  deltaMonths: number
): { year: number; month: number } {
  const dt = new Date(baseYear, baseMonth - 1 + deltaMonths, 1, 12, 0, 0, 0);
  return { year: dt.getFullYear(), month: dt.getMonth() + 1 };
}

export type FlowLevel = 'NONE' | 'SPOTTING' | 'LIGHT' | 'MEDIUM' | 'HEAVY';

export const FLOW_LEVELS: { id: FlowLevel; labelAr: string; score: number }[] = [
  { id: 'NONE', labelAr: 'بدون', score: 0 },
  { id: 'SPOTTING', labelAr: 'تبقيع خفيف', score: 1 },
  { id: 'LIGHT', labelAr: 'خفيف', score: 2 },
  { id: 'MEDIUM', labelAr: 'متوسط', score: 3 },
  { id: 'HEAVY', labelAr: 'غزير', score: 4 },
];

export function flowLabelAr(flow: FlowLevel): string {
  return FLOW_LEVELS.find((f) => f.id === flow)?.labelAr ?? 'بدون';
}

export type CyclePhase = 'MENSTRUAL' | 'FOLLICULAR' | 'FERTILE' | 'OVULATION' | 'LUTEAL';

export const CYCLE_PHASES: Record<
  CyclePhase,
  { id: CyclePhase; titleAr: string; subtitleAr: string; tipAr: string }
> = {
  MENSTRUAL: {
    id: 'MENSTRUAL',
    titleAr: 'المرحلة الحيضية',
    subtitleAr: 'وقت للراحة والدفء والعناية اللطيفة',
    tipAr: 'احرصي على شرب مشروبات دافئة وأخذ قسط إضافي من النوم المريح.',
  },
  FOLLICULAR: {
    id: 'FOLLICULAR',
    titleAr: 'المرحلة الجريبية',
    subtitleAr: 'طاقتكِ تتجدد وصفاؤكِ الذهني يرتفع',
    tipAr: 'وقت مثالي للبدايات الجديدة والتمارين الخفيفة إلى المتوسطة.',
  },
  FERTILE: {
    id: 'FERTILE',
    titleAr: 'نافذة الخصوبة',
    subtitleAr: 'ذروة الحيوية والإشراقة الطبيعية',
    tipAr: 'حافظي على ترطيب جسمكِ وراقبي إشارات جسمكِ اليومية بهدوء.',
  },
  OVULATION: {
    id: 'OVULATION',
    titleAr: 'يوم الإباضة المتوقع',
    subtitleAr: 'تقدير توعوي بناءً على متوسط دورتكِ',
    tipAr: 'قد تلاحظين ارتفاعاً في الطاقة والثقة. تذكّري أن الموعد تقديري.',
  },
  LUTEAL: {
    id: 'LUTEAL',
    titleAr: 'المرحلة الأصفريّة',
    subtitleAr: 'وقت الهدوء والتوازن واللطف مع الذات',
    tipAr: 'قلّلي الكافيين مساءً وأضيفي أطعمة غنية بالمغنيسيوم والنوم العميق.',
  },
};

export type SymptomOption =
  | 'cramps'
  | 'headache'
  | 'bloating'
  | 'fatigue'
  | 'backache'
  | 'tender'
  | 'acne'
  | 'cravings'
  | 'insomnia'
  | 'nausea';

export const SYMPTOM_OPTIONS: { id: SymptomOption; labelAr: string }[] = [
  { id: 'cramps', labelAr: 'تقلّصات' },
  { id: 'headache', labelAr: 'صداع' },
  { id: 'bloating', labelAr: 'انتفاخ' },
  { id: 'fatigue', labelAr: 'إرهاق' },
  { id: 'backache', labelAr: 'ألم أسفل الظهر' },
  { id: 'tender', labelAr: 'حساسية الصدر' },
  { id: 'acne', labelAr: 'بثور خفيفة' },
  { id: 'cravings', labelAr: 'رغبة بحلويات' },
  { id: 'insomnia', labelAr: 'أرق' },
  { id: 'nausea', labelAr: 'غثيان خفيف' },
];

export function symptomLabelAr(id: SymptomOption): string {
  return SYMPTOM_OPTIONS.find((s) => s.id === id)?.labelAr ?? id;
}

export type MoodOption =
  | 'calm'
  | 'happy'
  | 'energetic'
  | 'sensitive'
  | 'anxious'
  | 'tired'
  | 'focused'
  | 'grateful';

export const MOOD_OPTIONS: { id: MoodOption; labelAr: string }[] = [
  { id: 'calm', labelAr: 'هادئة' },
  { id: 'happy', labelAr: 'مشرقة' },
  { id: 'energetic', labelAr: 'نشيطة' },
  { id: 'sensitive', labelAr: 'حساسة' },
  { id: 'anxious', labelAr: 'متوترة' },
  { id: 'tired', labelAr: 'متعبة' },
  { id: 'focused', labelAr: 'مركّزة' },
  { id: 'grateful', labelAr: 'ممتنّة' },
];

export function moodLabelAr(id: MoodOption): string {
  return MOOD_OPTIONS.find((m) => m.id === id)?.labelAr ?? id;
}

export type CalendarLayer = 'PERIODS' | 'FERTILE' | 'SYMPTOMS';

export const CALENDAR_LAYERS: { id: CalendarLayer; labelAr: string }[] = [
  { id: 'PERIODS', labelAr: 'الدورة' },
  { id: 'FERTILE', labelAr: 'الخصوبة' },
  { id: 'SYMPTOMS', labelAr: 'الأعراض' },
];

export interface DailyLog {
  date: SimpleDate;
  flow: FlowLevel;
  symptoms: SymptomOption[];
  moods: MoodOption[];
  energyLevel: number; // 1..5
  sleepHours: number;
  sleepQuality: number; // 1..5
  waterCups: number;
  note: string;
}

export function createEmptyLog(date: SimpleDate): DailyLog {
  return {
    date,
    flow: 'NONE',
    symptoms: [],
    moods: [],
    energyLevel: 3,
    sleepHours: 7.5,
    sleepQuality: 4,
    waterCups: 6,
    note: '',
  };
}

export function logHasContent(log: DailyLog | undefined): boolean {
  if (!log) return false;
  return (
    log.flow !== 'NONE' ||
    log.symptoms.length > 0 ||
    log.moods.length > 0 ||
    log.note.trim().length > 0
  );
}

export interface CycleRecord {
  startDate: SimpleDate;
  periodLength: number;
  cycleLength: number;
}

export interface CycleSummary {
  currentDay: number;
  averageCycleLength: number;
  averagePeriodLength: number;
  daysUntilNextPeriod: number;
  nextPeriodDate: SimpleDate;
  fertileStart: SimpleDate;
  fertileEnd: SimpleDate;
  ovulationDate: SimpleDate;
  currentPhase: CyclePhase;
  phaseProgress: number;
  periodDateKeys: Set<string>;
  predictedPeriodDateKeys: Set<string>;
  fertileDateKeys: Set<string>;
  ovulationDateKeys: Set<string>;
  cycleHistory: CycleRecord[];
  lastPeriodStart: SimpleDate;
}

export function phaseForDate(summary: CycleSummary, date: SimpleDate): CyclePhase {
  const k = dateKey(date);
  if (summary.periodDateKeys.has(k) || summary.predictedPeriodDateKeys.has(k)) {
    return 'MENSTRUAL';
  }
  if (summary.ovulationDateKeys.has(k)) return 'OVULATION';
  if (summary.fertileDateKeys.has(k)) return 'FERTILE';
  const dayInCycle = (Math.abs(daysUntil(summary.lastPeriodStart, date)) % summary.averageCycleLength) + 1;
  return dayInCycle < 14 ? 'FOLLICULAR' : 'LUTEAL';
}

export function fertilityLevelLabelAr(phase: CyclePhase): string {
  switch (phase) {
    case 'OVULATION':
      return 'مرتفعة جداً (تقديرياً)';
    case 'FERTILE':
      return 'مرتفعة (تقديرياً)';
    case 'FOLLICULAR':
      return 'متوسطة';
    case 'LUTEAL':
    case 'MENSTRUAL':
      return 'منخفضة';
  }
}

export interface PregnancyWeekInfo {
  week: number;
  trimesterAr: string;
  sizeComparisonAr: string;
  lengthCmAr: string;
  titleAr: string;
  summaryAr: string;
  selfCareTipAr: string;
  milestones: string[];
}

export type ArticleCategory =
  | 'ALL'
  | 'CYCLE'
  | 'NUTRITION'
  | 'SLEEP'
  | 'FERTILITY'
  | 'PREGNANCY'
  | 'MINDFULNESS';

export const ARTICLE_CATEGORIES: { id: ArticleCategory; labelAr: string }[] = [
  { id: 'ALL', labelAr: 'الكل' },
  { id: 'CYCLE', labelAr: 'علوم الدورة' },
  { id: 'NUTRITION', labelAr: 'التغذية' },
  { id: 'SLEEP', labelAr: 'النوم والراحة' },
  { id: 'FERTILITY', labelAr: 'الخصوبة' },
  { id: 'PREGNANCY', labelAr: 'الحمل' },
  { id: 'MINDFULNESS', labelAr: 'الهدوء النفسي' },
];

export function articleCategoryLabelAr(cat: ArticleCategory): string {
  return ARTICLE_CATEGORIES.find((c) => c.id === cat)?.labelAr ?? cat;
}

export interface HealthArticle {
  id: string;
  titleAr: string;
  summaryAr: string;
  category: ArticleCategory;
  readMinutes: number;
  isHero?: boolean;
  useAlternateArt?: boolean;
  sections: { heading: string; body: string }[];
  isBookmarked?: boolean;
}

export interface HealthInsight {
  id: string;
  tagAr: string;
  titleAr: string;
  bodyAr: string;
  metricBadgeAr: string;
}

export type SubscriptionPlan = 'FREE' | 'MONTHLY' | 'ANNUAL';

export const SUBSCRIPTION_PLANS: {
  id: SubscriptionPlan;
  labelAr: string;
  priceAr: string;
  billingNoteAr: string;
}[] = [
  {
    id: 'FREE',
    labelAr: 'الأساسية',
    priceAr: 'مجاناً',
    billingNoteAr: 'التتبع اليومي والتقويم والملخصات الأساسية',
  },
  {
    id: 'MONTHLY',
    labelAr: 'CLAS Plus الشهري',
    priceAr: '29 ر.س / شهرياً',
    billingNoteAr: 'مرن ويمكن الإلغاء في أي وقت (معاينة فقط)',
  },
  {
    id: 'ANNUAL',
    labelAr: 'CLAS Plus السنوي',
    priceAr: '199 ر.س / سنوياً',
    billingNoteAr: 'توفير 42% مع تقارير شاملة (معاينة فقط)',
  },
];

export function subscriptionPlanInfo(id: SubscriptionPlan) {
  return SUBSCRIPTION_PLANS.find((p) => p.id === id) ?? SUBSCRIPTION_PLANS[2];
}

export interface AppPreferences {
  isDarkTheme: boolean;
  isPregnancyMode: boolean;
  pregnancyWeek: number;
  remindersEnabled: boolean;
  selectedPlan: SubscriptionPlan;
}

export const DEFAULT_PREFERENCES: AppPreferences = {
  isDarkTheme: false,
  isPregnancyMode: false,
  pregnancyWeek: 18,
  remindersEnabled: true,
  selectedPlan: 'ANNUAL',
};

export type AppRoute =
  | 'today'
  | 'calendar'
  | 'log'
  | 'learn'
  | 'profile'
  | 'fertility'
  | 'insights'
  | 'statistics'
  | 'pregnancy'
  | 'privacy'
  | 'subscription'
  | 'article';

export const WELLNESS_DISCLAIMER =
  'هذا التطبيق للأغراض التوعوية والتتبع الشخصي فقط ولا يُغني عن استشارة الطبيب المختص.';

export const SYNTHETIC_DATA_NOTICE =
  'بيانات تجريبية محلية للعرض فقط — لا يتم الاتصال بأي قاعدة بيانات صحية حقيقية.';
