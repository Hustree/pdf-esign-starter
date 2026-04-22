package com.codebiz.pdfesig.infrastructure.logging;

/**
 * Sanitizes user-supplied strings before they are emitted to logs, to prevent
 * log-injection attacks (CRLF) and to cap runaway length.
 *
 * <p>Always call {@code LogSanitizer.sanitize(value)} on caller-supplied data before
 * passing it to a logger.
 */
public final class LogSanitizer {

    private static final int MAX_LENGTH = 200;
    private static final String TRUNCATION_SUFFIX = "... [truncated]";

    private LogSanitizer() {
        // utility
    }

    /**
     * Replace control characters with spaces and cap length.
     *
     * @param value nullable user-provided value
     * @return safe-to-log representation
     */
    public static String sanitize(String value) {
        if (value == null) {
            return "[null]";
        }
        String stripped = value.replaceAll("[\\p{Cntrl}]", " ");
        if (stripped.length() > MAX_LENGTH) {
            return stripped.substring(0, MAX_LENGTH) + TRUNCATION_SUFFIX;
        }
        return stripped;
    }
}
