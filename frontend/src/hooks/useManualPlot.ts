import { useCallback, useState } from 'react';

export interface PlotPosition {
  page: number;
  x: number; // normalized 0..1
  y: number; // normalized 0..1
}

export interface UseManualPlotResult {
  position: PlotPosition;
  move: (pxX: number, pxY: number, previewWidth: number, previewHeight: number) => void;
  setPage: (page: number) => void;
}

/** Tracks a draggable signature overlay with normalized coordinates + clamp to page bounds. */
export function useManualPlot(initial: PlotPosition = { page: 0, x: 0.1, y: 0.1 }): UseManualPlotResult {
  const [position, setPosition] = useState<PlotPosition>(initial);

  const move = useCallback(
    (pxX: number, pxY: number, previewWidth: number, previewHeight: number) => {
      if (previewWidth <= 0 || previewHeight <= 0) return;
      const normX = Math.max(0, Math.min(1, pxX / previewWidth));
      // PDFBox y-axis is bottom-up; invert here so UI drags feel natural.
      const normY = Math.max(0, Math.min(1, 1 - pxY / previewHeight));
      setPosition((prev) => ({ ...prev, x: normX, y: normY }));
    },
    [],
  );

  const setPage = useCallback(
    (page: number) => setPosition((prev) => ({ ...prev, page: Math.max(0, page) })),
    [],
  );

  return { position, move, setPage };
}
