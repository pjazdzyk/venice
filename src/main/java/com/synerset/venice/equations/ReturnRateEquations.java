package com.synerset.venice.equations;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static com.synerset.venice.GlobalVariables.DEF_DECIMAL_SCALE;
import static com.synerset.venice.GlobalVariables.DEF_ROUNDING_MODE;

public class ReturnRateEquations {

    private ReturnRateEquations() {
        throw new IllegalStateException("Utility class");
    }

    public static BigDecimal simpleReturnRate(BigDecimal initialValue, BigDecimal finalValue) {
        return finalValue.subtract(initialValue)
                .divide(initialValue, DEF_DECIMAL_SCALE, DEF_ROUNDING_MODE);
    }

    public static BigDecimal returnOnInvestmentROIC(BigDecimal interest, BigDecimal totalInvestmentCost) {
        return interest.divide(totalInvestmentCost, DEF_DECIMAL_SCALE, DEF_ROUNDING_MODE);
    }

}
