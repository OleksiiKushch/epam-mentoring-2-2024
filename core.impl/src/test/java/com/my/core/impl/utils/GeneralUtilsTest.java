package com.my.core.impl.utils;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.time.Month;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith (MockitoExtension.class)
class GeneralUtilsTest {

    private static final String ITERABLE_IS_NULL_ERROR_MESSAGE = "Target Iterable object cannot be null.";
    private static final String DATE_IS_NULL_ERROR_MESSAGE = "Date cannot be null.";

    private static final List<String> TEST_LIST = List.of("Element-1", "Element-2", "Element-3");
    private static final Date TEST_DATE = Date.from(LocalDateTime.of(2024, Month.OCTOBER, 16, 12, 45)
                                                            .atZone(ZoneId.systemDefault()).toInstant());
    private static final LocalDateTime EXPECTED_LOCAL_DATE_TIME =
            LocalDateTime.of(2024, Month.OCTOBER, 16, 12, 45);

    @Test
    public void shouldConvertIterableToStream() {
        Stream<String> actualResult = GeneralUtils.toStream(TEST_LIST);

        assertNotNull(actualResult);
        List<String> resultList = actualResult.collect(Collectors.toList());
        assertEquals(TEST_LIST.size(), resultList.size());
        assertTrue(resultList.containsAll(TEST_LIST));
    }

    @Test
    public void shouldThrowException_whenIterableToStream_andIterableIsNull() {
        Exception exception = assertThrows(IllegalArgumentException.class, () ->
                GeneralUtils.toStream(null));

        assertNotNull(exception);
        assertEquals(ITERABLE_IS_NULL_ERROR_MESSAGE, exception.getMessage());
    }

    @Test
    public void shouldConvertDateToLocalDateTime() {
        LocalDateTime actualResult = GeneralUtils.toLocalDateTime(TEST_DATE);

        assertNotNull(actualResult);
        assertEquals(EXPECTED_LOCAL_DATE_TIME, actualResult);
    }

    @Test
    public void shouldThrowException_whenDateToLocalDateTime_andDateIsNull() {
        Exception exception = assertThrows(IllegalArgumentException.class, () ->
                GeneralUtils.toLocalDateTime(null));

        assertNotNull(exception);
        assertEquals(DATE_IS_NULL_ERROR_MESSAGE, exception.getMessage());
    }
}