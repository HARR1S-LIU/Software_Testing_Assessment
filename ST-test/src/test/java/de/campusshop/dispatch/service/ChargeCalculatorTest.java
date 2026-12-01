package de.campusshop.dispatch.service;

import de.campusshop.dispatch.model.Tariff;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.assertj.core.api.Assertions.assertThat;

class ChargeCalculatorTest {
    private final ChargeCalculator calculator = new ChargeCalculator();

    @Test void calculatesReferenceCharge() {
        Tariff tariff = new Tariff("TRF-1", "Standard", new BigDecimal("4.50"), new BigDecimal("1.20"), new BigDecimal("0.10"));
        assertThat(calculator.charge(tariff, new BigDecimal("2.5"))).isEqualByComparingTo("8.25");
    }

    @Test void roundsHalfCentUp() {
        Tariff tariff = new Tariff("T", "Test", BigDecimal.ZERO, new BigDecimal("1.00"), BigDecimal.ZERO);
        assertThat(calculator.charge(tariff, new BigDecimal("1.005"))).isEqualByComparingTo("1.01");
        assertThat(calculator.charge(tariff, new BigDecimal("1.004"))).isEqualByComparingTo("1.00");
    }
}
