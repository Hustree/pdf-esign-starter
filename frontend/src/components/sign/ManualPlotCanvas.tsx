import { useEffect, useRef, useState, type PointerEvent } from 'react';
import * as pdfjs from 'pdfjs-dist';
import pdfjsWorker from 'pdfjs-dist/build/pdf.worker.min.mjs?url';
import type { PlotPosition } from '../../hooks/useManualPlot';

pdfjs.GlobalWorkerOptions.workerSrc = pdfjsWorker;

interface Props {
  pdfFile: File;
  signatureFile: File | null;
  position: PlotPosition;
  onMove: (pxX: number, pxY: number, previewW: number, previewH: number) => void;
  onPageChange: (page: number) => void;
}

export function ManualPlotCanvas({
  pdfFile,
  signatureFile,
  position,
  onMove,
  onPageChange,
}: Props) {
  const canvasRef = useRef<HTMLCanvasElement>(null);
  const containerRef = useRef<HTMLDivElement>(null);
  const [totalPages, setTotalPages] = useState(1);
  const [dragging, setDragging] = useState(false);
  const [sigSrc, setSigSrc] = useState<string | null>(null);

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
      const pageIdx = Math.min(position.page, doc.numPages - 1);
      const page = await doc.getPage(pageIdx + 1);
      const viewport = page.getViewport({ scale: 1 });
      const scale = Math.min(600 / viewport.width, 800 / viewport.height);
      const scaled = page.getViewport({ scale });
      canvas.width = scaled.width;
      canvas.height = scaled.height;
      const ctx = canvas.getContext('2d');
      if (!ctx) return;
      await page.render({ canvasContext: ctx, viewport: scaled }).promise;
    })();

    return () => {
      cancelled = true;
    };
  }, [pdfFile, position.page]);

  function handlePointer(e: PointerEvent<HTMLDivElement>) {
    if (!dragging) return;
    const rect = containerRef.current?.getBoundingClientRect();
    if (!rect) return;
    const pxX = e.clientX - rect.left;
    const pxY = e.clientY - rect.top;
    onMove(pxX, pxY, rect.width, rect.height);
  }

  // Pixel position of the overlay (derive from normalized)
  const rect = containerRef.current?.getBoundingClientRect();
  const overlayX = rect ? position.x * rect.width : 0;
  const overlayY = rect ? (1 - position.y) * rect.height : 0; // invert back for screen space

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
      </div>
      <div
        ref={containerRef}
        onPointerDown={() => setDragging(true)}
        onPointerUp={() => setDragging(false)}
        onPointerLeave={() => setDragging(false)}
        onPointerMove={handlePointer}
        className="relative inline-block touch-none border border-slate-300"
        data-testid="plot-canvas"
      >
        <canvas ref={canvasRef} />
        {sigSrc && (
          <img
            src={sigSrc}
            alt="Signature preview"
            draggable={false}
            style={{
              position: 'absolute',
              left: overlayX - 40,
              top: overlayY - 20,
              width: 80,
              height: 40,
              opacity: 0.7,
              pointerEvents: 'none',
            }}
          />
        )}
      </div>
      <p className="text-xs text-slate-500">
        Drag the signature to position it. Coordinates: page {position.page}, x={position.x.toFixed(2)}, y={position.y.toFixed(2)}
      </p>
    </div>
  );
}
