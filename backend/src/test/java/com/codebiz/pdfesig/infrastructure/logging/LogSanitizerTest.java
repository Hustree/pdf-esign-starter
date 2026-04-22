package com.codebiz.pdfesig.infrastructure.logging;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class LogSanitizerTest {

    @Test
    void null_becomes_bracketed_null() {
        assertThat(LogSanitizer.sanitize(null)).isEqualTo("[null]");
    }

    @Test
    void plain_string_is_unchanged() {
        assertThat(LogSanitizer.sanitize("Jane Doe")).isEqualTo("Jane Doe");
    }

    @Test
    void control_characters_are_stripped() {
        assertThat(LogSanitizer.sanitize("Jane\nDoe")).isEqualTo("Jane Doe");
        assertThat(LogSanitizer.sanitize("tab\there")).isEqualTo("tab here");
        assertThat(LogSanitizer.sanitize("cr\rlf")).isEqualTo("cr lf");
    }

    @Test
    void crlf_injection_is_neutralized() {
        String malicious = "admin\r\n[INFO] FAKE LOG LINE";
        assertThat(LogSanitizer.sanitize(malicious))
                .doesNotContain("\r")
                .doesNotContain("\n");
    }

    @Test
    void over_max_length_is_truncated() {
        String longValue = "a".repeat(500);
        String result = LogSanitizer.sanitize(longValue);
        assertThat(result).hasSize(200 + "... [truncated]".length());
        assertThat(result).endsWith("... [truncated]");
    }
}
