// Faithful TypeScript port of SeededCycleRepository.kt
import {
  compareDates,
  dateKey,
  daysUntil,
  plusDays,
  symptomLabelAr,
  todayDate,
  type CycleRecord,
  type CycleSummary,
  type DailyLog,
  type FlowLevel,
  type HealthArticle,
  type HealthInsight,
  type MoodOption,
  type PregnancyWeekInfo,
  type SimpleDate,
  type SymptomOption,
} from './models';

export function buildInitialLogs(referenceToday: SimpleDate = todayDate()): Record<string, DailyLog> {
  const logs: Record<string, DailyLog> = {};
  const cycleLengths = [28, 29, 27, 28, 30, 28];
  let cursor = plusDays(referenceToday, -10);
  const starts: SimpleDate[] = [cursor];
  for (const len of [...cycleLengths].reverse()) {
    cursor = plusDays(cursor, -len);
    starts.push(cursor);
  }

  starts.forEach((start, idx) => {
    const periodLen = idx % 2 === 0 ? 5 : 4;
    for (let d = 0; d < periodLen; d++) {
      const date = plusDays(start, d);
      const flow: FlowLevel =
        d === 0 ? 'MEDIUM' : d === 1 ? 'HEAVY' : d === 2 ? 'MEDIUM' : d === 3 ? 'LIGHT' : 'SPOTTING';
      const symptoms: SymptomOption[] =
        d === 0
          ? ['cramps', 'fatigue']
          : d === 1
          ? ['cramps', 'backache', 'bloating']
          : d === 2
          ? ['headache']
          : [];
      const moods: MoodOption[] = d <= 1 ? ['tired', 'sensitive'] : ['calm'];

      logs[dateKey(date)] = {
        date,
        flow,
        symptoms,
        moods,
        energyLevel: d <= 1 ? 2 : 3,
        sleepHours: d <= 1 ? 6.5 : 7.5,
        sleepQuality: d <= 1 ? 3 : 4,
        waterCups: d <= 1 ? 5 : 7,
        note:
          idx === 0 && d === 0
            ? 'بدأت الدورة بهدوء هذا الشهر، مشروب البابونج ساعدني كثيراً.'
            : '',
      };
    }
  });

  const recentDays: DailyLog[] = [
    {
      date: plusDays(referenceToday, -5),
      flow: 'NONE',
      symptoms: [],
      moods: ['calm', 'grateful'],
      energyLevel: 3,
      sleepHours: 7.5,
      sleepQuality: 4,
      waterCups: 7,
      note: 'مشي هادئ لمدة 25 دقيقة في المساء.',
    },
    {
      date: plusDays(referenceToday, -4),
      flow: 'NONE',
      symptoms: [],
      moods: ['happy', 'focused'],
      energyLevel: 4,
      sleepHours: 8.0,
      sleepQuality: 5,
      waterCups: 8,
      note: '',
    },
    {
      date: plusDays(referenceToday, -3),
      flow: 'NONE',
      symptoms: ['headache'],
      moods: ['focused'],
      energyLevel: 4,
      sleepHours: 7.0,
      sleepQuality: 4,
      waterCups: 6,
      note: '',
    },
    {
      date: plusDays(referenceToday, -2),
      flow: 'NONE',
      symptoms: [],
      moods: ['energetic', 'happy'],
      energyLevel: 5,
      sleepHours: 8.2,
      sleepQuality: 5,
      waterCups: 9,
      note: 'نوم ممتاز وطاقة رائعة طوال اليوم.',
    },
    {
      date: plusDays(referenceToday, -1),
      flow: 'NONE',
      symptoms: [],
      moods: ['calm', 'happy'],
      energyLevel: 4,
      sleepHours: 7.8,
      sleepQuality: 4,
      waterCups: 8,
      note: '',
    },
    {
      date: referenceToday,
      flow: 'NONE',
      symptoms: [],
      moods: ['calm', 'energetic'],
      energyLevel: 4,
      sleepHours: 7.8,
      sleepQuality: 4,
      waterCups: 7,
      note: 'شعور متوازن وصباح مشرق.',
    },
  ];
  recentDays.forEach((log) => {
    logs[dateKey(log.date)] = log;
  });

  const lastLuteal = plusDays(referenceToday, -14);
  logs[dateKey(lastLuteal)] = {
    date: lastLuteal,
    flow: 'NONE',
    symptoms: ['bloating', 'cravings', 'fatigue'],
    moods: ['sensitive', 'tired'],
    energyLevel: 2,
    sleepHours: 6.2,
    sleepQuality: 3,
    waterCups: 5,
    note: '',
  };

  const lastLuteal2 = plusDays(referenceToday, -12);
  logs[dateKey(lastLuteal2)] = {
    date: lastLuteal2,
    flow: 'NONE',
    symptoms: ['insomnia', 'acne'],
    moods: ['anxious'],
    energyLevel: 2,
    sleepHours: 5.8,
    sleepQuality: 2,
    waterCups: 6,
    note: '',
  };

  return logs;
}

export function computeSummary(
  logs: Record<string, DailyLog>,
  referenceToday: SimpleDate = todayDate()
): CycleSummary {
  const flowDates = Object.values(logs)
    .filter((l) => l.flow !== 'NONE')
    .map((l) => l.date)
    .sort(compareDates);

  const periodStarts: SimpleDate[] = [];
  let prevDate: SimpleDate | null = null;
  const groupLengths: number[] = [];
  let currentLen = 0;

  for (const d of flowDates) {
    if (prevDate === null || daysUntil(prevDate, d) > 3) {
      if (currentLen > 0) groupLengths.push(currentLen);
      periodStarts.push(d);
      currentLen = 1;
    } else {
      currentLen += Math.max(1, daysUntil(prevDate, d));
    }
    prevDate = d;
  }
  if (currentLen > 0) groupLengths.push(currentLen);

  const fallbackStart = plusDays(referenceToday, -10);
  const lastPeriodStart = periodStarts[periodStarts.length - 1] ?? fallbackStart;

  const cycleLengths: number[] = [];
  for (let i = 1; i < periodStarts.length; i++) {
    const len = daysUntil(periodStarts[i - 1], periodStarts[i]);
    if (len >= 18 && len <= 45) cycleLengths.push(len);
  }

  const avgCycle =
    cycleLengths.length > 0
      ? Math.round(cycleLengths.reduce((a, b) => a + b, 0) / cycleLengths.length)
      : 28;
  const avgPeriod =
    groupLengths.length > 0
      ? Math.min(8, Math.max(2, Math.round(groupLengths.reduce((a, b) => a + b, 0) / groupLengths.length)))
      : 5;

  const last6Starts = periodStarts.slice(-6);
  const last6Groups = groupLengths.slice(-6);
  const history: CycleRecord[] = last6Starts.map((start, idx) => {
    const len =
      idx < last6Starts.length - 1
        ? Math.min(42, Math.max(20, daysUntil(start, last6Starts[idx + 1])))
        : avgCycle;
    const pLen = Math.min(8, Math.max(2, last6Groups[idx] ?? avgPeriod));
    return { startDate: start, periodLength: pLen, cycleLength: len };
  });

  const currentDayRaw = daysUntil(lastPeriodStart, referenceToday) + 1;
  const currentDay = currentDayRaw >= 1 ? currentDayRaw : 1;

  let nextPeriodStart = plusDays(lastPeriodStart, avgCycle);
  while (compareDates(nextPeriodStart, referenceToday) <= 0) {
    nextPeriodStart = plusDays(nextPeriodStart, avgCycle);
  }
  const daysUntilNext = Math.max(0, daysUntil(referenceToday, nextPeriodStart));

  const ovulationDate = plusDays(nextPeriodStart, -14);
  const fertileStart = plusDays(ovulationDate, -4);
  const fertileEnd = plusDays(ovulationDate, 1);

  const periodDateKeys = new Set<string>(flowDates.map(dateKey));
  const predictedPeriodDateKeys = new Set<string>();
  const fertileDateKeys = new Set<string>();
  const ovulationDateKeys = new Set<string>();

  for (let c = 0; c <= 2; c++) {
    const pStart = plusDays(lastPeriodStart, avgCycle * (c + 1));
    for (let d = 0; d < avgPeriod; d++) {
      predictedPeriodDateKeys.add(dateKey(plusDays(pStart, d)));
    }
    const ov = plusDays(pStart, -14);
    ovulationDateKeys.add(dateKey(ov));
    for (let d = -4; d <= 1; d++) {
      fertileDateKeys.add(dateKey(plusDays(ov, d)));
    }
  }

  const currentOv = plusDays(lastPeriodStart, avgCycle - 14);
  ovulationDateKeys.add(dateKey(currentOv));
  for (let d = -4; d <= 1; d++) {
    fertileDateKeys.add(dateKey(plusDays(currentOv, d)));
  }

  const todayKey = dateKey(referenceToday);
  const currentPhase = periodDateKeys.has(todayKey)
    ? 'MENSTRUAL'
    : compareDates(referenceToday, ovulationDate) === 0
    ? 'OVULATION'
    : compareDates(referenceToday, fertileStart) >= 0 && compareDates(referenceToday, fertileEnd) <= 0
    ? 'FERTILE'
    : currentDay < avgCycle - 14
    ? 'FOLLICULAR'
    : 'LUTEAL';

  const phaseProgress = Math.min(1, Math.max(0.03, (currentDay - 1) / avgCycle));

  return {
    currentDay,
    averageCycleLength: avgCycle,
    averagePeriodLength: avgPeriod,
    daysUntilNextPeriod: daysUntilNext,
    nextPeriodDate: nextPeriodStart,
    fertileStart,
    fertileEnd,
    ovulationDate,
    currentPhase,
    phaseProgress,
    periodDateKeys,
    predictedPeriodDateKeys,
    fertileDateKeys,
    ovulationDateKeys,
    cycleHistory: history,
    lastPeriodStart,
  };
}

export function buildInsights(
  logs: Record<string, DailyLog>,
  summary: CycleSummary
): HealthInsight[] {
  const values = Object.values(logs);
  if (values.length === 0) return [];

  const avgSleep =
    Math.round((values.reduce((acc, l) => acc + l.sleepHours, 0) / values.length) * 10) / 10;
  const avgEnergy =
    Math.round((values.reduce((acc, l) => acc + l.energyLevel, 0) / values.length) * 10) / 10;

  const counts = new Map<SymptomOption, number>();
  values.forEach((l) => {
    l.symptoms.forEach((s) => counts.set(s, (counts.get(s) ?? 0) + 1));
  });
  let topSymptom: SymptomOption | null = null;
  let topCount = 0;
  counts.forEach((c, sym) => {
    if (c > topCount) {
      topCount = c;
      topSymptom = sym;
    }
  });

  const list: HealthInsight[] = [
    {
      id: 'regularity',
      tagAr: 'انتظام الدورة',
      titleAr: 'إيقاع دورتكِ مستقر بشكل مطمئن',
      bodyAr: `تتراوح دوراتكِ التجريبية حول ${summary.averageCycleLength} يوماً بمتوسط ${summary.averagePeriodLength} أيام للحيض، ما يساعد على تحسين التقديرات التوعوية القادمة.`,
      metricBadgeAr: `${summary.averageCycleLength} يوماً`,
    },
    {
      id: 'sleep',
      tagAr: 'نمط النوم',
      titleAr: 'متوسط نومكِ في تحسن ملحوظ',
      bodyAr: `سجّلتِ متوسط ${avgSleep} ساعة نوم في الليلة. تميل جودة النوم للارتفاع خلال المرحلة الجريبية عندما تهدأ التقلّصات.`,
      metricBadgeAr: `${avgSleep} س`,
    },
    {
      id: 'energy',
      tagAr: 'الطاقة والمزاج',
      titleAr: 'ذروة نشاطكِ تقترب خلال الأيام القادمة',
      bodyAr: `متوسط طاقتكِ المسجّل هو ${avgEnergy} من 5. يمكنكِ استغلال هذا الأسبوع للمهام الإبداعية أو المشي المنشّط.`,
      metricBadgeAr: `${avgEnergy} / 5`,
    },
  ];

  if (topSymptom) {
    list.push({
      id: 'symptom',
      tagAr: 'الأعراض المتكررة',
      titleAr: `أكثر عرض سجّلته: ${symptomLabelAr(topSymptom)}`,
      bodyAr:
        'تكرار تسجيل الأعراض يساعدكِ على ملاحظة الأنماط المرتبطة بكل مرحلة ومشاركتها مع طبيبتكِ عند الحاجة.',
      metricBadgeAr: symptomLabelAr(topSymptom),
    });
  }

  return list;
}

export function buildArticles(): HealthArticle[] {
  return [
    {
      id: 'art_cycle_phases',
      titleAr: 'دليلكِ الهادئ لفهم مراحل الدورة الشهرية الأربع',
      summaryAr:
        'تعرّفي على كيف تتغيّر طاقتكِ ومزاجكِ واحتياجات جسمكِ من اليوم الأول وحتى بداية الدورة الجديدة.',
      category: 'CYCLE',
      readMinutes: 4,
      isHero: true,
      sections: [
        {
          heading: 'ما هي مراحل الدورة؟',
          body: 'تمرّ الدورة الشهرية الطبيعية بأربع مراحل متناغمة: الحيضية، والجريبية، والإباضة، والأصفريّة. فهم كل مرحلة يمنحكِ مساحة أوسع للتعامل مع نفسكِ بلطف ووعي.',
        },
        {
          heading: 'المرحلة الجريبية: طاقة تتجدد',
          body: 'بعد انتهاء أيام الحيض، تبدأ الطاقة والتركيز في الارتفاع تدريجياً، وقد تجدين رغبة أكبر في التخطيط أو الحركة الخفيفة.',
        },
        {
          heading: 'متى تستشيرين المختصة؟',
          body: 'إذا لاحظتِ تغيّرات مفاجئة أو ألماً يعيق يومكِ، فتُعدّ استشارة طبيبة النساء الخيار الأمثل والأكثر أماناً.',
        },
      ],
    },
    {
      id: 'art_sleep_luteal',
      titleAr: 'طقوس نوم دافئة للأيام التي تسبق دورتكِ',
      summaryAr: 'خطوات بسيطة لتهدئة التوتر الليلي وتحسين عمق النوم في المرحلة الأصفريّة.',
      category: 'SLEEP',
      readMinutes: 3,
      useAlternateArt: true,
      sections: [
        {
          heading: 'لماذا يتأثر النوم أحياناً؟',
          body: 'تغيّر حرارة الجسم وتقلّب المزاج الخفيف قبل الدورة قد يجعل الاستغراق في النوم أبطأ لبعض النساء.',
        },
        {
          heading: 'روتين مسائي لطيف',
          body: 'جرّبي إطفاء الشاشات الساطعة قبل النوم بنصف ساعة، مع كوب دافئ خالٍ من الكافيين وتنفس بطيء لخمس دقائق.',
        },
      ],
    },
    {
      id: 'art_nutrition_balance',
      titleAr: 'أطعمة وردية وغنية بالمغنيسيوم لتخفيف الإرهاق',
      summaryAr: 'أفكار وجبات خفيفة ومتوازنة تدعم راحتكِ اليومية دون أنظمة غذائية قاسية.',
      category: 'NUTRITION',
      readMinutes: 5,
      useAlternateArt: false,
      sections: [
        {
          heading: 'الترطيب أولاً',
          body: 'شرب الماء بانتظام والمشروبات العشبية الدافئة قد يساعد على تخفيف الشعور بالانتفاخ خلال الأسبوع الأخير من الدورة.',
        },
        {
          heading: 'عناصر داعمة',
          body: 'المكسرات غير المملحة، والشوفان، والتوت، والخضروات الورقية تضيف توازناً لطيفاً لوجباتكِ اليومية.',
        },
      ],
    },
    {
      id: 'art_fertility_basics',
      titleAr: 'كيف تقرئين نافذة الخصوبة التقديرية بوعي؟',
      summaryAr: 'معلومات توعوية حول فترة الخصوبة ولماذا تبقى التوقعات الرقمية إرشادية فقط.',
      category: 'FERTILITY',
      readMinutes: 4,
      useAlternateArt: true,
      sections: [
        {
          heading: 'طبيعة التقدير الرقمي',
          body: 'تعتمد تطبيقات التتبع على متوسطات الدورات السابقة، لكن موعد الإباضة قد يتأثر بالتوتر أو السفر أو تغيّر النوم.',
        },
        {
          heading: 'تذكير هام',
          body: 'هذا التطبيق لا يُستخدم وسيلةً لمنع الحمل أو بديلاً عن التقييم الطبي المتخصص.',
        },
      ],
    },
    {
      id: 'art_pregnancy_calm',
      titleAr: 'العناية بنفسكِ خلال الثلث الثاني من الحمل',
      summaryAr: 'أفكار عملية للراحة الجسدية والمتابعة الهادئة مع الطبيب في مرحلة الازدهار.',
      category: 'PREGNANCY',
      readMinutes: 4,
      useAlternateArt: false,
      sections: [
        {
          heading: 'طاقة أكثر استقراراً',
          body: 'تشعر كثير من الأمهات بتحسن في النشاط وتراجع الغثيان الصباحي مع بداية الثلث الثاني.',
        },
        {
          heading: 'الاستماع لإشارات الجسم',
          body: 'احرصي على مواعيد المتابعة الدورية واستشيري طبيبكِ حول أي أعراض جديدة.',
        },
      ],
    },
    {
      id: 'art_mindfulness',
      titleAr: 'خمس دقائق من التنفس الهادئ لتصفية الذهن',
      summaryAr: 'تمرين بسيط يساعد على خفض التوتر وتجديد حضوركِ الذهني في أي وقت من اليوم.',
      category: 'MINDFULNESS',
      readMinutes: 3,
      useAlternateArt: true,
      sections: [
        {
          heading: 'تقنية ٤-٤-٦',
          body: 'استنشقي ببطء لأربع ثوانٍ، احبسي أنفاسكِ برفق لأربع ثوانٍ، ثم أطلقي الزفير لست ثوانٍ مع إرخاء الكتفين.',
        },
      ],
    },
  ];
}

export function pregnancyInfoForWeek(week: number): PregnancyWeekInfo {
  const w = Math.min(40, Math.max(4, week));
  const trimesterAr = w <= 13 ? 'الثلث الأول' : w <= 27 ? 'الثلث الثاني' : 'الثلث الثالث';
  const [sizeComparisonAr, lengthCmAr] =
    w <= 8
      ? ['توتة صغيرة', '1.6 سم']
      : w <= 12
      ? ['ليمونة خضراء', '5.4 سم']
      : w <= 16
      ? ['ثمرة أفوكادو', '11.6 سم']
      : w <= 20
      ? ['ثمرة مانجو', '16.4 سم']
      : w <= 24
      ? ['حبة رمان كبيرة', '30 سم']
      : w <= 28
      ? ['ثمرة جوز هند', '37.6 سم']
      : w <= 34
      ? ['ثمرة أناناس', '45 سم']
      : ['بطيخة ناعمة', '50 سم'];

  return {
    week: w,
    trimesterAr,
    sizeComparisonAr,
    lengthCmAr,
    titleAr: `الأسبوع ${w} من رحلة الحمل`,
    summaryAr: `معلومات عامة وتوعوية مخصصة للأسبوع ${w}. ينمو طفلكِ بهدوء ويبلغ حجمه تقريباً حجم ${sizeComparisonAr} (طول تقديري ${lengthCmAr}).`,
    selfCareTipAr:
      'خصّصي لحظات يومية للراحة وشرب الماء وتدوين أسئلتكِ لزيارة الطبيبة القادمة.',
    milestones: [
      'حجز أو مراجعة موعد المتابعة الدورية',
      'تدوين مستوى النوم والراحة هذا الأسبوع',
      'شرب 8 أكواب ماء يومياً والانتباه للترطيب',
      'مشاركة أي أعراض جديدة مع طبيبتكِ المختصة',
    ],
  };
}
