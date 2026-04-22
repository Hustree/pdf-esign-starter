package com.codebiz.pdfesig.config;

import com.codebiz.pdfesig.domain.model.SignaturePosition;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;
import io.smallrye.config.WithName;

/**
 * Type-safe configuration for all app-level feature flags and customization knobs.
 * Values are sourced from {@code application.properties} (keys prefixed {@code app.*}).
 *
 * <p>Inject with {@code @Inject FeatureFlags flags;} — one injection point instead of
 * many scattered {@code @ConfigProperty} fields.
 */
@ConfigMapping(prefix = "app")
public interface FeatureFlags {

    Features features();

    Signature signature();

    Pdf pdf();

    @WithName("signature-image")
    SignatureImage signatureImage();

    Cors cors();

    Audit audit();

    interface Features {
        @WithName("manual-plot")
        ManualPlot manualPlot();

        Audit audit();

        Watermark watermark();

        Border border();

        interface ManualPlot {
            @WithDefault("true")
            boolean enabled();
        }

        interface Audit {
            @WithDefault("false")
            boolean persist();
        }

        interface Watermark {
            @WithDefault("false")
            boolean enabled();
        }

        interface Border {
            @WithDefault("true")
            boolean enabled();
        }
    }

    interface Signature {
        Size size();

        @WithName("text-format")
        @WithDefault("Signed by $${name} | $${date} | Code: $${code}")
        String textFormat();

        @WithName("date-format")
        @WithDefault("yyyy-MM-dd'T'HH:mm:ss'Z'")
        String dateFormat();

        @WithName("default-position")
        @WithDefault("RIGHT")
        SignaturePosition defaultPosition();

        interface Size {
            Dimensions small();

            Dimensions medium();

            Dimensions large();

            interface Dimensions {
                int width();

                int height();
            }
        }
    }

    interface Pdf {
        @WithName("max-size-mb")
        @WithDefault("10")
        int maxSizeMb();
    }

    interface SignatureImage {
        @WithName("max-size-mb")
        @WithDefault("2")
        int maxSizeMb();
    }

    interface Cors {
        @WithName("allowed-origins")
        @WithDefault("http://localhost:5173")
        String allowedOrigins();
    }

    interface Audit {
        @WithName("file-path")
        @WithDefault("logs/audit.log")
        String filePath();
    }
}
