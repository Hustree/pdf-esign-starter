package com.codebiz.pdfesig.adapter.rest;

import com.codebiz.pdfesig.application.common.HandlerResult;
import io.smallrye.mutiny.Uni;
import jakarta.ws.rs.core.Response;

import java.util.function.Function;

/**
 * Base class for REST resources. Provides a helper that converts a
 * {@code Uni<HandlerResult<T>>} into a Mutiny {@code Uni<Response>} wrapped in
 * {@link ApiResponse}.
 */
public abstract class BaseResource {

    /**
     * Map a JSON response: success → 200 + ApiResponse.success(data),
     * failure → HTTP status from category + ApiResponse.failure(code).
     */
    protected <T> Uni<Response> toJsonResponse(Uni<HandlerResult<T>> resultUni) {
        return resultUni.map(result -> switch (result) {
            case HandlerResult.Success<T> s -> Response.ok(ApiResponse.success(s.value())).build();
            case HandlerResult.Failure<T> f -> Response.status(f.category().httpStatus())
                    .entity(ApiResponse.failure(f.code(), f.code()))
                    .build();
        });
    }

    /**
     * Map a binary response: success → 200 with bytes transformed via {@code bytesFn},
     * failure → HTTP status from category + JSON ApiResponse error.
     */
    protected <T> Uni<Response> toBinaryResponse(Uni<HandlerResult<T>> resultUni,
                                                  Function<T, byte[]> bytesFn,
                                                  String contentType,
                                                  Function<T, String> filenameFn) {
        return resultUni.map(result -> switch (result) {
            case HandlerResult.Success<T> s -> Response.ok(bytesFn.apply(s.value()))
                    .type(contentType)
                    .header("Content-Disposition",
                            "attachment; filename=\"" + filenameFn.apply(s.value()) + "\"")
                    .build();
            case HandlerResult.Failure<T> f -> Response.status(f.category().httpStatus())
                    .type("application/json")
                    .entity(ApiResponse.failure(f.code(), f.code()))
                    .build();
        });
    }
}
