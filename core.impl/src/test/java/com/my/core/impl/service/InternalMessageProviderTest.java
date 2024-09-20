package com.my.core.impl.service;

import org.apache.commons.lang3.ArrayUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith (MockitoExtension.class)
class InternalMessageProviderTest {

    private static final long RANDOM_SEED = 31L;
    private static final String DEFAULT_MESSAGE = "Some default message for the Internal Message Provider.";
    private static final String MESSAGE_1 = "First message.";
    private static final String MESSAGE_2 = "Second message.";
    private static final String MESSAGE_3 = "Third message.";
    private static final String[] PHRASES_SINGLE_MESSAGE = { MESSAGE_1 };
    private static final String[] PHRASES_FULL = { MESSAGE_1, MESSAGE_2, MESSAGE_3 };

    @InjectMocks
    private InternalMessageProvider testInstance;

    @Mock
    private InternalMessageProvider.Configuration configuration;

    @Test
    public void shouldGetMessage_whenPhrasesContainsSingleMessage() {
        when(configuration.phrases()).thenReturn(PHRASES_SINGLE_MESSAGE);
        when(configuration.randomSeed()).thenReturn(RANDOM_SEED);
        testInstance.activate(configuration);

        String actualResult = testInstance.getMessage();

        assertEquals(MESSAGE_1, actualResult);
    }

    @Test
    public void shouldGetRandomMessage_whenPhrasesContainsSeveralMessages() {
        when(configuration.phrases()).thenReturn(PHRASES_FULL);
        when(configuration.randomSeed()).thenReturn(RANDOM_SEED);
        testInstance.activate(configuration);

        String actualResult = testInstance.getMessage();

        assertTrue(ArrayUtils.contains(PHRASES_FULL, actualResult));
    }

    @Test
    public void shouldGetDefaultMessage_whenPhrasesIsEmpty() {
        when(configuration.phrases()).thenReturn(ArrayUtils.EMPTY_STRING_ARRAY);
        testInstance.activate(configuration);

        String actualResult = testInstance.getMessage();

        assertEquals(DEFAULT_MESSAGE, actualResult);
    }

}