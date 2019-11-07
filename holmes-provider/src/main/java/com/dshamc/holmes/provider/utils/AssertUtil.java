package com.dshamc.holmes.provider.utils;

import com.dshamc.holmes.provider.exception.StrategyException;

import java.util.Objects;

public class AssertUtil {

    public static void isNull(Object validate, String message) {
        if (Objects.nonNull(validate)) {
            throw new StrategyException(message);
        }
    }

    public static void notNull(Object validate, String message) {
        if (Objects.isNull(validate)) {
            throw new StrategyException(message);
        }
    }

    public static void isFalse(boolean validate, String message) {
        if (validate) {
            throw new StrategyException(message);
        }
    }

    public static void isTrue(boolean validate, String message) {
        if (!validate) {
            throw new StrategyException(message);
        }
    }

}
