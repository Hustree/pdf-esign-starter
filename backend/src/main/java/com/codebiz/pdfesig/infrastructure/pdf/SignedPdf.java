package com.codebiz.pdfesig.infrastructure.pdf;

import java.time.Instant;

/**
 * Result of a signing operation.
 *
 * @param bytes      signed PDF content
 * @param uniqueCode server-generated audit code
 * @param signedAt   UTC instant the signing completed
 * @param pagesSigned number of pages modified
 */
public record SignedPdf(byte[] bytes, String uniqueCode, Instant signedAt, int pagesSigned) {
}
