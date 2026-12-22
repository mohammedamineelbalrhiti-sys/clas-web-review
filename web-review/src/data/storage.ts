import {
  DEFAULT_PREFERENCES,
  type AppPreferences,
  type DailyLog,
} from './models';
import { buildInitialLogs } from './seededRepository';

const STORAGE_KEYS = {
  LOGS: 'clas_web_review_logs_v1',
  PREFS: 'clas_web_review_prefs_v1',
  BOOKMARKS: 'clas_web_review_bookmarks_v1',
  MILESTONES: 'clas_web_review_milestones_v1',
};

export function loadStoredLogs(): Record<string, DailyLog> {
  try {
    const raw = localStorage.getItem(STORAGE_KEYS.LOGS);
    if (!raw) return buildInitialLogs();
    const parsed = JSON.parse(raw) as Record<string, DailyLog>;
    return parsed && typeof parsed === 'object' ? parsed : buildInitialLogs();
  } catch {
    return buildInitialLogs();
  }
}

export function saveStoredLogs(logs: Record<string, DailyLog>): void {
  try {
    localStorage.setItem(STORAGE_KEYS.LOGS, JSON.stringify(logs));
  } catch {
    // ignore storage quota failures in private browsing
  }
}

export function loadStoredPreferences(): AppPreferences {
  try {
    const raw = localStorage.getItem(STORAGE_KEYS.PREFS);
    if (!raw) return DEFAULT_PREFERENCES;
    return { ...DEFAULT_PREFERENCES, ...(JSON.parse(raw) as Partial<AppPreferences>) };
  } catch {
    return DEFAULT_PREFERENCES;
  }
}

export function saveStoredPreferences(prefs: AppPreferences): void {
  try {
    localStorage.setItem(STORAGE_KEYS.PREFS, JSON.stringify(prefs));
  } catch {
    // ignore
  }
}

export function loadStoredBookmarks(): string[] {
  try {
    const raw = localStorage.getItem(STORAGE_KEYS.BOOKMARKS);
    if (!raw) return [];
    const parsed = JSON.parse(raw);
    return Array.isArray(parsed) ? parsed : [];
  } catch {
    return [];
  }
}

export function saveStoredBookmarks(ids: string[]): void {
  try {
    localStorage.setItem(STORAGE_KEYS.BOOKMARKS, JSON.stringify(ids));
  } catch {
    // ignore
  }
}

export function loadStoredMilestones(): string[] {
  try {
    const raw = localStorage.getItem(STORAGE_KEYS.MILESTONES);
    if (!raw) return ['حجز أو مراجعة موعد المتابعة الدورية'];
    const parsed = JSON.parse(raw);
    return Array.isArray(parsed) ? parsed : ['حجز أو مراجعة موعد المتابعة الدورية'];
  } catch {
    return ['حجز أو مراجعة موعد المتابعة الدورية'];
  }
}

export function saveStoredMilestones(items: string[]): void {
  try {
    localStorage.setItem(STORAGE_KEYS.MILESTONES, JSON.stringify(items));
  } catch {
    // ignore
  }
}
