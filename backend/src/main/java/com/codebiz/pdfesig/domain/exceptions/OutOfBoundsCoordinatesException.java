package com.codebiz.pdfesig.domain.exceptions;

/**
 * Thrown when manual-mode coordinates would place the signature outside the page bounds
 * after clamping, or when the target page index exceeds the document's page count.
 *
 * <p>Mapped to HTTP 400 with error code {@code OUT_OF_BOUNDS}.
 */
public class OutOfBoundsCoordinatesException extends RuntimeException {
    public OutOfBoundsCoordinatesException(String message) {
        super(message);
    }
}
