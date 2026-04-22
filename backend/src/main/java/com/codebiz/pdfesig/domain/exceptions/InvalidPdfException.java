package com.codebiz.pdfesig.domain.exceptions;

/**
 * Thrown when the caller-supplied PDF cannot be parsed or fails magic-byte validation.
 *
 * <p>Mapped to HTTP 400 with error code {@code INVALID_PDF}.
 */
public class InvalidPdfException extends RuntimeException {
    public InvalidPdfException(String message) {
        super(message);
    }

    public InvalidPdfException(String message, Throwable cause) {
        super(message, cause);
    }
}
