package com.codebiz.pdfesig.domain.model;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PlotCoordinatesTest {

    @Test
    void valid_coordinates_construct() {
        PlotCoordinates coords = new PlotCoordinates(0, 0.5, 0.25);
        assertThat(coords.page()).isEqualTo(0);
        assertThat(coords.x()).isEqualTo(0.5);
        assertThat(coords.y()).isEqualTo(0.25);
    }

    @Test
    void boundary_values_are_valid() {
        assertThat(new PlotCoordinates(0, 0.0, 0.0)).isNotNull();
        assertThat(new PlotCoordinates(10, 1.0, 1.0)).isNotNull();
    }

    @Test
    void negative_page_rejected() {
        assertThatThrownBy(() -> new PlotCoordinates(-1, 0.5, 0.5))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("page");
    }

    @Test
    void x_below_zero_rejected() {
        assertThatThrownBy(() -> new PlotCoordinates(0, -0.01, 0.5))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("x");
    }

    @Test
    void x_above_one_rejected() {
        assertThatThrownBy(() -> new PlotCoordinates(0, 1.01, 0.5))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("x");
    }

    @Test
    void y_out_of_range_rejected() {
        assertThatThrownBy(() -> new PlotCoordinates(0, 0.5, 1.5))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("y");
    }
}
