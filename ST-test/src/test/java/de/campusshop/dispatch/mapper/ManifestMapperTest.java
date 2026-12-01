package de.campusshop.dispatch.mapper;

import de.campusshop.dispatch.model.RatedParcel;
import de.campusshop.dispatch.model.Rating;
import de.campusshop.dispatch.model.Tariff;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.assertj.core.api.Assertions.assertThat;

class ManifestMapperTest {
    private final ManifestMapper mapper = new ManifestMapper();

    @Test void unratedParcelKeepsCodeAndHasNoPriceFields() {
        var result = mapper.toParcelCharge(new RatedParcel(2, "UNKNOWN", new BigDecimal("2.0"), null, null));
        assertThat(result.parcelNo()).isEqualTo(2);
        assertThat(result.tariffCode()).isEqualTo("UNKNOWN");
        assertThat(result.rating()).isEqualTo(Rating.UNRATED);
        assertThat(result.serviceName()).isNull();
        assertThat(result.baseFee()).isNull();
        assertThat(result.pricePerKg()).isNull();
        assertThat(result.fuelSurchargeRate()).isNull();
        assertThat(result.charge()).isNull();
    }

    @Test void ratedParcelIncludesTariffFields() {
        var tariff = new Tariff("TRF-1", "Standard", new BigDecimal("4.50"), new BigDecimal("1.20"), new BigDecimal("0.10"));
        var result = mapper.toParcelCharge(new RatedParcel(1, "TRF-1", new BigDecimal("2.5"), tariff, new BigDecimal("8.25")));
        assertThat(result.tariffCode()).isEqualTo("TRF-1");
        assertThat(result.serviceName()).isEqualTo("Standard");
        assertThat(result.charge()).isEqualByComparingTo("8.25");
    }
}
