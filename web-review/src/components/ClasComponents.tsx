import React from 'react';
import { ArrowRight, Info } from 'lucide-react';
import { WELLNESS_DISCLAIMER } from '../data/models';

export const ClasCard: React.FC<{
  children: React.ReactNode;
  onClick?: () => void;
  className?: string;
  style?: React.CSSProperties;
  borderColor?: string;
  backgroundColor?: string;
  testId?: string;
}> = ({ children, onClick, className = '', style, borderColor, backgroundColor, testId }) => {
  const mergedStyle: React.CSSProperties = {
    ...style,
    ...(borderColor ? { borderColor } : {}),
    ...(backgroundColor ? { backgroundColor } : {}),
  };

  if (onClick) {
    return (
      <button
        type="button"
        onClick={onClick}
        className={`clas-card clickable ${className}`}
        style={mergedStyle}
        data-testid={testId}
      >
        {children}
      </button>
    );
  }

  return (
    <div className={`clas-card ${className}`} style={mergedStyle} data-testid={testId}>
      {children}
    </div>
  );
};

export const ClasScreenTopBar: React.FC<{
  title: string;
  subtitle?: string;
  onBack?: () => void;
  actions?: React.ReactNode;
}> = ({ title, subtitle, onBack, actions }) => (
  <header className="top-bar">
    {onBack ? (
      <button
        type="button"
        onClick={onBack}
        className="icon-btn"
        aria-label="رجوع"
        data-testid="top_bar_back_button"
      >
        <ArrowRight size={22} />
      </button>
    ) : (
      <div style={{ width: 8 }} />
    )}
    <div className="top-bar-text">
      <h1 className="t-headline-medium c-on-bg">{title}</h1>
      {subtitle && <p className="t-body-small c-muted">{subtitle}</p>}
    </div>
    {actions}
  </header>
);

export const ClasPrimaryButton: React.FC<{
  text: string;
  onClick: () => void;
  icon?: React.ReactNode;
  disabled?: boolean;
  className?: string;
  style?: React.CSSProperties;
  testId?: string;
}> = ({ text, onClick, icon, disabled = false, className = '', style, testId }) => (
  <button
    type="button"
    onClick={onClick}
    disabled={disabled}
    className={`clas-btn-primary ${className}`}
    style={style}
    data-testid={testId}
  >
    {icon}
    <span>{text}</span>
  </button>
);

export const WellnessDisclaimerBanner: React.FC<{
  text?: string;
  className?: string;
}> = ({ text = WELLNESS_DISCLAIMER, className = '' }) => (
  <div className={`disclaimer-banner ${className}`} role="note">
    <Info size={18} color="var(--secondary)" style={{ flexShrink: 0 }} />
    <span>{text}</span>
  </div>
);

export const PhaseBadgePill: React.FC<{
  label: string;
  containerColor?: string;
  contentColor?: string;
  className?: string;
}> = ({ label, containerColor, contentColor, className = '' }) => (
  <span
    className={`phase-badge ${className}`}
    style={{
      ...(containerColor ? { backgroundColor: containerColor } : {}),
      ...(contentColor ? { color: contentColor } : {}),
    }}
  >
    {label}
  </span>
);

export const ClasEmptyStateCard: React.FC<{
  icon: React.ReactNode;
  title: string;
  message: string;
  actionLabel?: string;
  onAction?: () => void;
}> = ({ icon, title, message, actionLabel, onAction }) => (
  <ClasCard>
    <div className="empty-state">
      <div className="empty-state-icon">{icon}</div>
      <h3 className="t-title-medium c-on-surface">{title}</h3>
      <p className="t-body-medium c-muted">{message}</p>
      {actionLabel && onAction && (
        <div style={{ marginTop: 8 }}>
          <ClasPrimaryButton
            text={actionLabel}
            onClick={onAction}
            testId="empty_state_action_button"
          />
        </div>
      )}
    </div>
  </ClasCard>
);

export const M3Switch: React.FC<{
  checked: boolean;
  onChange: (next: boolean) => void;
  ariaLabel: string;
  testId?: string;
}> = ({ checked, onChange, ariaLabel, testId }) => (
  <button
    type="button"
    role="switch"
    aria-checked={checked}
    aria-label={ariaLabel}
    onClick={() => onChange(!checked)}
    className={`m3-switch ${checked ? 'checked' : ''}`}
    data-testid={testId}
  >
    <span className="m3-switch-thumb" />
  </button>
);

export const ClasDialog: React.FC<{
  title: string;
  onDismiss: () => void;
  children: React.ReactNode;
  actions: React.ReactNode;
}> = ({ title, onDismiss, children, actions }) => (
  <div
    className="dialog-backdrop"
    role="dialog"
    aria-modal="true"
    aria-label={title}
    onClick={(e) => {
      if (e.target === e.currentTarget) onDismiss();
    }}
  >
    <div className="dialog-card">
      <h2 className="t-headline-small c-on-surface">{title}</h2>
      <div className="t-body-medium c-muted" style={{ whiteSpace: 'pre-line' }}>
        {children}
      </div>
      <div className="dialog-actions">{actions}</div>
    </div>
  </div>
);
