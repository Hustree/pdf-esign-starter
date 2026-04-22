package com.codebiz.pdfesig.domain.model;

/**
 * Placement mode for a signature on a PDF.
 *
 * <p>{@link #AUTO} places the signature at a preset position (see {@link SignaturePosition}).
 * {@link #MANUAL} uses caller-supplied normalized coordinates (see {@link PlotCoordinates}).
 */
public enum SignatureMode {
    AUTO,
    MANUAL
}
