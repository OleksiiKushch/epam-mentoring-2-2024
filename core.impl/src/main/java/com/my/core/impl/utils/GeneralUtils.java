package com.my.core.impl.utils;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

public class GeneralUtils {

    public static LocalDateTime toLocalDateTime(Date date) {
        return date.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();
    }
}
