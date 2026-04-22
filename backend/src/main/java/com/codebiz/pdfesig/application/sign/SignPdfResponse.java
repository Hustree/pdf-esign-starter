package com.codebiz.pdfesig.application.sign;

import com.codebiz.pdfesig.infrastructure.pdf.SignedPdf;

import java.time.Instant;

/**
 * Response payload returned from the sign-PDF use case.
 *
 * @param pdfBytes   signed PDF bytes
 * @param uniqueCode server-generated audit code
 * @param signedAt   UTC signing instant
 */
public record SignPdfResponse(byte[] pdfBytes, String uniqueCode, Instant signedAt) {
    public static SignPdfResponse from(SignedPdf signed) {
        return new SignPdfResponse(signed.bytes(), signed.uniqueCode(), signed.signedAt());
    }
}
