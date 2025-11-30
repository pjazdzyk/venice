package com.synerset.venice.equations;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static com.synerset.venice.GlobalVariables.DEF_DECIMAL_SCALE;
import static org.assertj.core.api.Assertions.assertThat;

public class ReturnRateEquationsTest {

    @Test
    @DisplayName("Simple return rate: should calculate simple return rate from initial and final capital value")
    void simpleReturnRateTest() {
        // Given
        BigDecimal initialValue = new BigDecimal("1000");
        BigDecimal finalValue = new BigDecimal("1500");

        // When
        BigDecimal actualReturnRate = ReturnRateEquations.simpleReturnRate(initialValue, finalValue);

        // Then
        BigDecimal expectedReturnRate = BigDecimal.valueOf(0.5).setScale(DEF_DECIMAL_SCALE, RoundingMode.HALF_UP);
        assertThat(actualReturnRate).isEqualTo(expectedReturnRate);
    }

    @Test
    @DisplayName("Return on investment: should calculate return on investment")
    void returnOnInvestmentROICTest() {
        // Given
        BigDecimal initialValue = new BigDecimal("500");
        BigDecimal finalValue = new BigDecimal("1000");

        // When
        BigDecimal actualReturnRate = ReturnRateEquations.returnOnInvestmentROIC(initialValue, finalValue);

        // Then
        BigDecimal expectedReturnRate = BigDecimal.valueOf(0.5).setScale(DEF_DECIMAL_SCALE, RoundingMode.HALF_UP);
        assertThat(actualReturnRate).isEqualTo(expectedReturnRate);
    }

    @Test
    @DisplayName("Inflation rate: should calculate inflation rate between two HCPI index values")
    void inflationFromHICPIndexTest() {
        // Given
        BigDecimal initialValue = new BigDecimal("54.4");
        BigDecimal finalValue = new BigDecimal("55.2");

        // When
        BigDecimal actualInflationRate = AdjustedValuesEquations.inflationFromHICPIndex(initialValue, finalValue)
                .setScale(7, RoundingMode.HALF_UP);

        // Then
        BigDecimal expectedReturnRate = BigDecimal.valueOf(0.01470588).setScale(7, RoundingMode.HALF_UP);
        assertThat(actualInflationRate).isEqualTo(expectedReturnRate);
    }

}