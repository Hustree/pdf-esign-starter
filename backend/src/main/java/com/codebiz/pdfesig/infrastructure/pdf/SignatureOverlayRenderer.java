package com.codebiz.pdfesig.infrastructure.pdf;

import com.codebiz.pdfesig.config.FeatureFlags;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

/**
 * Renders the small PNG overlay that accompanies a signature:
 * "Signed by {name} | {date} | Code: {code}".
 *
 * <p>Format + date format pulled from {@link FeatureFlags.Signature}.
 */
@ApplicationScoped
public class SignatureOverlayRenderer {

    private final FeatureFlags flags;

    @Inject
    public SignatureOverlayRenderer(FeatureFlags flags) {
        this.flags = flags;
    }

    /**
     * Generate a PNG overlay as bytes.
     *
     * @param name       signer name (must already be sanitized for control chars)
     * @param signedAt   UTC instant
     * @param uniqueCode verification code
     * @return PNG bytes
     */
    public byte[] render(String name, Instant signedAt, String uniqueCode) throws IOException {
        String dateString = DateTimeFormatter.ofPattern(flags.signature().dateFormat())
                .withZone(ZoneOffset.UTC)
                .format(signedAt);
        String text = flags.signature().textFormat()
                .replace("${name}", name)
                .replace("${date}", dateString)
                .replace("${code}", uniqueCode);

        int width = 400;
        int height = 30;
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(new Color(0, 0, 0, 0));
        g.fillRect(0, 0, width, height);
        g.setColor(Color.BLACK);
        g.setFont(new Font("SansSerif", Font.PLAIN, 10));
        g.drawString(text, 4, 18);
        g.dispose();

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(image, "png", out);
        return out.toByteArray();
    }
}
