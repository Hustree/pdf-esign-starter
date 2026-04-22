package com.codebiz.pdfesig.adapter.rest.sign.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.jboss.resteasy.reactive.PartType;
import org.jboss.resteasy.reactive.RestForm;

import java.io.InputStream;

/**
 * Multipart request body for {@code POST /api/sign}.
 *
 * <p>Field names match form keys exactly (see {@code docs/api.md} for wire format).
 */
public class SignPdfRequest {

    @RestForm("pdfFile")
    @PartType("application/octet-stream")
    public InputStream pdfFile;

    @RestForm("signatureFile")
    @PartType("application/octet-stream")
    public InputStream signatureFile;

    @RestForm("userName")
    @NotBlank
    @Size(max = 200)
    public String userName;

    @RestForm("mode")
    public String mode;

    @RestForm("position")
    public String position;

    @RestForm("size")
    public String size;

    @RestForm("page")
    public Integer page;

    @RestForm("x")
    public Double x;

    @RestForm("y")
    public Double y;

    @RestForm("specificPages")
    public String specificPages;
}
