package com.my.core.impl.service;

import com.my.core.impl.constants.EventsConstants;
import com.my.core.model.Event;
import org.apache.sling.api.resource.LoginException;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ResourceResolverFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.osgi.framework.ServiceException;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.Mockito.when;

@ExtendWith (MockitoExtension.class)
class DefaultEventsServiceTest {

    private static final String NOW_IS_NULL_ERROR_MESSAGE = "The argument \"now\" cannot be null.";
    private static final String LOGIN_EXCEPTION_ERROR_MESSAGE =
            "Cannot derive user name for bundle epam-mentoring-2-2024.core.impl [636] and sub service epameventsserviceuser";

    private static final LocalDateTime NOW = LocalDateTime.of(2024, 10, 16, 12, 45);
    private static final Date YEAR_AGO = Date.from(LocalDateTime.of(2023, 10, 16, 12, 45)
                                                             .atZone(ZoneId.systemDefault()).toInstant());
    private static final Date YEAR_LATER = Date.from(LocalDateTime.of(2025, 10, 16, 12, 45)
                                                           .atZone(ZoneId.systemDefault()).toInstant());

    @InjectMocks
    private DefaultEventsService testInstance;

    @Mock
    private ResourceResolverFactory resourceResolverFactory;

    @Mock
    private ResourceResolver resourceResolver;
    @Mock
    private Resource eventsRootNode;
    @Mock
    private Resource completedYearBeforeEventResource;
    @Mock
    private Resource completedAfterYearEventResource;
    @Mock
    private Event completedYearBeforeEvent;
    @Mock
    private Event completedAfterYearEvent;

    Iterable<Resource> events;

    @Test
    public void shouldReturnCurrentEvents() throws LoginException {
        when(resourceResolverFactory.getServiceResourceResolver(anyMap())).thenReturn(resourceResolver);
        when(resourceResolver.getResource(EventsConstants.EVENTS_ROOT_NODE_PATH)).thenReturn(eventsRootNode);
        prepareEvents();
        when(eventsRootNode.getChildren()).thenReturn(events);

        List<Event> actualResult = testInstance.getCurrentEvents(NOW);

        assertNotNull(actualResult);
        assertTrue(actualResult.contains(completedAfterYearEvent));
    }

    @Test
    public void shouldReturnEmptyList_whenRootEventsNodeNotFound() throws LoginException {
        when(resourceResolverFactory.getServiceResourceResolver(anyMap())).thenReturn(resourceResolver);
        when(resourceResolver.getResource(EventsConstants.EVENTS_ROOT_NODE_PATH)).thenReturn(null);

        List<Event> actualResult = testInstance.getCurrentEvents(NOW);

        assertNotNull(actualResult);
        assertTrue(actualResult.isEmpty());
    }

    @Test
    public void shouldThrowException_whenNowIsNull() {
        Exception exception = assertThrows(IllegalArgumentException.class, () ->
                testInstance.getCurrentEvents(null));

        assertNotNull(exception);
        assertEquals(NOW_IS_NULL_ERROR_MESSAGE, exception.getMessage());
    }

    @Test
    public void shouldThrowException_whenSomethingWentWrongWhileLogging() throws LoginException {
        when(resourceResolverFactory.getServiceResourceResolver(anyMap())).thenThrow(new LoginException(LOGIN_EXCEPTION_ERROR_MESSAGE));

        Exception exception = assertThrows(ServiceException.class, () ->
                testInstance.getCurrentEvents(NOW));

        assertNotNull(exception);
        assertEquals(LOGIN_EXCEPTION_ERROR_MESSAGE, exception.getMessage());
    }

    private void prepareEvents() {
        events = List.of(completedYearBeforeEventResource, completedAfterYearEventResource);
        when(completedYearBeforeEventResource.adaptTo(Event.class)).thenReturn(completedYearBeforeEvent);
        when(completedAfterYearEventResource.adaptTo(Event.class)).thenReturn(completedAfterYearEvent);
        when(completedYearBeforeEvent.getEndDate()).thenReturn(YEAR_AGO);
        when(completedAfterYearEvent.getEndDate()).thenReturn(YEAR_LATER);
    }
}