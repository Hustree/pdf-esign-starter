package com.codebiz.pdfesig.infrastructure.audit;

import com.codebiz.pdfesig.domain.audit.AuditEntry;
import io.smallrye.mutiny.Uni;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Non-persistent {@link AuditRepository} implementation for tests and dry runs.
 * Not CDI-annotated; instantiate directly in tests or provide via {@code @Produces}.
 */
public class InMemoryAuditRepository implements AuditRepository {

    private final List<AuditEntry> entries = new CopyOnWriteArrayList<>();

    @Override
    public Uni<Void> persist(AuditEntry entry) {
        entries.add(entry);
        return Uni.createFrom().voidItem();
    }

    public List<AuditEntry> all() {
        return List.copyOf(entries);
    }
}
