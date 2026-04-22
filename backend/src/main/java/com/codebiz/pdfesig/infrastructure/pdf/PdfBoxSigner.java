package com.codebiz.pdfesig.infrastructure.pdf;

import com.codebiz.pdfesig.application.sign.SignPdfCommand;
import com.codebiz.pdfesig.config.FeatureFlags;
import com.codebiz.pdfesig.domain.exceptions.InvalidPdfException;
import com.codebiz.pdfesig.domain.exceptions.InvalidSignatureImageException;
import com.codebiz.pdfesig.domain.exceptions.OutOfBoundsCoordinatesException;
import com.codebiz.pdfesig.domain.model.SignatureMode;
import com.codebiz.pdfesig.domain.model.SignatureSize;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.PDPageContentStream.AppendMode;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.jboss.logging.Logger;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * PDFBox-backed signer. Orchestrates validation, coordinate math, overlay rendering,
 * and output. Returns a {@link SignedPdf} via Mutiny {@link Uni} to match the reactive
 * contract used throughout the application layer.
 */
@ApplicationScoped
public class PdfBoxSigner {

    private static final Logger LOG = Logger.getLogger(PdfBoxSigner.class);
    private static final float AUTO_Y_OFFSET = 80f;
    private static final float AUTO_X_MARGIN = 40f;

    private final FeatureFlags flags;
    private final SignatureOverlayRenderer overlayRenderer;

    @Inject
    public PdfBoxSigner(FeatureFlags flags, SignatureOverlayRenderer overlayRenderer) {
        this.flags = flags;
        this.overlayRenderer = overlayRenderer;
    }

    public Uni<SignedPdf> sign(SignPdfCommand cmd) {
        return Uni.createFrom().item(() -> doSign(cmd));
    }

    private SignedPdf doSign(SignPdfCommand cmd) {
        if (!FileTypeValidator.isPdf(cmd.pdfBytes())) {
            throw new InvalidPdfException("Uploaded file is not a PDF");
        }
        if (!FileTypeValidator.isPngOrJpeg(cmd.signatureBytes())) {
            throw new InvalidSignatureImageException("Signature must be PNG or JPEG");
        }

        String uniqueCode = UUID.randomUUID().toString();
        Instant signedAt = Instant.now();

        try (PDDocument doc = Loader.loadPDF(cmd.pdfBytes())) {
            int totalPages = doc.getNumberOfPages();
            if (totalPages == 0) {
                throw new InvalidPdfException("PDF has no pages");
            }

            List<Integer> targetPages = resolveTargetPages(cmd, totalPages);
            PDImageXObject sigImage = PDImageXObject.createFromByteArray(
                    doc, cmd.signatureBytes(), "signature");
            byte[] overlayBytes = overlayRenderer.render(cmd.userName(), signedAt, uniqueCode);
            PDImageXObject overlayImage = PDImageXObject.createFromByteArray(
                    doc, overlayBytes, "overlay");

            int[] dims = resolveDimensions(cmd.size());

            for (int pageIdx : targetPages) {
                PDPage page = doc.getPage(pageIdx);
                PDRectangle box = page.getMediaBox();
                float[] xy = resolveXY(cmd, box, dims);

                try (PDPageContentStream content = new PDPageContentStream(
                        doc, page, AppendMode.APPEND, true, true)) {
                    content.drawImage(sigImage, xy[0], xy[1], dims[0], dims[1]);
                    content.drawImage(overlayImage, xy[0], xy[1] - 22, dims[0], 20);
                    if (flags.features().border().enabled()) {
                        content.setLineWidth(1f);
                        content.addRect(xy[0] - 2, xy[1] - 24, dims[0] + 4, dims[1] + 28);
                        content.stroke();
                    }
                }
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            doc.save(out);
            return new SignedPdf(out.toByteArray(), uniqueCode, signedAt, targetPages.size());
        } catch (IOException e) {
            LOG.errorf(e, "PDF signing failed");
            throw new InvalidPdfException("Failed to process PDF", e);
        }
    }

    private List<Integer> resolveTargetPages(SignPdfCommand cmd, int totalPages) {
        if (cmd.specificPages() != null && !cmd.specificPages().isEmpty()) {
            for (int p : cmd.specificPages()) {
                if (p < 0 || p >= totalPages) {
                    throw new OutOfBoundsCoordinatesException(
                            "Page index " + p + " out of range [0, " + totalPages + ")");
                }
            }
            return cmd.specificPages();
        }
        if (cmd.mode() == SignatureMode.MANUAL && cmd.targetPage() != null) {
            if (cmd.targetPage() < 0 || cmd.targetPage() >= totalPages) {
                throw new OutOfBoundsCoordinatesException(
                        "Target page " + cmd.targetPage() + " out of range [0, " + totalPages + ")");
            }
            return List.of(cmd.targetPage());
        }
        return List.of(totalPages - 1);
    }

    private int[] resolveDimensions(SignatureSize size) {
        var s = flags.signature().size();
        return switch (size) {
            case SMALL -> new int[] { s.small().width(), s.small().height() };
            case MEDIUM -> new int[] { s.medium().width(), s.medium().height() };
            case LARGE -> new int[] { s.large().width(), s.large().height() };
        };
    }

    private float[] resolveXY(SignPdfCommand cmd, PDRectangle box, int[] dims) {
        float pageWidth = box.getWidth();
        float pageHeight = box.getHeight();
        if (cmd.mode() == SignatureMode.MANUAL
                && cmd.normalizedX() != null && cmd.normalizedY() != null) {
            float x = (float) (cmd.normalizedX() * pageWidth);
            float y = (float) (cmd.normalizedY() * pageHeight);
            x = Math.max(0, Math.min(x, pageWidth - dims[0]));
            y = Math.max(0, Math.min(y, pageHeight - dims[1]));
            return new float[] { x, y };
        }
        float y = AUTO_Y_OFFSET;
        float x = switch (cmd.position()) {
            case LEFT -> AUTO_X_MARGIN;
            case RIGHT -> pageWidth - dims[0] - AUTO_X_MARGIN;
        };
        return new float[] { x, y };
    }
}
