import { useEffect } from 'react';
import { cn } from '../../utils/clsx';

type Tone = 'info' | 'success' | 'error';

interface ToastProps {
  message: string;
  tone?: Tone;
  onDismiss: () => void;
  autoDismissMs?: number;
}

const toneClasses: Record<Tone, string> = {
  info: 'bg-slate-900 text-white',
  success: 'bg-emerald-600 text-white',
  error: 'bg-red-600 text-white',
};

export function Toast({ message, tone = 'info', onDismiss, autoDismissMs = 4000 }: ToastProps) {
  useEffect(() => {
    if (autoDismissMs <= 0) return;
    const id = setTimeout(onDismiss, autoDismissMs);
    return () => clearTimeout(id);
  }, [autoDismissMs, onDismiss]);

  return (
    <div
      role="status"
      className={cn(
        'fixed bottom-6 left-1/2 -translate-x-1/2 rounded-md px-4 py-3 text-sm shadow-lg',
        toneClasses[tone],
      )}
    >
      {message}
    </div>
  );
}
