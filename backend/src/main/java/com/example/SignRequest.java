package com.example;

import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.core.MediaType;
import org.jboss.resteasy.reactive.PartType;
import org.jboss.resteasy.reactive.multipart.FileUpload;

public class SignRequest {

    @FormParam("pdfFile")
    @PartType(MediaType.APPLICATION_OCTET_STREAM)
    public FileUpload pdfFile;

    @FormParam("signatureFile")
    @PartType(MediaType.APPLICATION_OCTET_STREAM)
    public FileUpload signatureFile;

    @FormParam("userName")
    @PartType(MediaType.TEXT_PLAIN)
    public String userName;

    @FormParam("pageOption")
    @PartType(MediaType.TEXT_PLAIN)
    public String pageOption;

    @FormParam("specificPages")
    @PartType(MediaType.TEXT_PLAIN)
    public String specificPages;

    @FormParam("signatureSize")
    @PartType(MediaType.TEXT_PLAIN)
    public String signatureSize;

    @FormParam("signaturePosition")
    @PartType(MediaType.TEXT_PLAIN)
    public String signaturePosition;

    public FileUpload getPdfFile() {
        return pdfFile;
    }

    public void setPdfFile(FileUpload pdfFile) {
        this.pdfFile = pdfFile;
    }

    public FileUpload getSignatureFile() {
        return signatureFile;
    }

    public void setSignatureFile(FileUpload signatureFile) {
        this.signatureFile = signatureFile;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getPageOption() {
        return pageOption;
    }

    public void setPageOption(String pageOption) {
        this.pageOption = pageOption;
    }

    public String getSpecificPages() {
        return specificPages;
    }

    public void setSpecificPages(String specificPages) {
        this.specificPages = specificPages;
    }

    public String getSignatureSize() {
        return signatureSize;
    }

    public void setSignatureSize(String signatureSize) {
        this.signatureSize = signatureSize;
    }

    public String getSignaturePosition() {
        return signaturePosition;
    }

    public void setSignaturePosition(String signaturePosition) {
        this.signaturePosition = signaturePosition;
    }
}