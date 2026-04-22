package com.example;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.jboss.resteasy.reactive.RestForm;
import org.jboss.resteasy.reactive.multipart.FileUpload;
import org.jboss.logging.Logger;

@Path("/pdf")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.MULTIPART_FORM_DATA)
public class PdfSignResource {

    private static final Logger LOG = Logger.getLogger(PdfSignResource.class);

    private final PdfSignService pdfSignService;

    public PdfSignResource(PdfSignService pdfSignService) {
        this.pdfSignService = pdfSignService;
    }

    @POST
    @Path("/sign")
    @Produces("application/pdf")
    public Response signPdf(
            @RestForm("pdfFile") FileUpload pdfFile,
            @RestForm("signatureFile") FileUpload signatureFile,
            @RestForm("userName") String userName,
            @RestForm("pageOption") String pageOption,
            @RestForm("specificPages") String specificPages,
            @RestForm("signatureSize") String signatureSize,
            @RestForm("signaturePosition") String signaturePosition,
            @RestForm("mode") String mode,
            @RestForm("page") String manualPage,
            @RestForm("x") String manualX,
            @RestForm("y") String manualY) {

        LOG.info("=== PDF Sign Request Started ===");
        LOG.info("User Name: " + userName);
        LOG.info("PDF File: " + (pdfFile != null ? pdfFile.fileName() + " (" + pdfFile.size() + " bytes)" : "null"));
        LOG.info("Signature File: " + (signatureFile != null ? signatureFile.fileName() + " (" + signatureFile.size() + " bytes)" : "null"));
        LOG.info("Page Option: " + pageOption);
        LOG.info("Specific Pages: " + specificPages);
        LOG.info("Signature Size: " + signatureSize);
        LOG.info("Signature Position: " + signaturePosition);
        LOG.info("Placement Mode: " + mode);
        if ("manual".equals(mode)) {
            LOG.info("Manual Coordinates: page=" + manualPage + ", x=" + manualX + ", y=" + manualY);
        }

        try {
            if (pdfFile == null) {
                LOG.error("PDF file is null");
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("{\"error\": \"PDF file is required\"}")
                        .build();
            }

            if (signatureFile == null) {
                LOG.error("Signature file is null");
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("{\"error\": \"Signature file is required\"}")
                        .build();
            }

            if (userName == null || userName.trim().isEmpty()) {
                LOG.error("User name is null or empty");
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("{\"error\": \"User name is required\"}")
                        .build();
            }

            LOG.info("All parameters validated, calling PDF sign service...");
            byte[] signedPdf = pdfSignService.signPdf(
                pdfFile,
                signatureFile,
                userName,
                pageOption != null ? pageOption : "last",
                specificPages != null ? specificPages : "",
                signatureSize != null ? signatureSize : "medium",
                signaturePosition != null ? signaturePosition : "left",
                mode != null ? mode : "auto",
                manualPage,
                manualX,
                manualY
            );

            LOG.info("PDF signing completed successfully, returned " + signedPdf.length + " bytes");

            return Response.ok(signedPdf)
                    .header("Content-Disposition", "attachment; filename=\"signed.pdf\"")
                    .header("Content-Type", "application/pdf")
                    .build();
        } catch (Exception e) {
            LOG.error("Error during PDF signing", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\": \"" + e.getMessage() + "\"}")
                    .build();
        }
    }
}