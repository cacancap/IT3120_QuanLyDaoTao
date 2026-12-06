import { AlertTriangle, CheckCircle2, ShieldAlert, X } from 'lucide-react';

export interface BannerMessage {
  variant: 'error' | 'warning' | 'success';
  code?: string;
  message: string;
}

interface RuleAlertBannerProps {
  banner: BannerMessage | null;
  onDismiss?: () => void;
}

export function RuleAlertBanner({ banner, onDismiss }: RuleAlertBannerProps) {
  if (!banner) {
    return null;
  }

  const styles = {
    error: {
      container: 'border-red-200 bg-red-50 text-red-900',
      badge: 'bg-red-100 text-red-800 border-red-300',
      Icon: ShieldAlert,
      iconColor: 'text-red-600',
    },
    warning: {
      container: 'border-amber-300 bg-amber-50 text-amber-900',
      badge: 'bg-amber-100 text-amber-800 border-amber-300',
      Icon: AlertTriangle,
      iconColor: 'text-amber-600',
    },
    success: {
      container: 'border-emerald-200 bg-emerald-50 text-emerald-900',
      badge: 'bg-emerald-100 text-emerald-800 border-emerald-300',
      Icon: CheckCircle2,
      iconColor: 'text-emerald-600',
    },
  }[banner.variant];

  const Icon = styles.Icon;

  return (
    <div
      role="alert"
      className={`flex items-start justify-between gap-3 rounded-xl border px-4 py-3 text-sm shadow-sm ${styles.container}`}
    >
      <div className="flex items-start gap-3">
        <Icon className={`mt-0.5 h-5 w-5 shrink-0 ${styles.iconColor}`} />
        <div className="space-y-0.5">
          <div className="flex flex-wrap items-center gap-2">
            {banner.code && (
              <span
                className={`inline-flex items-center rounded-md border px-2 py-0.5 text-xs font-semibold ${styles.badge}`}
              >
                {banner.code}
              </span>
            )}
            <span className="font-medium leading-relaxed">{banner.message}</span>
          </div>
        </div>
      </div>
      {onDismiss && (
        <button
          type="button"
          onClick={onDismiss}
          className="rounded-lg p-1 opacity-70 transition hover:bg-black/5 hover:opacity-100"
          aria-label="Đóng thông báo"
        >
          <X className="h-4 w-4" />
        </button>
      )}
    </div>
  );
}
