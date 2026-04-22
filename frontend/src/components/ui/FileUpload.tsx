import { forwardRef, type InputHTMLAttributes } from 'react';
import { cn } from '../../utils/clsx';

interface FileUploadProps extends Omit<InputHTMLAttributes<HTMLInputElement>, 'type'> {
  label: string;
  accept: string;
  error?: string;
  fileName?: string;
  onView?: () => void;
}

export const FileUpload = forwardRef<HTMLInputElement, FileUploadProps>(function FileUpload(
  { label, accept, error, fileName, onView, className, id, ...rest },
  ref,
) {
  const inputId = id ?? `file-${label.toLowerCase().replace(/\s+/g, '-')}`;
  const canView = Boolean(fileName) && Boolean(onView);
  return (
    <div className="flex flex-col gap-1">
      <label htmlFor={inputId} className="text-sm font-medium text-slate-700">
        {label}
      </label>
      <div className="flex items-stretch gap-2">
        <label
          htmlFor={inputId}
          className={cn(
            'flex flex-1 cursor-pointer items-center justify-between gap-3 rounded-md border border-dashed border-slate-300 bg-white px-3 py-4 text-sm text-slate-600 transition hover:border-slate-400 hover:bg-slate-50',
            error && 'border-red-500',
            className,
          )}
        >
          <span className="truncate">{fileName || `Click to choose (${accept})`}</span>
          <span className="rounded bg-slate-900 px-2 py-1 text-xs font-medium text-white">
            Browse
          </span>
        </label>
        {canView && (
          <button
            type="button"
            onClick={onView}
            data-testid={`view-${inputId}`}
            className="shrink-0 rounded-md border border-slate-300 bg-white px-3 text-xs font-medium text-slate-700 transition hover:border-slate-400 hover:bg-slate-50"
          >
            View
          </button>
        )}
      </div>
      <input
        ref={ref}
        id={inputId}
        type="file"
        accept={accept}
        className="sr-only"
        {...rest}
      />
      {error && <span className="text-xs text-red-600">{error}</span>}
    </div>
  );
});
