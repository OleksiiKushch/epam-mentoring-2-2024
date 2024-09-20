package com.my.core.impl.service;

import org.apache.http.HttpEntity;
import org.apache.http.HttpStatus;
import org.apache.http.StatusLine;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.osgi.services.HttpClientBuilderFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith (MockitoExtension.class)
class ExternalMessageProviderTest {

    private static final String ENDPOINT_URL = "https://com.my/test";
    private static final String DEFAULT_MESSAGE = "Some default message.";

    @InjectMocks
    private ExternalMessageProvider testInstance;

    @Mock
    private HttpClientBuilderFactory httpClientBuilderFactory;

    @Mock
    private HttpClientBuilder httpClientBuilder;
    @Mock
    private CloseableHttpClient httpClient;
    @Mock
    private CloseableHttpResponse httpResponse;
    @Mock
    private StatusLine statusLine;
    @Mock
    private HttpEntity httpEntity;
    @Mock
    private ExternalMessageProvider.Configuration configuration;

    @Captor
    private ArgumentCaptor<HttpGet> httpGetCaptor;

    @BeforeEach
    public void setUp() {
        when(httpClientBuilderFactory.newBuilder()).thenReturn(httpClientBuilder);
        when(httpClientBuilder.build()).thenReturn(httpClient);
        when(configuration.endpointUrl()).thenReturn(ENDPOINT_URL);
    }

    @Test
    public void shouldSendRequestToReceiveMessage() throws IOException {
        when(httpClient.execute(any(HttpGet.class))).thenReturn(httpResponse);
        when(httpResponse.getStatusLine()).thenReturn(statusLine);
        when(statusLine.getStatusCode()).thenReturn(HttpStatus.SC_OK);
        when(httpResponse.getEntity()).thenReturn(httpEntity);
        testInstance.activate(configuration);

        testInstance.getMessage();

        verify(httpClient).execute(httpGetCaptor.capture());
        assertEquals(ENDPOINT_URL, httpGetCaptor.getValue().getURI().toString());
    }

    @Test
    public void shouldGetDefaultMessage_whenWasReceivedNotOkResponse() throws IOException {
        when(configuration.defaultValue()).thenReturn(DEFAULT_MESSAGE);
        when(httpClient.execute(any(HttpGet.class))).thenReturn(httpResponse);
        when(httpResponse.getStatusLine()).thenReturn(statusLine);
        when(statusLine.getStatusCode()).thenReturn(HttpStatus.SC_BAD_REQUEST);
        testInstance.activate(configuration);

        String actualResult = testInstance.getMessage();

        verify(httpClient).execute(httpGetCaptor.capture());
        assertEquals(ENDPOINT_URL, httpGetCaptor.getValue().getURI().toString());
        assertEquals(DEFAULT_MESSAGE, actualResult);
    }

    @Test
    public void shouldGetDefaultMessage_whenErrorOccurredWhileSendingRequest() throws IOException {
        when(configuration.defaultValue()).thenReturn(DEFAULT_MESSAGE);
        when(httpClient.execute(any(HttpGet.class))).thenThrow(IOException.class);
        testInstance.activate(configuration);

        String actualResult = testInstance.getMessage();

        verify(httpClient).execute(httpGetCaptor.capture());
        assertEquals(ENDPOINT_URL, httpGetCaptor.getValue().getURI().toString());
        assertEquals(DEFAULT_MESSAGE, actualResult);
    }
}