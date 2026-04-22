package com.codebiz.pdfesig.domain.exceptions;

/**
 * Thrown when a feature flag gate rejects a request.
 *
 * <p>Mapped to HTTP 403 with error code {@code FEATURE_DISABLED}.
 */
public class FeatureDisabledException extends RuntimeException {
    public FeatureDisabledException(String featureName) {
        super("Feature disabled: " + featureName);
    }
}
