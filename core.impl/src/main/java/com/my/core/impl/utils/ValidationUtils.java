package com.my.core.impl.utils;

import org.apache.commons.lang3.StringUtils;

import java.util.Objects;

public final class ValidationUtils {

    private ValidationUtils() {}

    public static void notNull(Object object, String errorMessage) {
        if (Objects.isNull(object)) {
            throw new IllegalArgumentException(errorMessage);
        }
    }

    public static void notEmptyString(String str, String errorMessage) {
        if (StringUtils.isEmpty(str) || StringUtils.isBlank(str)) {
            throw new IllegalArgumentException(errorMessage);
        }
    }
}
