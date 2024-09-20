package com.my.core.impl.component;

import com.my.core.service.MessageProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Iterator;
import java.util.List;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith (MockitoExtension.class)
class MyMessengerTest {

    private static final int EXECUTION_PERIOD = 3;
    private static final String MESSAGE = "Some message.";

    @InjectMocks
    private MyMessenger testInstance;

    @Mock
    private List<MessageProvider> messageProviders;

    @Mock
    private MyMessenger.Configuration configuration;
    @Mock
    private Iterator<MessageProvider> messageProviderIterator;
    @Mock
    private MessageProvider messageProvider;

    @Test
    public void shouldStartExecuting() {
        when(messageProviders.isEmpty()).thenReturn(false);
        when(configuration.executionPeriod()).thenReturn(EXECUTION_PERIOD);
        when(messageProviders.iterator()).thenReturn(messageProviderIterator);
        when(messageProviderIterator.hasNext()).thenReturn(true).thenReturn(false);
        when(messageProviderIterator.next()).thenReturn(messageProvider);
        when(messageProvider.getMessage()).thenReturn(MESSAGE);

        testInstance.activate(configuration);
    }

    @Test
    public void shouldNotStartExecuting_whenMessageProvidersIsEmpty() {
        when(messageProviders.isEmpty()).thenReturn(true);

        testInstance.activate(configuration);

        verify(messageProvider, never()).getMessage();
    }
}