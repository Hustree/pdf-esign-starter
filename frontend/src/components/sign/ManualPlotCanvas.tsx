import { useEffect, useRef, useState, type PointerEvent } from 'react';
import * as pdfjs from 'pdfjs-dist';
import pdfjsWorker from 'pdfjs-dist/build/pdf.worker.min.mjs?url';
import type { PlotPosition } from '../../hooks/useManualPlot';
import { cn } from '../../utils/clsx';

pdfjs.GlobalWorkerOptions.workerSrc = pdfjsWorker;

type Mode = 'AUTO' | 'MANUAL';
type AutoPosition = 'LEFT' | 'RIGHT';

interface Props {
  pdfFile: File;
  signatureFile: File | null;
  position: PlotPosition;
  onMove: (pxX: number, pxY: number, previewW: number, previewH: number) => void;
  onPageChange: (page: number) => void;
  mode?: Mode;
  autoPosition?: AutoPosition;
  onTotalPagesChange?: (total: number) => void;
  /** Backend signature dimensions in PDF points — scaled to preview via pdfScale. */
  signatureDims?: { width: number; height: number };
}

export function ManualPlotCanvas({
  pdfFile,
  signatureFile,
  position,
  onMove,
  onPageChange,
  mode = 'MANUAL',
  autoPosition = 'RIGHT',
  onTotalPagesChange,
  signatureDims = { width: 120, height: 60 },
}: Props) {
  const isManual = mode === 'MANUAL';
  const canvasRef = useRef<HTMLCanvasElement>(null);
  const containerRef = useRef<HTMLDivElement>(null);
  const [totalPages, setTotalPages] = useState(1);
  const [dragging, setDragging] = useState(false);
  const [hasMoved, setHasMoved] = useState(false);
  const [sigSrc, setSigSrc] = useState<string | null>(null);
  const [canvasSize, setCanvasSize] = useState<{ width: number; height: number } | null>(null);
  const [pdfScale, setPdfScale] = useState(1);

  // Load signature preview URL
  useEffect(() => {
    if (!signatureFile) {
      setSigSrc(null);
      return;
    }
    const url = URL.createObjectURL(signatureFile);
    setSigSrc(url);
    return () => URL.revokeObjectURL(url);
  }, [signatureFile]);

  // Render current PDF page
  useEffect(() => {
    let cancelled = false;
    const canvas = canvasRef.current;
    if (!canvas) return;

    (async () => {
      const buf = await pdfFile.arrayBuffer();
      if (cancelled) return;
      const doc = await pdfjs.getDocument({ data: new Uint8Array(buf) }).promise;
      if (cancelled) return;
      setTotalPages(doc.numPages);
      onTotalPagesChange?.(doc.numPages);
      const pageIdx = Math.min(position.page, doc.numPages - 1);
      const page = await doc.getPage(pageIdx + 1);
      const viewport = page.getViewport({ scale: 1 });
      const scale = Math.min(600 / viewport.width, 800 / viewport.height);
      const scaled = page.getViewport({ scale });
      canvas.width = scaled.width;
      canvas.height = scaled.height;
      setCanvasSize({ width: scaled.width, height: scaled.height });
      setPdfScale(scale);
      const ctx = canvas.getContext('2d');
      if (!ctx) return;
      await page.render({ canvasContext: ctx, viewport: scaled }).promise;
    })();

    return () => {
      cancelled = true;
    };
  }, [pdfFile, position.page]);

  function handlePointerDown(e: PointerEvent<HTMLDivElement>) {
    if (!isManual) return;
    setDragging(true);
    setHasMoved(true);
    const rect = containerRef.current?.getBoundingClientRect();
    if (!rect) return;
    onMove(e.clientX - rect.left, e.clientY - rect.top, rect.width, rect.height);
  }

  function handlePointerMove(e: PointerEvent<HTMLDivElement>) {
    if (!isManual || !dragging) return;
    const rect = containerRef.current?.getBoundingClientRect();
    if (!rect) return;
    onMove(e.clientX - rect.left, e.clientY - rect.top, rect.width, rect.height);
  }

  // Pixel overlay position. Sourced from the rendered canvas size (state) so it's
  // available on the very first render after the PDF is drawn — no measurement race.
  const previewW = canvasSize?.width ?? 0;
  const previewH = canvasSize?.height ?? 0;

  // Preview-scaled signature dimensions (backend points * same scale we drew at).
  const overlayW = signatureDims.width * pdfScale;
  const overlayH = signatureDims.height * pdfScale;

  let overlayX = 0;
  let overlayY = 0;
  if (isManual) {
    overlayX = position.x * previewW;
    overlayY = (1 - position.y) * previewH;
  } else {
    // Auto: emulate backend placement — bottom corner with configured X margin (40pt) and Y offset (80pt).
    const xMarginPx = 40 * pdfScale;
    const yOffsetPx = 80 * pdfScale;
    overlayX =
      autoPosition === 'LEFT' ? xMarginPx + overlayW / 2 : previewW - xMarginPx - overlayW / 2;
    overlayY = previewH - yOffsetPx - overlayH / 2;
  }

  return (
    <div className="flex flex-col gap-3">
      <div className="flex items-center gap-2">
        <button
          type="button"
          disabled={position.page <= 0}
          onClick={() => onPageChange(position.page - 1)}
          className="rounded border border-slate-300 px-2 py-1 text-sm disabled:opacity-50"
        >
          ←
        </button>
        <span className="text-sm text-slate-600">
          Page {position.page + 1} of {totalPages}
        </span>
        <button
          type="button"
          disabled={position.page >= totalPages - 1}
          onClick={() => onPageChange(position.page + 1)}
          className="rounded border border-slate-300 px-2 py-1 text-sm disabled:opacity-50"
        >
          →
        </button>
        <span className="ml-auto text-xs text-slate-500">
          {isManual ? 'Manual plot' : `Auto: ${autoPosition === 'LEFT' ? 'bottom-left' : 'bottom-right'}`}
        </span>
      </div>
      <div
        ref={containerRef}
        onPointerDown={handlePointerDown}
        onPointerUp={() => setDragging(false)}
        onPointerLeave={() => setDragging(false)}
        onPointerMove={handlePointerMove}
        className={cn(
          'relative inline-block touch-none overflow-hidden rounded-md border border-slate-300',
          isManual && !dragging && 'cursor-grab',
          isManual && dragging && 'cursor-grabbing',
        )}
        data-testid="plot-canvas"
      >
        <canvas ref={canvasRef} />
        {sigSrc && (
          <div
            className={cn(
              'pointer-events-none absolute transition-transform duration-150 ease-out',
              isManual && dragging && 'scale-110',
            )}
            style={{
              left: overlayX - overlayW / 2,
              top: overlayY - overlayH / 2,
              width: overlayW,
              height: overlayH,
            }}
          >
            {isManual && !hasMoved && (
              <>
                <span
                  className="absolute -inset-1 rounded-md bg-blue-400/40 animate-ping"
                  aria-hidden
                />
                <span
                  className="absolute -top-6 left-1/2 -translate-x-1/2 whitespace-nowrap rounded bg-blue-600 px-2 py-0.5 text-[10px] font-medium text-white shadow-sm"
                  aria-hidden
                >
                  Drag to position
                </span>
              </>
            )}
            <img
              src={sigSrc}
              alt="Signature preview"
              draggable={false}
              className={cn(
                'h-full w-full rounded shadow-md ring-2 ring-blue-400/70',
                isManual && !dragging && 'animate-pulse',
                !isManual && 'opacity-80',
              )}
              style={{ opacity: dragging ? 0.9 : undefined }}
            />
          </div>
        )}
      </div>
      <p className="text-xs text-slate-500">
        {isManual
          ? `Click or drag on the page to position. x=${position.x.toFixed(2)}, y=${position.y.toFixed(2)} (page ${position.page + 1})`
          : 'Preview — signature lands in the corner shown. Switch to Manual Plot to drag.'}
      </p>
    </div>
  );
}
