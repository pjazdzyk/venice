package com.synerset.venice.equations;

import com.synerset.venice.equations.data.CompoundingPeriodDTO;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import static ch.obermuhlner.math.big.DefaultBigDecimalMath.pow;
import static com.synerset.venice.GlobalVariables.DEF_DECIMAL_SCALE;

/**
 * Utility class containing helper methods for common financial and economic calculations,
 * such as rate conversions and compounding factor calculations.
 */
public class HelperEquations {

    private HelperEquations() {
        throw new IllegalStateException("Utility class");
    }

    /**
     * Converts an annual nominal rate to its monthly effective rate, assuming monthly compounding.
     * This is necessary to correctly break down an annual rate (like S&P 500 return or annual bond rate)
     * into a rate that can be compounded over shorter periods.
     * * Formula: r_m = (1 + R_ann)^(1/12) - 1
     * * @param annualRate The annual rate (R_ann) as a decimal (e.g., 0.10 for 10%).
     * @return The effective monthly rate (r_m) as a decimal.
     */
    public static BigDecimal annualToMonthlyEffectiveRate(BigDecimal annualRate) {
        BigDecimal base = BigDecimal.ONE.add(annualRate);
        BigDecimal exponent = BigDecimal.ONE.divide(BigDecimal.valueOf(12), DEF_DECIMAL_SCALE, RoundingMode.HALF_UP);
        BigDecimal monthlyFactor = pow(base, exponent);
        return monthlyFactor.subtract(BigDecimal.ONE);
    }

    /**
     * Calculates the total compounding factor for a series of periods.
     * This factor represents the total growth or loss ratio over the entire analysis period.
     * It is used to calculate the final adjusted value: InitialValue * CompoundingFactor.
     * * Formula: Factor = Product[ (1 + changeRate_i) ^ periodWeight_i ]
     * * @param units The list of compounding units, each containing a rate and a weight (t_m).
     * @return The final compounding factor (e.g., 1.10 for 10% total growth).
     */
    public static BigDecimal calculateCompoundingFactor(List<CompoundingPeriodDTO> units) {
        BigDecimal compoundingFactor = BigDecimal.ONE;

        for (CompoundingPeriodDTO unit : units) {
            // Formula: (1 + changeRate)^periodWeight
            BigDecimal base = BigDecimal.ONE.add(unit.changeRate());
            BigDecimal exponent = unit.periodWeight();

            BigDecimal unitFactor = pow(base, exponent);
            compoundingFactor = compoundingFactor.multiply(unitFactor);
        }
        return compoundingFactor;
    }

    /**
     * Calculates the total compounded return rate for a series of periods.
     * This rate is also known as the Geometric Mean Return or Total Return Rate.
     * * Formula: R_total = (Product[ (1 + r_i)^t_i ]) - 1
     * * @param units The list of compounding units.
     * @return The total return rate for the entire period (e.g., 0.10 for 10% total return).
     */
    public static BigDecimal calculateTotalReturnRate(List<CompoundingPeriodDTO> units) {
        BigDecimal compoundingFactor = calculateCompoundingFactor(units);
        return compoundingFactor.subtract(BigDecimal.ONE);
    }

}