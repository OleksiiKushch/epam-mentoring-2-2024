package com.my.core.impl.utils;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

public class GeneralUtils {

    private static final String ITERABLE_IS_NULL_ERROR_MESSAGE = "Target Iterable object cannot be null.";
    private static final String DATE_IS_NULL_ERROR_MESSAGE = "Date cannot be null.";

    public static <T> Stream<T> toStream(Iterable<T> iterable) {
        ValidationUtils.notNull(iterable, ITERABLE_IS_NULL_ERROR_MESSAGE);
        return StreamSupport.stream(iterable.spliterator(), false);
    }

    public static LocalDateTime toLocalDateTime(Date date) {
        ValidationUtils.notNull(date, DATE_IS_NULL_ERROR_MESSAGE);
        return date.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();
    }

    public static Calendar toGregorianCalendar(Date date) {
        Calendar result = new GregorianCalendar();
        result.setTime(date);
        return result;
    }
}
