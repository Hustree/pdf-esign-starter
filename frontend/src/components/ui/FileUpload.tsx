import { forwardRef, type InputHTMLAttributes } from 'react';
import { cn } from '../../utils/clsx';

interface FileUploadProps extends Omit<InputHTMLAttributes<HTMLInputElement>, 'type'> {
  label: string;
  accept: string;
  error?: string;
  fileName?: string;
}

export const FileUpload = forwardRef<HTMLInputElement, FileUploadProps>(function FileUpload(
  { label, accept, error, fileName, className, id, ...rest },
  ref,
) {
  const inputId = id ?? `file-${label.toLowerCase().replace(/\s+/g, '-')}`;
  return (
    <div className="flex flex-col gap-1">
      <label htmlFor={inputId} className="text-sm font-medium text-slate-700">
        {label}
      </label>
      <label
        htmlFor={inputId}
        className={cn(
          'flex cursor-pointer items-center justify-between gap-3 rounded-md border border-dashed border-slate-300 bg-white px-3 py-4 text-sm text-slate-600 transition hover:border-slate-400 hover:bg-slate-50',
          error && 'border-red-500',
          className,
        )}
      >
        <span className="truncate">{fileName || `Click to choose (${accept})`}</span>
        <span className="rounded bg-slate-900 px-2 py-1 text-xs font-medium text-white">
          Browse
        </span>
      </label>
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
