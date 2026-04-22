package com.codebiz.pdfesig.infrastructure.audit;

import com.codebiz.pdfesig.domain.audit.AuditEntry;
import io.smallrye.mutiny.Uni;

/**
 * Persists {@link AuditEntry} records. Implementations may write to file, DB, or memory.
 * The active implementation is selected by Quarkus DI based on configuration/profile.
 */
public interface AuditRepository {

    /**
     * Persist the given entry.
     *
     * @return a Uni that completes when the write has succeeded
     */
    Uni<Void> persist(AuditEntry entry);
}
