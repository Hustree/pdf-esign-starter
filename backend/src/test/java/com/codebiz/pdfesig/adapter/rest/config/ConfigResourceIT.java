package com.codebiz.pdfesig.adapter.rest.config;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.not;

@QuarkusTest
class ConfigResourceIT {

    @Test
    void returns_feature_flags_in_envelope() {
        given()
            .when()
                .get("/api/config")
            .then()
                .statusCode(200)
                .contentType("application/json")
                .body("data.features", hasKey("manualPlot"))
                .body("data.features", hasKey("watermark"))
                .body("data.features", hasKey("border"))
                .body("data.features.manualPlot", equalTo(true))
                .body("data.features.border", equalTo(true))
                .body("data.limits.pdfMaxSizeMb", equalTo(10))
                .body("data.signatureSizes.medium.width", equalTo(120));
    }

    @Test
    void never_exposes_secrets_or_internal_paths() {
        given()
            .when()
                .get("/api/config")
            .then()
                .statusCode(200)
                .body("data", not(hasKey("audit")))
                .body("data", not(hasKey("cors")))
                .body("$", not(hasKey("allowedOrigins")));
    }
}
