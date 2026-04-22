package com.codebiz.pdfesig.domain.audit;

import com.codebiz.pdfesig.domain.model.PlotCoordinates;
import com.codebiz.pdfesig.domain.model.SignatureMode;
import com.codebiz.pdfesig.domain.model.SignatureSize;

import java.time.Instant;
import java.util.Objects;

/**
 * Immutable audit record of a single PDF signing event.
 * Written to the configured audit sink (file by default).
 *
 * @param uniqueCode    server-generated UUID for this signing event
 * @param userName      caller-supplied name, already sanitized at log boundary
 * @param signedAt      UTC instant the signing completed
 * @param mode          AUTO or MANUAL
 * @param size          signature size preset applied
 * @param coordinates   nullable; populated only when mode = MANUAL
 * @param pagesSigned   number of pages that received a signature
 */
public record AuditEntry(
        String uniqueCode,
        String userName,
        Instant signedAt,
        SignatureMode mode,
        SignatureSize size,
        PlotCoordinates coordinates,
        int pagesSigned
) {
    public AuditEntry {
        Objects.requireNonNull(uniqueCode, "uniqueCode");
        Objects.requireNonNull(userName, "userName");
        Objects.requireNonNull(signedAt, "signedAt");
        Objects.requireNonNull(mode, "mode");
        Objects.requireNonNull(size, "size");
        if (pagesSigned < 1) {
            throw new IllegalArgumentException("pagesSigned must be >= 1");
        }
        if (mode == SignatureMode.MANUAL && coordinates == null) {
            throw new IllegalArgumentException("coordinates required when mode=MANUAL");
        }
    }
}
