package com.codebiz.pdfesig.application.sign;

import com.codebiz.pdfesig.domain.model.SignatureMode;
import com.codebiz.pdfesig.domain.model.SignaturePosition;
import com.codebiz.pdfesig.domain.model.SignatureSize;

import java.util.List;

/**
 * Immutable input to the sign-PDF use case. Built by the adapter layer from
 * incoming multipart form data.
 *
 * @param pdfBytes        raw PDF content
 * @param signatureBytes  raw signature image (PNG or JPEG)
 * @param userName        caller-supplied signer name
 * @param mode            AUTO or MANUAL
 * @param position        preset position when mode = AUTO (nullable when MANUAL)
 * @param size            size preset
 * @param targetPage      zero-indexed page when mode = MANUAL (nullable)
 * @param normalizedX     normalized 0..1 horizontal position when mode = MANUAL (nullable)
 * @param normalizedY     normalized 0..1 vertical position when mode = MANUAL (nullable)
 * @param specificPages   override target pages; if non-empty takes precedence over targetPage
 */
public record SignPdfCommand(
        byte[] pdfBytes,
        byte[] signatureBytes,
        String userName,
        SignatureMode mode,
        SignaturePosition position,
        SignatureSize size,
        Integer targetPage,
        Double normalizedX,
        Double normalizedY,
        List<Integer> specificPages
) {
}
