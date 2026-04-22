package com.codebiz.pdfesig.adapter.rest.config;

import com.codebiz.pdfesig.adapter.rest.ApiResponse;
import com.codebiz.pdfesig.adapter.rest.config.dto.PublicConfigResponse;
import com.codebiz.pdfesig.config.FeatureFlags;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Exposes a public-safe view of the current runtime configuration so the frontend can
 * gate UI controls based on which features are enabled.
 *
 * <p>CORS origins, audit paths, and any key that could aid an attacker are intentionally
 * omitted. Add new fields only after reviewing whether they leak attack surface.
 */
@Path("/api/config")
public class ConfigResource {

    private final FeatureFlags flags;

    @Inject
    public ConfigResource(FeatureFlags flags) {
        this.flags = flags;
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response get() {
        Map<String, Boolean> features = new LinkedHashMap<>();
        features.put("manualPlot", flags.features().manualPlot().enabled());
        features.put("auditPersist", flags.features().audit().persist());
        features.put("watermark", flags.features().watermark().enabled());
        features.put("border", flags.features().border().enabled());

        Map<String, Integer> limits = new LinkedHashMap<>();
        limits.put("pdfMaxSizeMb", flags.pdf().maxSizeMb());
        limits.put("signatureImageMaxSizeMb", flags.signatureImage().maxSizeMb());

        var sizes = flags.signature().size();
        Map<String, Map<String, Integer>> signatureSizes = new LinkedHashMap<>();
        signatureSizes.put("small", Map.of(
                "width", sizes.small().width(), "height", sizes.small().height()));
        signatureSizes.put("medium", Map.of(
                "width", sizes.medium().width(), "height", sizes.medium().height()));
        signatureSizes.put("large", Map.of(
                "width", sizes.large().width(), "height", sizes.large().height()));

        PublicConfigResponse body = new PublicConfigResponse(features, limits, signatureSizes);
        return Response.ok(ApiResponse.success(body)).build();
    }
}
