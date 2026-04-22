package com.codebiz.pdfesig.domain.exceptions;

/**
 * Thrown when the signature image is not a valid PNG or JPEG (magic-byte check fails)
 * or exceeds the configured size limit.
 *
 * <p>Mapped to HTTP 400 with error code {@code INVALID_SIGNATURE_IMAGE}.
 */
public class InvalidSignatureImageException extends RuntimeException {
    public InvalidSignatureImageException(String message) {
        super(message);
    }
}
