import React, { useState } from 'react';
import {
  Baby,
  BarChart3,
  Bell,
  CheckCircle2,
  ChevronLeft,
  Crown,
  Heart,
  Lightbulb,
  Moon,
  RotateCcw,
  Shield,
  ShieldCheck,
  Trash2,
} from 'lucide-react';
import {
  SUBSCRIPTION_PLANS,
  SYNTHETIC_DATA_NOTICE,
  subscriptionPlanInfo,
  type AppPreferences,
  type SubscriptionPlan,
} from '../data/models';
import {
  ClasCard,
  ClasDialog,
  ClasPrimaryButton,
  ClasScreenTopBar,
  M3Switch,
  PhaseBadgePill,
  WellnessDisclaimerBanner,
} from '../components/ClasComponents';

interface ProfileScreenProps {
  preferences: AppPreferences;
  onToggleDarkTheme: (enabled: boolean) => void;
  onTogglePregnancyMode: (enabled: boolean) => void;
  onOpenStats: () => void;
  onOpenInsights: () => void;
  onOpenFertility: () => void;
  onOpenPregnancy: () => void;
  onOpenPrivacy: () => void;
  onOpenSubscription: () => void;
}

export const ProfileScreen: React.FC<ProfileScreenProps> = ({
  preferences,
  onToggleDarkTheme,
  onTogglePregnancyMode,
  onOpenStats,
  onOpenInsights,
  onOpenFertility,
  onOpenPregnancy,
  onOpenPrivacy,
  onOpenSubscription,
}) => {
  const planInfo = subscriptionPlanInfo(preferences.selectedPlan);

  return (
    <div className="screen-scroll fade-in">
      <h1 className="t-headline-large c-on-bg">حسابي</h1>

      {/* User Identity Card */}
      <ClasCard>
        <div className="row gap-14">
          <img
            src="/assets/img_profile_avatar.jpg"
            alt="الصورة الشخصية"
            style={{
              width: 64,
              height: 64,
              borderRadius: '50%',
              objectFit: 'cover',
              flexShrink: 0,
            }}
          />
          <div className="flex-1">
            <div className="t-headline-small c-on-surface">ليان المنصور</div>
            <div className="t-body-small c-muted">حساب تجريبي محلي • بدون مزامنة سحابية</div>
            <div style={{ marginTop: 6 }}>
              <PhaseBadgePill label={planInfo.labelAr} />
            </div>
          </div>
        </div>
      </ClasCard>

      {/* Quick Preferences */}
      <ClasCard className="clas-card-switches">
        <SwitchRow
          icon={<Moon size={20} />}
          title="المظهر الداكن الوردي"
          subtitle="تبديل بين الثيم الفاتح والداكن"
          checked={preferences.isDarkTheme}
          onChange={onToggleDarkTheme}
          testId="profile_dark_theme_switch"
        />
        <div className="soft-divider" />
        <SwitchRow
          icon={<Baby size={20} />}
          title="وضع متابعة الحمل"
          subtitle="استبدال واجهة الدورة برحلة الأسبوع"
          checked={preferences.isPregnancyMode}
          onChange={onTogglePregnancyMode}
          testId="profile_pregnancy_switch"
        />
      </ClasCard>

      {/* Wellness Sections Menu */}
      <ClasCard className="clas-card-list">
        <MenuRow
          icon={<BarChart3 size={20} />}
          title="الإحصاءات والتقارير"
          subtitle="الرسوم البيانية وتحليل الدورات"
          onClick={onOpenStats}
          testId="menu_stats"
        />
        <div className="soft-divider-inset" />
        <MenuRow
          icon={<Lightbulb size={20} />}
          title="الرؤى الصحية"
          subtitle="ملخصات أنماط النوم والطاقة"
          onClick={onOpenInsights}
          testId="menu_insights"
        />
        <div className="soft-divider-inset" />
        <MenuRow
          icon={<Heart size={20} />}
          title="الخصوبة والإباضة"
          subtitle="توقعات نافذة الخصوبة التوعوية"
          onClick={onOpenFertility}
          testId="menu_fertility"
        />
        <div className="soft-divider-inset" />
        <MenuRow
          icon={<Baby size={20} />}
          title="تفاصيل متابعة الحمل"
          subtitle={`الأسبوع ${preferences.pregnancyWeek} من 40`}
          onClick={onOpenPregnancy}
          testId="menu_pregnancy"
        />
      </ClasCard>

      {/* Privacy & Subscription */}
      <ClasCard className="clas-card-list">
        <MenuRow
          icon={<Shield size={20} />}
          title="الخصوصية وإدارة البيانات"
          subtitle="تحكمي بسجلاتكِ التجريبية المحلية"
          onClick={onOpenPrivacy}
          testId="menu_privacy"
        />
        <div className="soft-divider-inset" />
        <MenuRow
          icon={<Crown size={20} />}
          title="الاشتراك وباقات CLAS Plus"
          subtitle="استعراض الباقات (معاينة فقط)"
          onClick={onOpenSubscription}
          testId="menu_subscription"
        />
      </ClasCard>

      <WellnessDisclaimerBanner text={SYNTHETIC_DATA_NOTICE} />
    </div>
  );
};

export const PrivacyScreen: React.FC<{
  preferences: AppPreferences;
  logsCount: number;
  onToggleReminders: (enabled: boolean) => void;
  onClearAllDemoData: () => void;
  onResetSampleData: () => void;
  onBack: () => void;
}> = ({
  preferences,
  logsCount,
  onToggleReminders,
  onClearAllDemoData,
  onResetSampleData,
  onBack,
}) => {
  const [confirmClear, setConfirmClear] = useState(false);

  return (
    <div className="fade-in">
      <ClasScreenTopBar
        title="الخصوصية والبيانات"
        subtitle="شفافية كاملة حول بياناتكِ المحلية"
        onBack={onBack}
      />
      <div className="screen-scroll" style={{ paddingTop: 4 }}>
        <ClasCard>
          <div className="row gap-10">
            <ShieldCheck size={22} color="var(--primary)" />
            <h2 className="t-title-medium c-on-surface">خصوصية تصميمية كاملة</h2>
          </div>
          <p className="t-body-medium c-muted" style={{ marginTop: 8 }}>
            {SYNTHETIC_DATA_NOTICE}
          </p>
        </ClasCard>

        <ClasCard className="clas-card-switches">
          <SwitchRow
            icon={<Bell size={20} />}
            title="تذكيرات لطيفة (معاينة)"
            subtitle="تفعيل واجهة التذكير اليومي داخل التطبيق"
            checked={preferences.remindersEnabled}
            onChange={onToggleReminders}
            testId="privacy_reminders_switch"
          />
        </ClasCard>

        <ClasCard>
          <h2 className="t-title-medium c-on-surface">إدارة السجلات المحلية</h2>
          <p className="t-body-small c-muted" style={{ marginTop: 4 }}>
            عدد الأيام المسجلة حالياً: {logsCount}
          </p>
          <div className="col gap-10" style={{ marginTop: 14 }}>
            <ClasPrimaryButton
              text="استعادة البيانات التجريبية"
              icon={<RotateCcw size={18} />}
              onClick={onResetSampleData}
              className="w-full"
              testId="privacy_restore_data"
            />
            <button
              type="button"
              onClick={() => setConfirmClear(true)}
              className="clas-btn-outlined-error"
              data-testid="privacy_clear_data"
            >
              <Trash2 size={18} />
              <span>مسح جميع السجلات (تجربة الحالة الفارغة)</span>
            </button>
          </div>
        </ClasCard>
      </div>

      {confirmClear && (
        <ClasDialog
          title="مسح السجلات التجريبية؟"
          onDismiss={() => setConfirmClear(false)}
          actions={
            <>
              <button
                type="button"
                className="clas-btn-text"
                onClick={() => setConfirmClear(false)}
              >
                إلغاء
              </button>
              <button
                type="button"
                className="clas-btn-text"
                style={{ color: 'var(--error)' }}
                onClick={() => {
                  setConfirmClear(false);
                  onClearAllDemoData();
                }}
              >
                مسح
              </button>
            </>
          }
        >
          سيؤدي ذلك إلى تفريغ السجلات محلياً ويمكنكِ استعادتها بنقرة واحدة في أي وقت.
        </ClasDialog>
      )}
    </div>
  );
};

export const SubscriptionScreen: React.FC<{
  selectedPlan: SubscriptionPlan;
  onSelectPlan: (plan: SubscriptionPlan) => void;
  onBack: () => void;
}> = ({ selectedPlan, onSelectPlan, onBack }) => (
  <div className="fade-in">
    <ClasScreenTopBar
      title="باقات CLAS Plus"
      subtitle="معاينة تصميمية فقط — لا يوجد أي دفع حقيقي"
      onBack={onBack}
    />
    <div className="screen-scroll" style={{ paddingTop: 4 }}>
      <ClasCard backgroundColor="color-mix(in srgb, var(--primary-container) 80%, transparent)">
        <h2 className="t-headline-small" style={{ color: 'var(--on-primary-container)' }}>
          اعتني بنفسكِ بوعي وهدوء ✨
        </h2>
        <p
          className="t-body-medium"
          style={{ color: 'var(--on-secondary-container)', marginTop: 6 }}
        >
          تقارير أعمق للدورات، مقالات متخصصة، وتتبع أوسع للخصوبة والرفاهية اليومية.
        </p>
      </ClasCard>

      {SUBSCRIPTION_PLANS.map((plan) => {
        const isSelected = selectedPlan === plan.id;
        return (
          <ClasCard
            key={plan.id}
            onClick={() => onSelectPlan(plan.id)}
            borderColor={isSelected ? 'var(--primary)' : 'var(--outline-variant)'}
            testId={`plan_${plan.id.toLowerCase()}`}
          >
            <div className="row w-full gap-10">
              <div className="flex-1">
                <div className="row gap-8" style={{ flexWrap: 'wrap' }}>
                  <span className="t-title-medium c-on-surface">{plan.labelAr}</span>
                  {plan.id === 'ANNUAL' && <PhaseBadgePill label="الأكثر توفيراً" />}
                </div>
                <div
                  className="t-title-small c-primary"
                  style={{ fontWeight: 700, marginTop: 4 }}
                >
                  {plan.priceAr}
                </div>
                <div className="t-body-small c-muted">{plan.billingNoteAr}</div>
              </div>
              {isSelected && <CheckCircle2 size={26} color="var(--primary)" />}
            </div>
          </ClasCard>
        );
      })}

      <WellnessDisclaimerBanner text="تنويه: شاشة الاشتراك للعرض التجريبي فقط ولا يتم تحصيل أي رسوم أو ربطها ببوابة دفع." />
    </div>
  </div>
);

const SwitchRow: React.FC<{
  icon: React.ReactNode;
  title: string;
  subtitle: string;
  checked: boolean;
  onChange: (next: boolean) => void;
  testId: string;
}> = ({ icon, title, subtitle, checked, onChange, testId }) => (
  <div className="row gap-12" style={{ padding: '10px 0' }}>
    <div className="menu-icon-box primary-tint">{icon}</div>
    <div className="flex-1">
      <div className="t-title-small c-on-surface">{title}</div>
      <div className="t-body-small c-muted">{subtitle}</div>
    </div>
    <M3Switch checked={checked} onChange={onChange} ariaLabel={title} testId={testId} />
  </div>
);

const MenuRow: React.FC<{
  icon: React.ReactNode;
  title: string;
  subtitle: string;
  onClick: () => void;
  testId: string;
}> = ({ icon, title, subtitle, onClick, testId }) => (
  <button type="button" onClick={onClick} className="menu-row" data-testid={testId}>
    <div className="menu-icon-box">{icon}</div>
    <div className="flex-1">
      <div className="t-title-small c-on-surface">{title}</div>
      <div className="t-body-small c-muted">{subtitle}</div>
    </div>
    <ChevronLeft size={20} color="var(--on-surface-variant)" />
  </button>
);
