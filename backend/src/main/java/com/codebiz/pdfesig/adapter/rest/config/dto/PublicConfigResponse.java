package com.codebiz.pdfesig.adapter.rest.config.dto;

import java.util.Map;

/**
 * Public-safe view of current runtime configuration. Never expose secrets,
 * CORS origins, audit file paths, or anything that could aid an attacker.
 *
 * <p>Exposes only what the frontend needs to gate UI controls.
 *
 * @param features map of flag name → enabled
 * @param limits   map of limit name → value
 * @param signatureSizes preset dimensions ({@code {size: {width, height}}})
 */
public record PublicConfigResponse(
        Map<String, Boolean> features,
        Map<String, Integer> limits,
        Map<String, Map<String, Integer>> signatureSizes
) {
}
