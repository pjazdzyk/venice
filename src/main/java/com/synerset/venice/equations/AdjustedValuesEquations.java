package com.synerset.venice.equations;

import com.synerset.venice.equations.data.CompoundingPeriodDTO;

import java.math.BigDecimal;
import java.util.List;

import static ch.obermuhlner.math.big.DefaultBigDecimalMath.pow;
import static com.synerset.venice.GlobalVariables.DEF_DECIMAL_SCALE;
import static com.synerset.venice.GlobalVariables.DEF_ROUNDING_MODE;

/**
 * Utility class containing equations for calculating inflation-adjusted and
 * opportunity-rate-adjusted financial values.
 * This class delegates core compounding factor calculations to HelperEquations.
 */
public class AdjustedValuesEquations {

    private AdjustedValuesEquations() {
        throw new IllegalStateException("Utility class");
    }

    /**
     * Calculates the monthly inflation rate from two consecutive HICP indices.
     * Formula: (FinalIndex / InitialIndex) - 1
     */
    public static BigDecimal inflationFromHICPIndex(BigDecimal initialIndex, BigDecimal finalIndex) {
        return finalIndex.divide(initialIndex, DEF_DECIMAL_SCALE, DEF_ROUNDING_MODE)
                .subtract(BigDecimal.ONE);
    }

    /**
     * Calculates the value adjusted by the Real Rate of Return (combining inflation and opportunity rate).
     * Formula for Real Rate: r_real,m = ((1 + r_m) / (1 + infl_m)) - 1
     * NOTE: This method requires both lists to be of the same length and synchronized (paired by period).
     *
     * @param opportunityPeriods The list of periods with opportunity rates (r_m).
     * @param inflationPeriods   The list of periods with inflation rates (infl_m).
     * @param initialValue       The nominal value to be adjusted.
     * @return The final value adjusted by the real rate of return (real purchasing power).
     */
    public static BigDecimal inflationAndOpportunityRateAdjustedValue(
            List<CompoundingPeriodDTO> opportunityPeriods,
            List<CompoundingPeriodDTO> inflationPeriods,
            BigDecimal initialValue) {

        BigDecimal realRateCompoundingFactor = BigDecimal.ONE;

        for (int i = 0; i < opportunityPeriods.size(); i++) {
            CompoundingPeriodDTO opportunityUnit = opportunityPeriods.get(i);
            CompoundingPeriodDTO inflationUnit = inflationPeriods.get(i);

            // Step 1: Calculate the Real Rate (r_real,m)
            // r_real,m = ((1 + r_m) / (1 + infl_m)) - 1
            BigDecimal combinedRate = BigDecimal.ONE.add(opportunityUnit.changeRate())
                    .divide(BigDecimal.ONE.add(inflationUnit.changeRate()), DEF_DECIMAL_SCALE, DEF_ROUNDING_MODE)
                    .subtract(BigDecimal.ONE);

            // Step 2: Compound the Real Rate: (1 + r_real,m) ^ t_m
            BigDecimal base = BigDecimal.ONE.add(combinedRate);
            BigDecimal exponent = opportunityUnit.periodWeight();

            BigDecimal thisPeriodWeightedFactor = pow(base, exponent);
            realRateCompoundingFactor = realRateCompoundingFactor.multiply(thisPeriodWeightedFactor);
        }

        return initialValue.multiply(realRateCompoundingFactor);
    }


    /**
     * Private helper method to calculate the final adjusted value by applying
     * the compounding factor derived from the units list to the initial value.
     */
    public static BigDecimal calculateRateAdjustedValue(List<CompoundingPeriodDTO> units, BigDecimal initialValue) {
        BigDecimal factor = HelperEquations.calculateCompoundingFactor(units);
        return initialValue.multiply(factor);
    }

}