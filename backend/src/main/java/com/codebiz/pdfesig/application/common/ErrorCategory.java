package com.codebiz.pdfesig.application.common;

import jakarta.ws.rs.core.Response.Status;

/**
 * Application-level error classification. Each category carries the HTTP status it maps to.
 * Used by {@link HandlerResult} failures to decide the response status.
 */
public enum ErrorCategory {
    BAD_REQUEST(Status.BAD_REQUEST),
    FORBIDDEN(Status.FORBIDDEN),
    NOT_FOUND(Status.NOT_FOUND),
    CONFLICT(Status.CONFLICT),
    UNPROCESSABLE(Status.UNPROCESSABLE_ENTITY),
    INTERNAL(Status.INTERNAL_SERVER_ERROR);

    private final Status httpStatus;

    ErrorCategory(Status httpStatus) {
        this.httpStatus = httpStatus;
    }

    public Status httpStatus() {
        return httpStatus;
    }
}
