package com.synerset.venice.equations;

import com.synerset.venice.equations.data.CompoundingPeriodDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static com.synerset.venice.GlobalVariables.DEF_ROUNDING_MODE;
import static org.assertj.core.api.Assertions.assertThat;

class AdjustedValuesEquationsTest {

    @Test
    @DisplayName("Inflation adjusted value: should calculate inflation adjusted value based on inflation periods")
    void inflationAdjustedValueTest() {
        // Given
        CompoundingPeriodDTO firstPeriod = new CompoundingPeriodDTO(BigDecimal.valueOf(0.02), BigDecimal.ONE);
        CompoundingPeriodDTO secondPeriod = new CompoundingPeriodDTO(BigDecimal.valueOf(0.01), BigDecimal.ONE);
        CompoundingPeriodDTO thirdPeriod = new CompoundingPeriodDTO(BigDecimal.valueOf(0.03), BigDecimal.ONE);

        BigDecimal duePaymentNominalValue = BigDecimal.valueOf(1000);

        // When
        BigDecimal inflationAdjustedValue = AdjustedValuesEquations.calculateRateAdjustedValue(List.of(firstPeriod, secondPeriod, thirdPeriod), duePaymentNominalValue)
                .setScale(3, DEF_ROUNDING_MODE);

        assertThat(inflationAdjustedValue).isEqualTo(BigDecimal.valueOf(1061.106));

    }

    @Test
    @DisplayName("Opportunity adjusted value: should calculate opportunity adjusted value based on opportunity rate periods")
    void opportunityAdjustedValueTest() {
        // Given
        CompoundingPeriodDTO firstPeriod = new CompoundingPeriodDTO(BigDecimal.valueOf(0.02), BigDecimal.ONE);
        CompoundingPeriodDTO secondPeriod = new CompoundingPeriodDTO(BigDecimal.valueOf(0.01), BigDecimal.ONE);
        CompoundingPeriodDTO thirdPeriod = new CompoundingPeriodDTO(BigDecimal.valueOf(0.03), BigDecimal.ONE);

        BigDecimal duePaymentNominalValue = BigDecimal.valueOf(1000);

        // When
        BigDecimal opportunityAdjustedValue = AdjustedValuesEquations.calculateRateAdjustedValue(List.of(firstPeriod, secondPeriod, thirdPeriod), duePaymentNominalValue)
                .setScale(3, DEF_ROUNDING_MODE);

        assertThat(opportunityAdjustedValue).isEqualTo(BigDecimal.valueOf(1061.106));

    }

    @Test
    @DisplayName("Inflation and opportunity adjusted value: should calculate real rate adjusted value based on synchronized periods")
    void inflationAndOpportunityAdjustedValueTest() {
        // Given
        BigDecimal duePaymentNominalValue = BigDecimal.valueOf(10_000);

        // LIST OPPORTUNITY (r_m)
        List<CompoundingPeriodDTO> opportunityPeriods = List.of(
                // Period 1: r_m = 0.005
                new CompoundingPeriodDTO(BigDecimal.valueOf(0.005), BigDecimal.ONE),
                // Period 2: r_m = 0.009
                new CompoundingPeriodDTO(BigDecimal.valueOf(0.009), BigDecimal.ONE),
                // Period 3: r_m = 0.004
                new CompoundingPeriodDTO(BigDecimal.valueOf(0.004), BigDecimal.ONE)
        );

        List<CompoundingPeriodDTO> inflationPeriods = List.of(
                // Period 1: infl_m = 0.01 (Real loss)
                new CompoundingPeriodDTO(BigDecimal.valueOf(0.01), BigDecimal.ONE),
                // Period 2: infl_m = 0.008 (Real gain)
                new CompoundingPeriodDTO(BigDecimal.valueOf(0.008), BigDecimal.ONE),
                // Period 3: infl_m = 0.012 (Real loss)
                new CompoundingPeriodDTO(BigDecimal.valueOf(0.012), BigDecimal.ONE)
        );

        // When
        BigDecimal opportunityAdjustedValue = AdjustedValuesEquations.inflationAndOpportunityRateAdjustedValue(
                        opportunityPeriods,
                        inflationPeriods,
                        duePaymentNominalValue
                )
                .setScale(3, DEF_ROUNDING_MODE);

        assertThat(opportunityAdjustedValue).isEqualTo(BigDecimal.valueOf(9881.628));

    }

    @Test
    @DisplayName("Single period adjusted value: should calculate single period adjusted value")
    void singlePeriodAdjustedValueTest() {
        CompoundingPeriodDTO firstPeriod = CompoundingPeriodDTO.builder()
                .periodWeight(BigDecimal.valueOf(1))
                .changeRate(BigDecimal.valueOf(0.1))
                .build();

        BigDecimal actualResult = AdjustedValuesEquations.calculateRateAdjustedValue(List.of(firstPeriod), BigDecimal.valueOf(100));

        assertThat(actualResult).isEqualTo(BigDecimal.valueOf(110.0));

    }

}