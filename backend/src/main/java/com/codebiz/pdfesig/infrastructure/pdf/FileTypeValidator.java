package com.codebiz.pdfesig.infrastructure.pdf;

/**
 * Magic-byte validation for uploaded files. Content-Type headers can lie; magic bytes don't.
 */
public final class FileTypeValidator {

    private static final byte[] PDF_MAGIC = { '%', 'P', 'D', 'F', '-' };
    private static final byte[] PNG_MAGIC = { (byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n' };
    private static final byte[] JPEG_MAGIC = { (byte) 0xFF, (byte) 0xD8, (byte) 0xFF };

    private FileTypeValidator() {
        // utility
    }

    public static boolean isPdf(byte[] bytes) {
        return startsWith(bytes, PDF_MAGIC);
    }

    public static boolean isPng(byte[] bytes) {
        return startsWith(bytes, PNG_MAGIC);
    }

    public static boolean isJpeg(byte[] bytes) {
        return startsWith(bytes, JPEG_MAGIC);
    }

    public static boolean isPngOrJpeg(byte[] bytes) {
        return isPng(bytes) || isJpeg(bytes);
    }

    private static boolean startsWith(byte[] bytes, byte[] prefix) {
        if (bytes == null || bytes.length < prefix.length) {
            return false;
        }
        for (int i = 0; i < prefix.length; i++) {
            if (bytes[i] != prefix[i]) {
                return false;
            }
        }
        return true;
    }
}
