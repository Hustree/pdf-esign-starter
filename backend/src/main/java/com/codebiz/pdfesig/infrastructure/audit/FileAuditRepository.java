package com.codebiz.pdfesig.infrastructure.audit;

import com.codebiz.pdfesig.domain.audit.AuditEntry;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.quarkus.arc.DefaultBean;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

/**
 * Default {@link AuditRepository} implementation that appends one JSON line per entry
 * to the file configured by {@code app.audit.file-path}.
 */
@ApplicationScoped
@DefaultBean
public class FileAuditRepository implements AuditRepository {

    private static final Logger LOG = Logger.getLogger(FileAuditRepository.class);

    private final Path auditPath;
    private final ObjectMapper mapper;

    @Inject
    public FileAuditRepository(@ConfigProperty(name = "app.audit.file-path") String auditFilePath) {
        this.auditPath = Paths.get(auditFilePath);
        this.mapper = JsonMapper.builder()
                .addModule(new JavaTimeModule())
                .build();
    }

    @Override
    public Uni<Void> persist(AuditEntry entry) {
        return Uni.createFrom().item(() -> {
            try {
                Path parent = auditPath.toAbsolutePath().getParent();
                if (parent != null) {
                    Files.createDirectories(parent);
                }
                String json = mapper.writeValueAsString(entry);
                Files.writeString(auditPath, json + System.lineSeparator(),
                        StandardOpenOption.CREATE,
                        StandardOpenOption.APPEND);
                return null;
            } catch (IOException e) {
                LOG.errorf(e, "Failed to persist audit entry for code=%s", entry.uniqueCode());
                throw new RuntimeException("Audit persistence failed", e);
            }
        }).replaceWithVoid();
    }
}
