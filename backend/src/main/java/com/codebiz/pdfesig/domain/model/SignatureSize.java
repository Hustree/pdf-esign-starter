package com.codebiz.pdfesig.domain.model;

/**
 * Signature size preset. Actual pixel dimensions are resolved from configuration
 * (see {@code app.signature.size.*} properties) at render time.
 */
public enum SignatureSize {
    SMALL,
    MEDIUM,
    LARGE
}
