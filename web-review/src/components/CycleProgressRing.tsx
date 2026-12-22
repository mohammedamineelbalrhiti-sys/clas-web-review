import React, { useId } from 'react';

interface CycleProgressRingProps {
  progress: number;
  ringSize?: number;
  strokeWidth?: number;
  periodFraction?: number;
  fertileStartFraction?: number;
  fertileSweepFraction?: number;
  isPregnancyStyle?: boolean;
  children: React.ReactNode;
}

function describeArc(
  cx: number,
  cy: number,
  r: number,
  startAngleDeg: number,
  sweepAngleDeg: number
): string {
  const clampedSweep = Math.min(359.9, Math.max(0.5, sweepAngleDeg));
  const startRad = (startAngleDeg * Math.PI) / 180;
  const endRad = ((startAngleDeg + clampedSweep) * Math.PI) / 180;
  const x1 = cx + r * Math.cos(startRad);
  const y1 = cy + r * Math.sin(startRad);
  const x2 = cx + r * Math.cos(endRad);
  const y2 = cy + r * Math.sin(endRad);
  const largeArc = clampedSweep > 180 ? 1 : 0;
  return `M ${x1} ${y1} A ${r} ${r} 0 ${largeArc} 1 ${x2} ${y2}`;
}

export const CycleProgressRing: React.FC<CycleProgressRingProps> = ({
  progress,
  ringSize = 236,
  strokeWidth = 18,
  periodFraction = 0.18,
  fertileStartFraction = 0.36,
  fertileSweepFraction = 0.21,
  isPregnancyStyle = false,
  children,
}) => {
  const uid = useId();
  const safeProgress = Math.min(1, Math.max(0.02, progress));
  const center = ringSize / 2;
  const inset = strokeWidth / 2 + 12;
  const radius = center - inset;
  const sweep = 360 * safeProgress;
  const beadRad = ((-90 + sweep) * Math.PI) / 180;
  const beadX = center + radius * Math.cos(beadRad);
  const beadY = center + radius * Math.sin(beadRad);

  const haloId = `clas-halo-${uid}`;
  const arcGradId = `clas-arc-${uid}`;

  return (
    <div
      style={{
        position: 'relative',
        width: ringSize,
        height: ringSize,
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
      }}
      aria-label="حلقة تتبع الدورة الشهرية"
    >
      <svg
        width={ringSize}
        height={ringSize}
        viewBox={`0 0 ${ringSize} ${ringSize}`}
        style={{ position: 'absolute', inset: 0, overflow: 'visible' }}
      >
        <defs>
          <radialGradient id={haloId} cx="50%" cy="50%" r="50%">
            <stop offset="0%" stopColor="var(--primary)" stopOpacity="0.18" />
            <stop offset="100%" stopColor="var(--primary)" stopOpacity="0" />
          </radialGradient>
          <linearGradient id={arcGradId} x1="0%" y1="0%" x2="100%" y2="100%">
            <stop offset="0%" stopColor="var(--period)" />
            <stop offset="50%" stopColor="var(--primary)" />
            <stop offset="100%" stopColor="var(--fertile)" />
          </linearGradient>
        </defs>

        {/* Soft luminous halo */}
        <circle cx={center} cy={center} r={center} fill={`url(#${haloId})`} />

        {/* Soft inner medallion */}
        <circle
          cx={center}
          cy={center}
          r={Math.max(10, radius - strokeWidth * 0.62)}
          fill="var(--ring-inner-bg)"
        />

        {/* Base track */}
        <circle
          cx={center}
          cy={center}
          r={radius}
          fill="none"
          stroke="var(--primary-container)"
          strokeWidth={strokeWidth}
          opacity={0.72}
        />

        {/* Subtle zone arcs for Cycle Mode */}
        {!isPregnancyStyle && (
          <>
            <path
              d={describeArc(center, center, radius, -90, 360 * periodFraction)}
              fill="none"
              stroke="var(--period)"
              strokeOpacity={0.35}
              strokeWidth={strokeWidth}
              strokeLinecap="round"
            />
            <path
              d={describeArc(
                center,
                center,
                radius,
                -90 + 360 * fertileStartFraction,
                360 * fertileSweepFraction
              )}
              fill="none"
              stroke="var(--fertile)"
              strokeOpacity={0.38}
              strokeWidth={strokeWidth}
              strokeLinecap="round"
            />
          </>
        )}

        {/* Active progress sweep */}
        <path
          d={describeArc(center, center, radius, -90, sweep)}
          fill="none"
          stroke={`url(#${arcGradId})`}
          strokeWidth={strokeWidth}
          strokeLinecap="round"
        />

        {/* Luminous 3-layer indicator bead */}
        <circle cx={beadX} cy={beadY} r={strokeWidth * 0.9} fill="var(--primary)" opacity={0.28} />
        <circle cx={beadX} cy={beadY} r={strokeWidth * 0.56} fill="var(--surface)" />
        <circle cx={beadX} cy={beadY} r={strokeWidth * 0.34} fill="var(--primary)" />
      </svg>

      <div
        style={{
          position: 'relative',
          zIndex: 2,
          display: 'flex',
          flexDirection: 'column',
          alignItems: 'center',
          textAlign: 'center',
          padding: '0 24px',
        }}
      >
        {children}
      </div>
    </div>
  );
};
