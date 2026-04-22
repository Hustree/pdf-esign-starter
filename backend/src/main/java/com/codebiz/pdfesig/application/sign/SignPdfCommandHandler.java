package com.codebiz.pdfesig.application.sign;

import com.codebiz.pdfesig.application.common.ErrorCategory;
import com.codebiz.pdfesig.application.common.HandlerResult;
import com.codebiz.pdfesig.config.FeatureFlags;
import com.codebiz.pdfesig.domain.audit.AuditEntry;
import com.codebiz.pdfesig.domain.exceptions.InvalidPdfException;
import com.codebiz.pdfesig.domain.exceptions.InvalidSignatureImageException;
import com.codebiz.pdfesig.domain.exceptions.OutOfBoundsCoordinatesException;
import com.codebiz.pdfesig.domain.model.PlotCoordinates;
import com.codebiz.pdfesig.domain.model.SignatureMode;
import com.codebiz.pdfesig.infrastructure.audit.AuditRepository;
import com.codebiz.pdfesig.infrastructure.logging.LogSanitizer;
import com.codebiz.pdfesig.infrastructure.pdf.PdfBoxSigner;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.jboss.logging.Logger;

/**
 * Orchestrates the sign-PDF use case. Checks feature flags, delegates PDF work to
 * {@link PdfBoxSigner}, persists an audit entry on success.
 */
@ApplicationScoped
public class SignPdfCommandHandler {

    private static final Logger LOG = Logger.getLogger(SignPdfCommandHandler.class);

    private final PdfBoxSigner signer;
    private final AuditRepository auditRepo;
    private final FeatureFlags flags;

    @Inject
    public SignPdfCommandHandler(PdfBoxSigner signer, AuditRepository auditRepo, FeatureFlags flags) {
        this.signer = signer;
        this.auditRepo = auditRepo;
        this.flags = flags;
    }

    public Uni<HandlerResult<SignPdfResponse>> handle(SignPdfCommand cmd) {
        if (cmd.mode() == SignatureMode.MANUAL && !flags.features().manualPlot().enabled()) {
            LOG.infof("Rejected MANUAL request for user=%s: feature disabled",
                    LogSanitizer.sanitize(cmd.userName()));
            return Uni.createFrom().item(
                    HandlerResult.failure("FEATURE_DISABLED", ErrorCategory.FORBIDDEN));
        }

        LOG.infof("Signing PDF for user=%s mode=%s",
                LogSanitizer.sanitize(cmd.userName()), cmd.mode());

        return signer.sign(cmd)
                .chain(signed -> {
                    AuditEntry entry = new AuditEntry(
                            signed.uniqueCode(),
                            cmd.userName(),
                            signed.signedAt(),
                            cmd.mode(),
                            cmd.size(),
                            cmd.mode() == SignatureMode.MANUAL && cmd.normalizedX() != null
                                    ? new PlotCoordinates(
                                        cmd.targetPage() == null ? 0 : cmd.targetPage(),
                                        cmd.normalizedX(),
                                        cmd.normalizedY())
                                    : null,
                            signed.pagesSigned());
                    return auditRepo.persist(entry)
                            .replaceWith(HandlerResult.<SignPdfResponse>success(
                                    SignPdfResponse.from(signed)));
                })
                .onFailure(InvalidPdfException.class)
                    .recoverWithItem(() -> HandlerResult.failure("INVALID_PDF", ErrorCategory.BAD_REQUEST))
                .onFailure(InvalidSignatureImageException.class)
                    .recoverWithItem(() -> HandlerResult.failure("INVALID_SIGNATURE_IMAGE", ErrorCategory.BAD_REQUEST))
                .onFailure(OutOfBoundsCoordinatesException.class)
                    .recoverWithItem(() -> HandlerResult.failure("OUT_OF_BOUNDS", ErrorCategory.BAD_REQUEST));
    }
}
