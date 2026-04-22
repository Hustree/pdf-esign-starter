package com.codebiz.pdfesig.infrastructure.audit;

import com.codebiz.pdfesig.domain.audit.AuditEntry;
import com.codebiz.pdfesig.domain.model.PlotCoordinates;
import com.codebiz.pdfesig.domain.model.SignatureMode;
import com.codebiz.pdfesig.domain.model.SignatureSize;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class FileAuditRepositoryTest {

    @Test
    void persists_entry_as_json_line(@TempDir Path tempDir) throws IOException {
        Path auditFile = tempDir.resolve("audit.log");
        FileAuditRepository repo = new FileAuditRepository(auditFile.toString());

        AuditEntry entry = new AuditEntry(
                "abc-123",
                "Jane Doe",
                Instant.parse("2026-04-22T10:15:30Z"),
                SignatureMode.AUTO,
                SignatureSize.MEDIUM,
                null,
                1
        );
        repo.persist(entry).await().indefinitely();

        List<String> lines = Files.readAllLines(auditFile);
        assertThat(lines).hasSize(1);
        assertThat(lines.get(0))
                .contains("\"uniqueCode\":\"abc-123\"")
                .contains("\"userName\":\"Jane Doe\"")
                .contains("\"mode\":\"AUTO\"")
                .contains("\"size\":\"MEDIUM\"")
                .contains("\"pagesSigned\":1");
    }

    @Test
    void appends_multiple_entries(@TempDir Path tempDir) throws IOException {
        Path auditFile = tempDir.resolve("audit.log");
        FileAuditRepository repo = new FileAuditRepository(auditFile.toString());

        for (int i = 0; i < 3; i++) {
            AuditEntry entry = new AuditEntry(
                    "code-" + i,
                    "User " + i,
                    Instant.now(),
                    SignatureMode.MANUAL,
                    SignatureSize.SMALL,
                    new PlotCoordinates(0, 0.5, 0.5),
                    1
            );
            repo.persist(entry).await().indefinitely();
        }

        List<String> lines = Files.readAllLines(auditFile);
        assertThat(lines).hasSize(3);
    }
}
