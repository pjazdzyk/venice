package com.synerset.venice.equations.data;

import java.math.BigDecimal;

/**
 * Data Transfer Object representing a single compounding unit (a period, e.g., a month)
 * for financial calculations. This object holds the rate and the period weight (t_m),
 * allowing for geometric interpolation.
 */
public record CompoundingPeriodDTO(
        /**
         * The change rate for the period (e.g., inflation rate or opportunity rate).
         */
        BigDecimal changeRate,

        /**
         * The weight of the period, representing the fraction of the full period (t_m).
         * E.g., 0.5 for half a month, 1.0 for a full month.
         */
        BigDecimal periodWeight
) {

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private BigDecimal changeRate;
        private BigDecimal periodWeight;

        public Builder changeRate(BigDecimal changeRate) {
            this.changeRate = changeRate;
            return this;
        }

        public Builder periodWeight(BigDecimal periodWeight) {
            this.periodWeight = periodWeight;
            return this;
        }

        public CompoundingPeriodDTO build() {
            return new CompoundingPeriodDTO(changeRate, periodWeight);
        }
    }

    public Builder toBuilder() {
        return new Builder()
                .changeRate(this.changeRate)
                .periodWeight(this.periodWeight);
    }

}