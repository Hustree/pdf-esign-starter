import { describe, expect, it } from 'vitest';
import { renderHook, act } from '@testing-library/react';
import { useManualPlot } from './useManualPlot';

describe('useManualPlot', () => {
  it('clamps x and y to [0, 1]', () => {
    const { result } = renderHook(() => useManualPlot());
    act(() => result.current.move(-50, -50, 100, 100));
    expect(result.current.position.x).toBe(0);
    expect(result.current.position.y).toBe(1); // y inverted: pxY=0 → normY=1; but clamp applies to negative → 1
    act(() => result.current.move(200, 200, 100, 100));
    expect(result.current.position.x).toBe(1);
    expect(result.current.position.y).toBe(0);
  });

  it('inverts y axis (PDFBox origin is bottom-left)', () => {
    const { result } = renderHook(() => useManualPlot());
    act(() => result.current.move(50, 0, 100, 100));
    expect(result.current.position.y).toBe(1); // top of preview = top of page
    act(() => result.current.move(50, 100, 100, 100));
    expect(result.current.position.y).toBe(0); // bottom of preview = bottom of page
  });

  it('setPage floors at 0', () => {
    const { result } = renderHook(() => useManualPlot());
    act(() => result.current.setPage(-3));
    expect(result.current.position.page).toBe(0);
    act(() => result.current.setPage(4));
    expect(result.current.position.page).toBe(4);
  });

  it('starts with default position', () => {
    const { result } = renderHook(() => useManualPlot());
    expect(result.current.position).toEqual({ page: 0, x: 0.1, y: 0.1 });
  });
});
