package com.codebiz.pdfesig.application.common;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class HandlerResultTest {

    @Test
    void success_holds_value() {
        HandlerResult<String> result = HandlerResult.success("hello");
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.isFailure()).isFalse();
        assertThat(((HandlerResult.Success<String>) result).value()).isEqualTo("hello");
    }

    @Test
    void failure_holds_code_and_category() {
        HandlerResult<String> result = HandlerResult.failure("NOT_FOUND", ErrorCategory.NOT_FOUND);
        assertThat(result.isSuccess()).isFalse();
        assertThat(result.isFailure()).isTrue();
        HandlerResult.Failure<String> failure = (HandlerResult.Failure<String>) result;
        assertThat(failure.code()).isEqualTo("NOT_FOUND");
        assertThat(failure.category()).isEqualTo(ErrorCategory.NOT_FOUND);
    }
}
