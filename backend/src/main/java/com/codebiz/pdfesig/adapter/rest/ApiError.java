package com.codebiz.pdfesig.adapter.rest;

/**
 * Error payload inside {@link ApiResponse}.
 *
 * @param code    machine-readable error code (e.g. {@code INVALID_PDF})
 * @param message human-readable message
 */
public record ApiError(String code, String message) {
}
