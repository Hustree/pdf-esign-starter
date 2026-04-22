package com.codebiz.pdfesig.adapter.rest;

import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.jboss.logging.Logger;

/**
 * Final safety net for exceptions escaping the CommandHandler error-recovery chain.
 * Stack traces never leak to clients — server-side log only.
 */
@Provider
public class GlobalExceptionMapper implements ExceptionMapper<Throwable> {

    private static final Logger LOG = Logger.getLogger(GlobalExceptionMapper.class);

    @Override
    public Response toResponse(Throwable exception) {
        if (exception instanceof WebApplicationException wae) {
            return wae.getResponse();
        }
        if (exception instanceof ConstraintViolationException cve) {
            LOG.debugf("Validation failed: %s", cve.getMessage());
            return Response.status(Response.Status.BAD_REQUEST)
                    .type("application/json")
                    .entity(ApiResponse.failure("VALIDATION_FAILED", cve.getMessage()))
                    .build();
        }
        LOG.errorf(exception, "Unhandled exception reached GlobalExceptionMapper");
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .type("application/json")
                .entity(ApiResponse.failure("INTERNAL_ERROR", "An unexpected error occurred"))
                .build();
    }
}
