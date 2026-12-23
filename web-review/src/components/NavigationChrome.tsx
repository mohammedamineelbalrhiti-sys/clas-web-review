import React from 'react';
import { BookOpen, CalendarDays, Flower2, PlusCircle, User, type LucideIcon } from 'lucide-react';
import type { AppRoute } from '../data/models';

export const MAIN_TABS: {
  route: AppRoute;
  labelAr: string;
  Icon: LucideIcon;
}[] = [
  { route: 'today', labelAr: 'اليوم', Icon: Flower2 },
  { route: 'calendar', labelAr: 'التقويم', Icon: CalendarDays },
  { route: 'log', labelAr: 'تسجيل', Icon: PlusCircle },
  { route: 'learn', labelAr: 'تعلّمي', Icon: BookOpen },
  { route: 'profile', labelAr: 'حسابي', Icon: User },
];

export const BottomNavigationBar: React.FC<{
  currentRoute: AppRoute;
  onSelectTab: (route: AppRoute) => void;
}> = ({ currentRoute, onSelectTab }) => (
  <nav className="bottom-nav" aria-label="التنقل الرئيسي">
    {MAIN_TABS.map(({ route, labelAr, Icon }) => {
      const active = currentRoute === route;
      return (
        <button
          key={route}
          type="button"
          onClick={() => onSelectTab(route)}
          className={`bottom-nav-item ${active ? 'active' : ''}`}
          aria-current={active ? 'page' : undefined}
          data-testid={`nav_tab_${route}`}
        >
          <span className="nav-pill-indicator">
            <Icon size={22} strokeWidth={active ? 2.4 : 1.9} />
          </span>
          <span className="t-label-small">{labelAr}</span>
        </button>
      );
    })}
  </nav>
);

export const NavigationRailChrome: React.FC<{
  currentRoute: AppRoute;
  onSelectTab: (route: AppRoute) => void;
}> = ({ currentRoute, onSelectTab }) => (
  <aside className="nav-rail" aria-label="شريط التنقل الجانبي">
    <div className="rail-brand">
      <img src="/assets/clas_icon_fg.png" alt="CLAS" />
      <span>CLAS</span>
    </div>
    {MAIN_TABS.map(({ route, labelAr, Icon }) => {
      const active = currentRoute === route;
      return (
        <button
          key={route}
          type="button"
          onClick={() => onSelectTab(route)}
          className={`rail-nav-item ${active ? 'active' : ''}`}
          aria-current={active ? 'page' : undefined}
          data-testid={`rail_tab_${route}`}
        >
          <span className="nav-pill-indicator">
            <Icon size={22} strokeWidth={active ? 2.4 : 1.9} />
          </span>
          <span className="t-label-small">{labelAr}</span>
        </button>
      );
    })}
  </aside>
);
