package com.codebiz.pdfesig.application.common;

/**
 * Either a successful value of type T or a failure with a code and category.
 * Used as the return payload of all CommandHandlers so expected failures are expressed
 * in the type system instead of via exceptions.
 */
public sealed interface HandlerResult<T> permits HandlerResult.Success, HandlerResult.Failure {

    boolean isSuccess();

    default boolean isFailure() {
        return !isSuccess();
    }

    static <T> HandlerResult<T> success(T value) {
        return new Success<>(value);
    }

    static <T> HandlerResult<T> failure(String code, ErrorCategory category) {
        return new Failure<>(code, category);
    }

    record Success<T>(T value) implements HandlerResult<T> {
        @Override public boolean isSuccess() { return true; }
    }

    record Failure<T>(String code, ErrorCategory category) implements HandlerResult<T> {
        @Override public boolean isSuccess() { return false; }
    }
}
