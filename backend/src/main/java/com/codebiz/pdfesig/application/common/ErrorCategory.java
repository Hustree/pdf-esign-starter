package com.codebiz.pdfesig.application.common;

import jakarta.ws.rs.core.Response.Status;
import jakarta.ws.rs.core.Response.StatusType;

/**
 * Application-level error classification. Each category carries the HTTP status it maps to.
 * Used by {@link HandlerResult} failures to decide the response status.
 */
public enum ErrorCategory {
    BAD_REQUEST(Status.BAD_REQUEST),
    FORBIDDEN(Status.FORBIDDEN),
    NOT_FOUND(Status.NOT_FOUND),
    CONFLICT(Status.CONFLICT),
    UNPROCESSABLE(new StatusType() {
        @Override public int getStatusCode() { return 422; }
        @Override public Status.Family getFamily() { return Status.Family.CLIENT_ERROR; }
        @Override public String getReasonPhrase() { return "Unprocessable Entity"; }
    }),
    INTERNAL(Status.INTERNAL_SERVER_ERROR);

    private final StatusType httpStatus;

    ErrorCategory(StatusType httpStatus) {
        this.httpStatus = httpStatus;
    }

    public StatusType httpStatus() {
        return httpStatus;
    }
}
