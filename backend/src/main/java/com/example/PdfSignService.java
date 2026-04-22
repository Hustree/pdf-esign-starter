package com.example;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;

import jakarta.enterprise.context.ApplicationScoped;
import org.jboss.resteasy.reactive.multipart.FileUpload;
import org.jboss.logging.Logger;
import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@ApplicationScoped
public class PdfSignService {

    private static final Logger LOG = Logger.getLogger(PdfSignService.class);

    public byte[] signPdf(FileUpload pdfFile, FileUpload signatureFile, String userName,
                          String pageOption, String specificPages, String signatureSize, String signaturePosition,
                          String mode, String manualPage, String manualX, String manualY) throws Exception {
        LOG.info("=== PDF Sign Service Started ===");
        LOG.info("Processing user: " + userName);
        LOG.info("Page Option: " + pageOption);
        LOG.info("Specific Pages: " + specificPages);
        LOG.info("Signature Size: " + signatureSize);
        LOG.info("Signature Position: " + signaturePosition);
        LOG.info("Placement Mode: " + mode);

        // Parse manual coordinates if provided
        boolean isManualMode = "manual".equals(mode);
        Integer manualPageIndex = null;
        Float normalizedX = null;
        Float normalizedY = null;

        if (isManualMode) {
            try {
                if (manualPage != null) manualPageIndex = Integer.parseInt(manualPage);
                if (manualX != null) normalizedX = Float.parseFloat(manualX);
                if (manualY != null) normalizedY = Float.parseFloat(manualY);
                LOG.info("Manual coordinates parsed: page=" + manualPageIndex + ", x=" + normalizedX + ", y=" + normalizedY);
            } catch (NumberFormatException e) {
                LOG.warn("Failed to parse manual coordinates, falling back to auto mode", e);
                isManualMode = false;
            }
        }

        // Read PDF file bytes
        LOG.debug("Reading PDF file: " + pdfFile.fileName());
        byte[] pdfBytes = Files.readAllBytes(pdfFile.uploadedFile());
        LOG.debug("PDF bytes read: " + pdfBytes.length);

        LOG.debug("Reading signature file: " + signatureFile.fileName());
        byte[] signatureBytes = Files.readAllBytes(signatureFile.uploadedFile());
        LOG.debug("Signature bytes read: " + signatureBytes.length);

        LOG.debug("Loading PDF document with PDFBox");
        try (PDDocument document = Loader.loadPDF(pdfBytes);
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            LOG.debug("PDF document loaded successfully");

            // Determine which pages to sign
            java.util.List<Integer> pagesToSign = new java.util.ArrayList<>();
            int totalPages = document.getNumberOfPages();

            if (isManualMode && manualPageIndex != null) {
                // Manual mode: sign only the specified page
                if (manualPageIndex >= 0 && manualPageIndex < totalPages) {
                    pagesToSign.add(manualPageIndex);
                    LOG.debug("Manual mode: signing page " + (manualPageIndex + 1));
                } else {
                    LOG.warn("Manual page index out of bounds: " + manualPageIndex + ", total pages: " + totalPages);
                    pagesToSign.add(totalPages - 1); // Fallback to last page
                }
            } else if ("all".equals(pageOption)) {
                // Sign all pages
                for (int i = 0; i < totalPages; i++) {
                    pagesToSign.add(i);
                }
                LOG.debug("Signing all " + totalPages + " pages");
            } else if ("specific".equals(pageOption) && specificPages != null && !specificPages.trim().isEmpty()) {
                // Parse specific pages (e.g., "1,3,5" or "1-3")
                String[] parts = specificPages.split(",");
                for (String part : parts) {
                    part = part.trim();
                    if (part.contains("-")) {
                        // Range like "1-3"
                        String[] range = part.split("-");
                        try {
                            int start = Integer.parseInt(range[0].trim()) - 1; // Convert to 0-indexed
                            int end = Integer.parseInt(range[1].trim()) - 1;
                            for (int i = start; i <= end && i < totalPages; i++) {
                                if (i >= 0 && !pagesToSign.contains(i)) {
                                    pagesToSign.add(i);
                                }
                            }
                        } catch (NumberFormatException e) {
                            LOG.warn("Invalid page range: " + part);
                        }
                    } else {
                        // Single page like "5"
                        try {
                            int pageNum = Integer.parseInt(part) - 1; // Convert to 0-indexed
                            if (pageNum >= 0 && pageNum < totalPages && !pagesToSign.contains(pageNum)) {
                                pagesToSign.add(pageNum);
                            }
                        } catch (NumberFormatException e) {
                            LOG.warn("Invalid page number: " + part);
                        }
                    }
                }
                LOG.debug("Signing specific pages: " + pagesToSign);
            } else {
                // Default: last page only
                pagesToSign.add(totalPages - 1);
                LOG.debug("Signing last page only (page " + totalPages + ")");
            }

            // Load the signature image
            LOG.debug("Loading signature image");
            PDImageXObject signatureImage = PDImageXObject.createFromByteArray(
                document,
                signatureBytes,
                "signature"
            );
            LOG.debug("Signature image loaded successfully");

            // Generate timestamp and unique code
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            String uniqueCode = UUID.randomUUID().toString();
            LOG.debug("Generated timestamp: " + timestamp + ", unique code: " + uniqueCode);

            // Determine signature dimensions based on size
            float signatureWidth, signatureHeight;
            switch (signatureSize) {
                case "small":
                    signatureWidth = 120;
                    signatureHeight = 50;
                    break;
                case "large":
                    signatureWidth = 280;
                    signatureHeight = 110;
                    break;
                case "medium":
                default:
                    signatureWidth = 200;
                    signatureHeight = 80;
                    break;
            }

            // Process each page that needs to be signed
            for (int pageIndex : pagesToSign) {
                PDPage page = document.getPage(pageIndex);
                LOG.debug("Signing page " + (pageIndex + 1));

                // Add signature and text to the page
                try (PDPageContentStream contentStream = new PDPageContentStream(
                        document, page, PDPageContentStream.AppendMode.APPEND, true, true)) {

                    // Get page dimensions
                    float pageWidth = page.getMediaBox().getWidth();
                    float pageHeight = page.getMediaBox().getHeight();

                    // Calculate signature position
                    float signatureX;
                    float signatureY;

                    if (isManualMode && normalizedX != null && normalizedY != null && pageIndex == manualPageIndex) {
                        // Manual mode: calculate absolute coordinates from normalized values
                        signatureX = normalizedX * pageWidth;
                        signatureY = normalizedY * pageHeight;

                        // Clamp to page bounds to ensure signature stays within document
                        signatureX = Math.max(0, Math.min(signatureX, pageWidth - signatureWidth));
                        signatureY = Math.max(0, Math.min(signatureY, pageHeight - signatureHeight));

                        LOG.debug("Manual positioning: normalized(" + normalizedX + ", " + normalizedY +
                                  ") -> absolute(" + signatureX + ", " + signatureY + ")");

                        // Log audit information for compliance
                        LOG.info("AUDIT: Manual signature placement - User: " + userName +
                                ", Page: " + (pageIndex + 1) +
                                ", Normalized coordinates: (" + normalizedX + ", " + normalizedY + ")" +
                                ", Absolute coordinates: (" + signatureX + ", " + signatureY + ")" +
                                ", Size: " + signatureSize +
                                ", Code: " + uniqueCode);
                    } else {
                        // Auto mode: use preset positioning
                        if ("right".equals(signaturePosition)) {
                            signatureX = pageWidth - signatureWidth - 50;
                        } else {
                            signatureX = 50;
                        }
                        signatureY = 80;

                        LOG.debug("Auto positioning: " + signaturePosition + " bottom");
                    }

                    // Draw signature image
                    contentStream.drawImage(signatureImage, signatureX, signatureY, signatureWidth, signatureHeight);

                    // Create text as image overlay using Java's built-in graphics (bypassing PDFBox font system)
                    LOG.debug("Creating text as image overlay (bypassing PDFBox font system)");

                    float textX = signatureX + signatureWidth + 20;
                    float textY = signatureY + 20;

                    try {
                        // Create a BufferedImage to draw text on
                        int textWidth = 300;
                        int textHeight = 60;
                        java.awt.image.BufferedImage textImage = new java.awt.image.BufferedImage(
                            textWidth, textHeight, java.awt.image.BufferedImage.TYPE_INT_ARGB);

                        java.awt.Graphics2D g2d = textImage.createGraphics();

                        // Set up high quality rendering
                        g2d.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                        g2d.setRenderingHint(java.awt.RenderingHints.KEY_TEXT_ANTIALIASING, java.awt.RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                        // Set background to transparent
                        g2d.setComposite(java.awt.AlphaComposite.Clear);
                        g2d.fillRect(0, 0, textWidth, textHeight);
                        g2d.setComposite(java.awt.AlphaComposite.SrcOver);

                        // Set text properties
                        g2d.setColor(java.awt.Color.BLACK);
                        g2d.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 12));

                        // Draw the text
                        g2d.drawString("Name: " + userName, 10, 20);
                        g2d.drawString("Date: " + timestamp, 10, 35);
                        g2d.drawString("Code: " + uniqueCode.substring(0, 8) + "...", 10, 50);

                        g2d.dispose();

                        // Convert BufferedImage to PDFBox image and add to PDF
                        ByteArrayOutputStream imageBytes = new ByteArrayOutputStream();
                        javax.imageio.ImageIO.write(textImage, "PNG", imageBytes);

                        PDImageXObject textImagePDF = PDImageXObject.createFromByteArray(
                            document, imageBytes.toByteArray(), "textOverlay");

                        contentStream.drawImage(textImagePDF, textX, textY, textWidth * 0.6f, textHeight * 0.6f);

                        LOG.debug("Successfully added text as image overlay (Name: " + userName + ", Date: " + timestamp + ")");

                    } catch (Exception e) {
                        LOG.warn("Could not create text image overlay, falling back to lines", e);

                        // Fallback to lines if image creation fails
                        float fallbackTextY = signatureY + signatureHeight - 10;

                        contentStream.setStrokingColor(0.5f, 0.5f, 0.5f);
                        contentStream.setLineWidth(0.5f);

                        contentStream.moveTo(textX, fallbackTextY);
                        contentStream.lineTo(textX + 150, fallbackTextY);
                        contentStream.stroke();

                        contentStream.moveTo(textX, fallbackTextY - 15);
                        contentStream.lineTo(textX + 120, fallbackTextY - 15);
                        contentStream.stroke();

                        contentStream.moveTo(textX, fallbackTextY - 30);
                        contentStream.lineTo(textX + 100, fallbackTextY - 30);
                        contentStream.stroke();
                    }

                    // Add a border around the signature and info area
                    LOG.debug("Adding border around signature and info area");
                    contentStream.setStrokingColor(0, 0, 0);
                    contentStream.setLineWidth(1);
                    contentStream.addRect(signatureX - 5, signatureY - 5,
                                        textX - signatureX + 160,
                                        signatureHeight + 15);
                    contentStream.stroke();
                }
            }

            LOG.debug("Saving signed PDF document");
            document.save(outputStream);
            byte[] result = outputStream.toByteArray();
            LOG.info("PDF signing completed successfully. Result size: " + result.length + " bytes");
            return result;
        }
    }
}