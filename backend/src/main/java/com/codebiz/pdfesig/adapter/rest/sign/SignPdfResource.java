package com.codebiz.pdfesig.adapter.rest.sign;

import com.codebiz.pdfesig.adapter.rest.BaseResource;
import com.codebiz.pdfesig.adapter.rest.sign.dto.SignPdfRequest;
import com.codebiz.pdfesig.application.sign.SignPdfCommand;
import com.codebiz.pdfesig.application.sign.SignPdfCommandHandler;
import com.codebiz.pdfesig.application.sign.SignPdfResponse;
import com.codebiz.pdfesig.domain.model.SignatureMode;
import com.codebiz.pdfesig.domain.model.SignaturePosition;
import com.codebiz.pdfesig.domain.model.SignatureSize;
import io.smallrye.mutiny.Uni;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Response;
import org.jboss.resteasy.reactive.MultipartForm;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * REST endpoint for signing a PDF. Binds multipart form data, converts to
 * {@link SignPdfCommand}, delegates to the handler, returns the signed PDF bytes
 * or a JSON error envelope.
 */
@Path("/api/sign")
public class SignPdfResource extends BaseResource {

    private final SignPdfCommandHandler handler;

    @Inject
    public SignPdfResource(SignPdfCommandHandler handler) {
        this.handler = handler;
    }

    @POST
    public Uni<Response> sign(@MultipartForm @Valid SignPdfRequest form) throws IOException {
        byte[] pdfBytes = readAll(form.pdfFile);
        byte[] signatureBytes = readAll(form.signatureFile);

        SignPdfCommand cmd = new SignPdfCommand(
                pdfBytes,
                signatureBytes,
                form.userName,
                parseEnum(SignatureMode.class, form.mode, SignatureMode.AUTO),
                parseEnum(SignaturePosition.class, form.position, SignaturePosition.RIGHT),
                parseEnum(SignatureSize.class, form.size, SignatureSize.MEDIUM),
                form.page,
                form.x,
                form.y,
                parseSpecificPages(form.specificPages)
        );

        return toBinaryResponse(
                handler.handle(cmd),
                SignPdfResponse::pdfBytes,
                "application/pdf",
                r -> "signed-" + r.uniqueCode() + ".pdf"
        );
    }

    private static byte[] readAll(InputStream in) throws IOException {
        if (in == null) return new byte[0];
        return in.readAllBytes();
    }

    private static <E extends Enum<E>> E parseEnum(Class<E> type, String raw, E fallback) {
        if (raw == null || raw.isBlank()) return fallback;
        try {
            return Enum.valueOf(type, raw.toUpperCase());
        } catch (IllegalArgumentException e) {
            return fallback;
        }
    }

    private static List<Integer> parseSpecificPages(String csv) {
        if (csv == null || csv.isBlank()) return null;
        return Arrays.stream(csv.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(Integer::parseInt)
                .collect(Collectors.toList());
    }
}
