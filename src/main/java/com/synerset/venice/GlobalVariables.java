package com.synerset.venice;

import java.math.RoundingMode;

public class GlobalVariables {

    private GlobalVariables() {
        throw new IllegalStateException("Utility class");
    }

    public static final int DEF_DECIMAL_SCALE = 30;
    public static final RoundingMode DEF_ROUNDING_MODE = RoundingMode.HALF_UP;

}
