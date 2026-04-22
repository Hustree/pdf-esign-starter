package com.codebiz.pdfesig.application.sign;

import com.codebiz.pdfesig.application.common.ErrorCategory;
import com.codebiz.pdfesig.application.common.HandlerResult;
import com.codebiz.pdfesig.config.FeatureFlags;
import com.codebiz.pdfesig.domain.exceptions.InvalidPdfException;
import com.codebiz.pdfesig.domain.model.SignatureMode;
import com.codebiz.pdfesig.domain.model.SignaturePosition;
import com.codebiz.pdfesig.domain.model.SignatureSize;
import com.codebiz.pdfesig.infrastructure.audit.InMemoryAuditRepository;
import com.codebiz.pdfesig.infrastructure.pdf.PdfBoxSigner;
import com.codebiz.pdfesig.infrastructure.pdf.SignedPdf;
import io.smallrye.mutiny.Uni;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SignPdfCommandHandlerTest {

    PdfBoxSigner signer;
    InMemoryAuditRepository auditRepo;
    FeatureFlags flags;
    SignPdfCommandHandler handler;

    @BeforeEach
    void setup() {
        signer = mock(PdfBoxSigner.class);
        auditRepo = new InMemoryAuditRepository();
        flags = mock(FeatureFlags.class, org.mockito.Mockito.RETURNS_DEEP_STUBS);
        when(flags.features().manualPlot().enabled()).thenReturn(true);
        handler = new SignPdfCommandHandler(signer, auditRepo, flags);
    }

    private SignPdfCommand autoCommand() {
        return new SignPdfCommand(
                new byte[] { '%', 'P', 'D', 'F', '-' },
                new byte[] { (byte) 0x89, 'P', 'N', 'G' },
                "Jane Doe",
                SignatureMode.AUTO,
                SignaturePosition.RIGHT,
                SignatureSize.MEDIUM,
                null, null, null, null
        );
    }

    @Test
    void happy_path_returns_success_and_persists_audit() {
        when(signer.sign(any())).thenReturn(Uni.createFrom().item(
                new SignedPdf(new byte[] { '%', 'P', 'D', 'F' }, "code-1", Instant.now(), 1)));

        HandlerResult<SignPdfResponse> result =
                handler.handle(autoCommand()).await().indefinitely();

        assertThat(result.isSuccess()).isTrue();
        assertThat(auditRepo.all()).hasSize(1);
        assertThat(auditRepo.all().get(0).uniqueCode()).isEqualTo("code-1");
    }

    @Test
    void manual_mode_rejected_when_feature_disabled() {
        when(flags.features().manualPlot().enabled()).thenReturn(false);

        SignPdfCommand cmd = new SignPdfCommand(
                new byte[] { '%', 'P', 'D', 'F', '-' },
                new byte[] { (byte) 0x89, 'P', 'N', 'G' },
                "Jane Doe",
                SignatureMode.MANUAL,
                null,
                SignatureSize.MEDIUM,
                0, 0.5, 0.5, null
        );

        HandlerResult<SignPdfResponse> result =
                handler.handle(cmd).await().indefinitely();

        assertThat(result.isFailure()).isTrue();
        HandlerResult.Failure<SignPdfResponse> failure =
                (HandlerResult.Failure<SignPdfResponse>) result;
        assertThat(failure.code()).isEqualTo("FEATURE_DISABLED");
        assertThat(failure.category()).isEqualTo(ErrorCategory.FORBIDDEN);
        assertThat(auditRepo.all()).isEmpty();
    }

    @Test
    void invalid_pdf_exception_becomes_failure() {
        when(signer.sign(any())).thenReturn(
                Uni.createFrom().failure(new InvalidPdfException("bad pdf")));

        HandlerResult<SignPdfResponse> result =
                handler.handle(autoCommand()).await().indefinitely();

        assertThat(result.isFailure()).isTrue();
        assertThat(((HandlerResult.Failure<SignPdfResponse>) result).code())
                .isEqualTo("INVALID_PDF");
        assertThat(auditRepo.all()).isEmpty();
    }
}
