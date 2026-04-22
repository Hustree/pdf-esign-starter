package com.codebiz.pdfesig.domain.model;

/**
 * Normalized coordinates for manual signature placement.
 *
 * @param page zero-indexed target page (must be &ge; 0)
 * @param x    horizontal offset normalized to [0.0, 1.0] relative to page width,
 *             measured from the left edge
 * @param y    vertical offset normalized to [0.0, 1.0] relative to page height,
 *             measured from the bottom edge (PDFBox origin convention)
 * @throws IllegalArgumentException if any value is outside the valid range
 */
public record PlotCoordinates(int page, double x, double y) {
    public PlotCoordinates {
        if (page < 0) {
            throw new IllegalArgumentException("page must be >= 0, got " + page);
        }
        if (x < 0.0 || x > 1.0) {
            throw new IllegalArgumentException("x must be in [0.0, 1.0], got " + x);
        }
        if (y < 0.0 || y > 1.0) {
            throw new IllegalArgumentException("y must be in [0.0, 1.0], got " + y);
        }
    }
}
