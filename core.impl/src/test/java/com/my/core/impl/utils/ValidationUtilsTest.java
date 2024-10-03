package com.my.core.impl.utils;

import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith (MockitoExtension.class)
class ValidationUtilsTest {

    private static final String NOT_NULL_ERROR_MESSAGE = "Object should not be null";
    private static final String NOT_EMPTY_STRING_ERROR_MESSAGE = "String should not be empty or blank";

    private static final String NOT_EMPTY_STRING = "Some not empty string.";

    @Test
    public void shouldNotThrowAnyException_whenObjectIsNotNull() {
        assertDoesNotThrow(() -> ValidationUtils.notNull(new Object(), NOT_NULL_ERROR_MESSAGE));
    }

    @Test
    public void shouldThrowIllegalArgumentException_whenObjectIsNull() {
        Exception exception = assertThrows(IllegalArgumentException.class, () ->
                ValidationUtils.notNull(null, NOT_NULL_ERROR_MESSAGE));

        assertEquals(NOT_NULL_ERROR_MESSAGE, exception.getMessage());
    }

    @Test
    public void shouldNotThrowAnyException_whenStringIsNonEmpty() {
        assertDoesNotThrow(() -> ValidationUtils.notEmptyString(NOT_EMPTY_STRING, NOT_EMPTY_STRING_ERROR_MESSAGE));
    }

    @Test
    public void shouldThrowIllegalArgumentException_whenStringIsEmpty() {
        Exception exception = assertThrows(IllegalArgumentException.class, () ->
                ValidationUtils.notEmptyString(StringUtils.EMPTY, NOT_EMPTY_STRING_ERROR_MESSAGE));

        assertEquals(NOT_EMPTY_STRING_ERROR_MESSAGE, exception.getMessage());
    }

    @Test
    public void shouldThrowIllegalArgumentException_whenStringIsBlank() {
        Exception exception = assertThrows(IllegalArgumentException.class, () ->
                ValidationUtils.notEmptyString(StringUtils.SPACE, NOT_EMPTY_STRING_ERROR_MESSAGE));

        assertEquals(NOT_EMPTY_STRING_ERROR_MESSAGE, exception.getMessage());
    }
}