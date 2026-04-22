package com.codebiz.pdfesig.infrastructure.pdf;

import com.codebiz.pdfesig.application.sign.SignPdfCommand;
import com.codebiz.pdfesig.domain.exceptions.InvalidPdfException;
import com.codebiz.pdfesig.domain.exceptions.InvalidSignatureImageException;
import com.codebiz.pdfesig.domain.model.SignatureMode;
import com.codebiz.pdfesig.domain.model.SignaturePosition;
import com.codebiz.pdfesig.domain.model.SignatureSize;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@QuarkusTest
class PdfBoxSignerTest {

    @Inject
    PdfBoxSigner signer;

    private byte[] samplePdf() throws IOException {
        return Files.readAllBytes(Paths.get("../examples/sample-document.pdf"));
    }

    private byte[] sampleSignature() throws IOException {
        return Files.readAllBytes(Paths.get("../examples/sample-signature.png"));
    }

    @Test
    void signs_valid_pdf_in_auto_mode() throws IOException {
        SignPdfCommand cmd = new SignPdfCommand(
                samplePdf(),
                sampleSignature(),
                "Jane Doe",
                SignatureMode.AUTO,
                SignaturePosition.RIGHT,
                SignatureSize.MEDIUM,
                null, null, null, null
        );

        SignedPdf result = signer.sign(cmd).await().indefinitely();

        assertThat(result.bytes()).isNotEmpty();
        assertThat(result.uniqueCode()).isNotBlank();
        assertThat(result.pagesSigned()).isEqualTo(1);
        assertThat(FileTypeValidator.isPdf(result.bytes())).isTrue();

        try (PDDocument doc = Loader.loadPDF(result.bytes())) {
            assertThat(doc.getNumberOfPages()).isGreaterThan(0);
        }
    }

    @Test
    void rejects_non_pdf_bytes() throws IOException {
        SignPdfCommand cmd = new SignPdfCommand(
                "not a pdf".getBytes(),
                sampleSignature(),
                "Jane Doe",
                SignatureMode.AUTO,
                SignaturePosition.RIGHT,
                SignatureSize.MEDIUM,
                null, null, null, null
        );

        assertThatThrownBy(() -> signer.sign(cmd).await().indefinitely())
                .isInstanceOf(InvalidPdfException.class);
    }

    @Test
    void rejects_non_image_signature() throws IOException {
        SignPdfCommand cmd = new SignPdfCommand(
                samplePdf(),
                "not an image".getBytes(),
                "Jane Doe",
                SignatureMode.AUTO,
                SignaturePosition.RIGHT,
                SignatureSize.MEDIUM,
                null, null, null, null
        );

        assertThatThrownBy(() -> signer.sign(cmd).await().indefinitely())
                .isInstanceOf(InvalidSignatureImageException.class);
    }
}
