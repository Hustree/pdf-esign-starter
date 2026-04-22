package com.codebiz.pdfesig.adapter.rest.sign;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import java.io.File;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

@QuarkusTest
class SignPdfResourceIT {

    @Test
    void signs_pdf_in_auto_mode_and_returns_pdf_bytes() {
        byte[] body = given()
                .multiPart("pdfFile", new File("../examples/sample-document.pdf"), "application/pdf")
                .multiPart("signatureFile", new File("../examples/sample-signature.png"), "image/png")
                .multiPart("userName", "Jane Doe")
                .multiPart("mode", "AUTO")
                .multiPart("position", "RIGHT")
                .multiPart("size", "MEDIUM")
            .when()
                .post("/api/sign")
            .then()
                .statusCode(200)
                .contentType("application/pdf")
                .header("Content-Disposition", notNullValue())
                .extract().asByteArray();

        assertPdfMagicBytes(body);
    }

    @Test
    void rejects_invalid_pdf_with_400() {
        given()
                .multiPart("pdfFile", "not-a-pdf.txt", "not a pdf at all".getBytes(), "text/plain")
                .multiPart("signatureFile", new File("../examples/sample-signature.png"), "image/png")
                .multiPart("userName", "Jane Doe")
                .multiPart("mode", "AUTO")
                .multiPart("position", "RIGHT")
                .multiPart("size", "MEDIUM")
            .when()
                .post("/api/sign")
            .then()
                .statusCode(400)
                .contentType(ContentType.JSON)
                .body("error.code", equalTo("INVALID_PDF"));
    }

    @Test
    void rejects_manual_mode_when_out_of_bounds_coords() {
        given()
                .multiPart("pdfFile", new File("../examples/sample-document.pdf"), "application/pdf")
                .multiPart("signatureFile", new File("../examples/sample-signature.png"), "image/png")
                .multiPart("userName", "Jane Doe")
                .multiPart("mode", "MANUAL")
                .multiPart("size", "MEDIUM")
                .multiPart("page", "999")
                .multiPart("x", "0.5")
                .multiPart("y", "0.5")
            .when()
                .post("/api/sign")
            .then()
                .statusCode(400)
                .body("error.code", equalTo("OUT_OF_BOUNDS"));
    }

    private static void assertPdfMagicBytes(byte[] bytes) {
        if (bytes == null || bytes.length < 5
                || bytes[0] != '%' || bytes[1] != 'P' || bytes[2] != 'D' || bytes[3] != 'F' || bytes[4] != '-') {
            throw new AssertionError("Response is not a valid PDF");
        }
    }
}
