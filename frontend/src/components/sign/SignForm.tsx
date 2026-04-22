import { zodResolver } from '@hookform/resolvers/zod';
import { useEffect, useState } from 'react';
import { Controller, useForm } from 'react-hook-form';
import { useFeatureFlags } from '../../app/contexts/FeatureFlagsContext';
import { useManualPlot } from '../../hooks/useManualPlot';
import { signPdf } from '../../api/signService';
import { SignPdfRequestSchema, type SignPdfRequest } from '../../schemas/sign';
import { ApiRequestError } from '../../types/api';
import { Button } from '../ui/Button';
import { FileUpload } from '../ui/FileUpload';
import { Input } from '../ui/Input';
import { Toast } from '../ui/Toast';
import { ManualPlotCanvas } from './ManualPlotCanvas';
import { SignatureSizeSelector } from './SignatureSizeSelector';

type ToastState = { message: string; tone: 'success' | 'error' } | null;

/** Opens a File (PDF or image) in a new browser tab. Browser revokes blob URLs on tab close. */
function openFileInNewTab(file: File) {
  const url = URL.createObjectURL(file);
  window.open(url, '_blank', 'noopener,noreferrer');
  // Revoke after a short delay so the new tab has time to load the blob.
  setTimeout(() => URL.revokeObjectURL(url), 60_000);
}

export function SignForm() {
  const { config, loaded: flagsLoaded } = useFeatureFlags();
  const manualPlotEnabled = config?.features.manualPlot ?? false;

  const {
    control,
    handleSubmit,
    register,
    setValue,
    watch,
    formState: { errors, isSubmitting },
  } = useForm<SignPdfRequest>({
    resolver: zodResolver(SignPdfRequestSchema),
    defaultValues: {
      userName: '',
      mode: 'AUTO',
      position: 'RIGHT',
      size: 'MEDIUM',
    },
  });

  const mode = watch('mode');
  const pdfFile = watch('pdfFile') as File | undefined;
  const signatureFile = watch('signatureFile') as File | undefined;
  const selectedSize = watch('size');

  const { position, move, setPage } = useManualPlot();
  const [toast, setToast] = useState<ToastState>(null);
  const [loadingDemo, setLoadingDemo] = useState(false);
  const [pageOption, setPageOption] = useState<'LAST' | 'ALL' | 'SPECIFIC'>('LAST');
  const [specificPagesInput, setSpecificPagesInput] = useState('');
  const [totalPages, setTotalPages] = useState(1);
  const autoPosition = watch('position') ?? 'RIGHT';

  // Map currently selected size (SMALL/MEDIUM/LARGE) to backend pixel dims from /api/config.
  const sizeKey = (selectedSize ?? 'MEDIUM').toLowerCase() as 'small' | 'medium' | 'large';
  const signatureDims = config?.signatureSizes[sizeKey] ?? { width: 120, height: 60 };

  async function loadDemoFiles() {
    setLoadingDemo(true);
    try {
      const [pdfRes, sigRes] = await Promise.all([
        fetch('/demo/sample-document.pdf'),
        fetch('/demo/sample-signature.png'),
      ]);
      if (!pdfRes.ok || !sigRes.ok) {
        throw new Error('Failed to fetch demo files');
      }
      const [pdfBlob, sigBlob] = await Promise.all([pdfRes.blob(), sigRes.blob()]);
      const pdfFile = new File([pdfBlob], 'sample-document.pdf', { type: 'application/pdf' });
      const sigFile = new File([sigBlob], 'sample-signature.png', { type: 'image/png' });
      setValue('pdfFile', pdfFile, { shouldValidate: true });
      setValue('signatureFile', sigFile, { shouldValidate: true });
      if (!watch('userName')) {
        setValue('userName', 'Joshua Bascos', { shouldValidate: true });
      }
      setToast({ message: 'Demo files loaded', tone: 'success' });
    } catch (err) {
      const msg = err instanceof Error ? err.message : 'Failed to load demo files';
      setToast({ message: msg, tone: 'error' });
    } finally {
      setLoadingDemo(false);
    }
  }

  // Keep form values in sync with manual plot position
  useEffect(() => {
    if (mode !== 'MANUAL') return;
    setValue('page', position.page, { shouldValidate: true });
    setValue('x', position.x, { shouldValidate: true });
    setValue('y', position.y, { shouldValidate: true });
  }, [mode, position, setValue]);

  function resolveSpecificPages(): number[] | undefined {
    if (pageOption === 'LAST') return undefined;
    if (pageOption === 'ALL') {
      return Array.from({ length: Math.max(1, totalPages) }, (_, i) => i);
    }
    // SPECIFIC — parse CSV, convert 1-indexed to 0-indexed
    return specificPagesInput
      .split(',')
      .map((s) => s.trim())
      .filter(Boolean)
      .map((s) => Number.parseInt(s, 10) - 1)
      .filter((n) => Number.isFinite(n) && n >= 0);
  }

  async function onSubmit(data: SignPdfRequest) {
    try {
      const blob = await signPdf(data, resolveSpecificPages());
      const url = URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = `signed-${Date.now()}.pdf`;
      document.body.appendChild(a);
      a.click();
      a.remove();
      URL.revokeObjectURL(url);
      setToast({ message: 'Signed PDF downloaded', tone: 'success' });
    } catch (err) {
      const msg = err instanceof ApiRequestError ? `${err.code}: ${err.message}` : 'Unknown error';
      setToast({ message: msg, tone: 'error' });
    }
  }

  if (!flagsLoaded) {
    return <p className="text-sm text-slate-500">Loading configuration…</p>;
  }

  return (
    <form onSubmit={handleSubmit(onSubmit)} className="grid gap-5">
      <div className="flex flex-col gap-3 rounded-md border border-blue-200 bg-blue-50 p-3 text-xs text-slate-700 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <p className="font-medium text-blue-900">Try it with bundled samples</p>
          <ul className="mt-1 space-y-0.5 font-mono">
            <li>PDF: <code className="rounded bg-white px-1 py-0.5">demo/sample-document.pdf</code></li>
            <li>Signature: <code className="rounded bg-white px-1 py-0.5">demo/sample-signature.png</code></li>
          </ul>
        </div>
        <button
          type="button"
          onClick={loadDemoFiles}
          disabled={loadingDemo}
          data-testid="load-demo-button"
          className="shrink-0 rounded-md bg-blue-600 px-3 py-2 text-xs font-medium text-white hover:bg-blue-700 disabled:bg-blue-300"
        >
          {loadingDemo ? 'Loading…' : 'Load demo files'}
        </button>
      </div>

      <Input
        label="Your Name"
        placeholder="Joshua Bascos"
        {...register('userName')}
        error={errors.userName?.message}
      />

      <Controller
        control={control}
        name="pdfFile"
        render={({ field, fieldState }) => (
          <FileUpload
            label="PDF Document"
            accept="application/pdf"
            fileName={field.value instanceof File ? field.value.name : undefined}
            error={fieldState.error?.message}
            onChange={(e) => field.onChange(e.target.files?.[0])}
            onView={
              field.value instanceof File
                ? () => openFileInNewTab(field.value as File)
                : undefined
            }
            data-testid="pdf-input"
          />
        )}
      />

      <Controller
        control={control}
        name="signatureFile"
        render={({ field, fieldState }) => (
          <FileUpload
            label="Signature Image"
            accept="image/png,image/jpeg"
            fileName={field.value instanceof File ? field.value.name : undefined}
            error={fieldState.error?.message}
            onChange={(e) => field.onChange(e.target.files?.[0])}
            onView={
              field.value instanceof File
                ? () => openFileInNewTab(field.value as File)
                : undefined
            }
            data-testid="signature-input"
          />
        )}
      />

      <Controller
        control={control}
        name="size"
        render={({ field }) => (
          <SignatureSizeSelector value={field.value} onChange={field.onChange} />
        )}
      />

      <div className="flex items-center gap-3">
        <span className="text-sm font-medium text-slate-700">Mode</span>
        <div className="inline-flex rounded-md border border-slate-300 bg-white p-0.5 shadow-sm">
          <button
            type="button"
            onClick={() => setValue('mode', 'AUTO')}
            className={`rounded px-4 py-1.5 text-sm font-medium ${mode === 'AUTO' ? 'bg-blue-600 text-white' : 'text-slate-700'}`}
          >
            Auto
          </button>
          {manualPlotEnabled && (
            <button
              type="button"
              onClick={() => setValue('mode', 'MANUAL')}
              className={`rounded px-4 py-1.5 text-sm font-medium ${mode === 'MANUAL' ? 'bg-blue-600 text-white' : 'text-slate-700'}`}
              data-testid="manual-mode-button"
            >
              Manual Plot
            </button>
          )}
        </div>
      </div>

      {mode === 'AUTO' && (
        <Controller
          control={control}
          name="position"
          render={({ field }) => (
            <div className="flex flex-col gap-1">
              <span className="text-sm font-medium text-slate-700">Position</span>
              <div className="inline-flex rounded-md border border-slate-300 bg-white p-0.5 shadow-sm">
                {(['LEFT', 'RIGHT'] as const).map((p) => (
                  <button
                    key={p}
                    type="button"
                    onClick={() => field.onChange(p)}
                    className={`rounded px-4 py-1.5 text-sm font-medium ${field.value === p ? 'bg-blue-600 text-white' : 'text-slate-700'}`}
                  >
                    {p === 'LEFT' ? 'Bottom Left' : 'Bottom Right'}
                  </button>
                ))}
              </div>
            </div>
          )}
        />
      )}

      <div className="flex flex-col gap-1">
        <span className="text-sm font-medium text-slate-700">Pages</span>
        <div className="inline-flex flex-wrap gap-2">
          {(['LAST', 'ALL', 'SPECIFIC'] as const).map((opt) => (
            <button
              key={opt}
              type="button"
              onClick={() => setPageOption(opt)}
              className={`rounded border px-3 py-1.5 text-sm font-medium transition ${
                pageOption === opt
                  ? 'border-blue-600 bg-blue-600 text-white'
                  : 'border-slate-300 bg-white text-slate-700 hover:bg-slate-50'
              }`}
              data-testid={`page-option-${opt.toLowerCase()}`}
            >
              {opt === 'LAST' ? 'Last page' : opt === 'ALL' ? 'All pages' : 'Specific'}
            </button>
          ))}
        </div>
        {pageOption === 'SPECIFIC' && (
          <input
            type="text"
            inputMode="numeric"
            placeholder="e.g. 1, 3, 5"
            value={specificPagesInput}
            onChange={(e) => setSpecificPagesInput(e.target.value)}
            className="mt-1 rounded-md border border-slate-300 bg-white px-3 py-2 text-sm shadow-sm focus:border-blue-500 focus:outline-none focus:ring-2 focus:ring-blue-500/30"
            data-testid="specific-pages-input"
          />
        )}
        <span className="mt-1 text-xs text-slate-500">
          {pageOption === 'LAST' && 'Signs the last page only.'}
          {pageOption === 'ALL' && `Signs every page (${totalPages} total).`}
          {pageOption === 'SPECIFIC' && 'Comma-separated 1-indexed page numbers.'}
        </span>
      </div>

      {pdfFile ? (
        <ManualPlotCanvas
          pdfFile={pdfFile}
          signatureFile={signatureFile ?? null}
          position={position}
          onMove={move}
          onPageChange={setPage}
          mode={mode}
          autoPosition={autoPosition}
          onTotalPagesChange={setTotalPages}
          signatureDims={signatureDims}
        />
      ) : (
        <p className="text-sm text-slate-500">Upload a PDF to see a live preview.</p>
      )}

      <Button type="submit" disabled={isSubmitting} data-testid="sign-submit">
        {isSubmitting ? 'Signing…' : 'Sign PDF'}
      </Button>

      {toast && <Toast message={toast.message} tone={toast.tone} onDismiss={() => setToast(null)} />}
    </form>
  );
}
