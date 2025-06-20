package com.my.core.impl.service;

import com.my.core.config.EventsConfiguration;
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
import java.time.Month;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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

    private static final LocalDateTime NOW = LocalDateTime.of(2024, Month.OCTOBER, 16, 12, 45);
    private static final Date YEAR_AGO = Date.from(LocalDateTime.of(2023, Month.OCTOBER, 16, 12, 45)
                                                             .atZone(ZoneId.systemDefault()).toInstant());
    private static final Date YEAR_LATER = Date.from(LocalDateTime.of(2025, Month.OCTOBER, 16, 12, 45)
                                                           .atZone(ZoneId.systemDefault()).toInstant());
    private static final Date MONTH_AGO = Date.from(LocalDateTime.of(2024, Month.SEPTEMBER, 16, 12, 45)
                                                           .atZone(ZoneId.systemDefault()).toInstant());
    private static final Date MONTH_LATER = Date.from(LocalDateTime.of(2024, Month.NOVEMBER, 16, 12, 45)
                                                             .atZone(ZoneId.systemDefault()).toInstant());
    private static final Date DAY_AGO = Date.from(LocalDateTime.of(2024, Month.OCTOBER, 15, 12, 45)
                                                            .atZone(ZoneId.systemDefault()).toInstant());
    private static final Date DAY_LATER = Date.from(LocalDateTime.of(2024, Month.OCTOBER, 17, 12, 45)
                                                              .atZone(ZoneId.systemDefault()).toInstant());
    private static final Date HOUR_AGO = Date.from(LocalDateTime.of(2024, Month.OCTOBER, 16, 11, 45)
                                                          .atZone(ZoneId.systemDefault()).toInstant());
    private static final Date HOUR_LATER = Date.from(LocalDateTime.of(2024, Month.OCTOBER, 16, 13, 45)
                                                            .atZone(ZoneId.systemDefault()).toInstant());
    private static final Date MINUTE_AGO = Date.from(LocalDateTime.of(2024, Month.OCTOBER, 16, 12, 44)
                                                           .atZone(ZoneId.systemDefault()).toInstant());
    private static final Date MINUTE_LATER = Date.from(LocalDateTime.of(2024, Month.OCTOBER, 16, 12, 46)
                                                             .atZone(ZoneId.systemDefault()).toInstant());
    private static final Date NOW_DATE = Date.from(LocalDateTime.of(2024, Month.OCTOBER, 16, 12, 45)
                                                               .atZone(ZoneId.systemDefault()).toInstant());

    @InjectMocks
    private DefaultEventsService testInstance;

    @Mock
    private ResourceResolverFactory resourceResolverFactory;

    @Mock
    private EventsConfiguration eventsConfiguration;
    @Mock
    private ResourceResolver resourceResolver;
    @Mock
    private Resource eventsRootNode;
    @Mock
    private Resource completedEventResource;
    @Mock
    private Resource notCompletedEventResource;
    @Mock
    private Event completedEvent;
    @Mock
    private Event notCompletedEvent;
    @Mock
    private Resource someResource;

    Iterable<Resource> events;

    @Test
    public void shouldReturnCurrentEvents_whenDifferenceInYear() throws LoginException {
        when(completedEvent.getEndDate()).thenReturn(YEAR_AGO);
        when(notCompletedEvent.getEndDate()).thenReturn(YEAR_LATER);
        prepareHappyPath();

        List<Event> actualResult = testInstance.getCurrentEvents(NOW);

        assertNotNull(actualResult);
        assertFalse(actualResult.contains(completedEvent));
        assertTrue(actualResult.contains(notCompletedEvent));
    }

    @Test
    public void shouldReturnCurrentEvents_whenDifferenceInMonth() throws LoginException {
        when(completedEvent.getEndDate()).thenReturn(MONTH_AGO);
        when(notCompletedEvent.getEndDate()).thenReturn(MONTH_LATER);
        prepareHappyPath();

        List<Event> actualResult = testInstance.getCurrentEvents(NOW);

        assertNotNull(actualResult);
        assertFalse(actualResult.contains(completedEvent));
        assertTrue(actualResult.contains(notCompletedEvent));
    }

    @Test
    public void shouldReturnCurrentEvents_whenDifferenceInDay() throws LoginException {
        when(completedEvent.getEndDate()).thenReturn(DAY_AGO);
        when(notCompletedEvent.getEndDate()).thenReturn(DAY_LATER);
        prepareHappyPath();

        List<Event> actualResult = testInstance.getCurrentEvents(NOW);

        assertNotNull(actualResult);
        assertFalse(actualResult.contains(completedEvent));
        assertTrue(actualResult.contains(notCompletedEvent));
    }

    @Test
    public void shouldReturnCurrentEvents_whenDifferenceInHour() throws LoginException {
        when(completedEvent.getEndDate()).thenReturn(HOUR_AGO);
        when(notCompletedEvent.getEndDate()).thenReturn(HOUR_LATER);
        prepareHappyPath();

        List<Event> actualResult = testInstance.getCurrentEvents(NOW);

        assertNotNull(actualResult);
        assertFalse(actualResult.contains(completedEvent));
        assertTrue(actualResult.contains(notCompletedEvent));
    }

    @Test
    public void shouldReturnCurrentEvents_whenDifferenceInMinute() throws LoginException {
        when(completedEvent.getEndDate()).thenReturn(MINUTE_AGO);
        when(notCompletedEvent.getEndDate()).thenReturn(MINUTE_LATER);
        prepareHappyPath();

        List<Event> actualResult = testInstance.getCurrentEvents(NOW);

        assertNotNull(actualResult);
        assertFalse(actualResult.contains(completedEvent));
        assertTrue(actualResult.contains(notCompletedEvent));
    }

    @Test
    public void shouldNotReturnEvents_whenEndDateSameAsCurrentDate() throws LoginException {
        when(resourceResolverFactory.getServiceResourceResolver(anyMap())).thenReturn(resourceResolver);
        when(eventsConfiguration.getRootPath()).thenReturn(EventsConstants.DEFAULT_EVENTS_ROOT_NODE_PATH);
        when(resourceResolver.getResource(EventsConstants.DEFAULT_EVENTS_ROOT_NODE_PATH)).thenReturn(eventsRootNode);
        events = List.of(completedEventResource);
        when(completedEventResource.adaptTo(Event.class)).thenReturn(completedEvent);
        when(completedEvent.getEndDate()).thenReturn(NOW_DATE);
        when(eventsRootNode.getChildren()).thenReturn(events);
        when(completedEvent.getStatus()).thenReturn(EventsConstants.APPROVED_STATUS);

        List<Event> actualResult = testInstance.getCurrentEvents(NOW);

        assertNotNull(actualResult);
        assertFalse(actualResult.contains(completedEvent));
    }

    @Test
    public void shouldReturnCurrentEvents_whenFoundedResourceNotAdaptableToEvent() throws LoginException {
        when(resourceResolverFactory.getServiceResourceResolver(anyMap())).thenReturn(resourceResolver);
        when(eventsConfiguration.getRootPath()).thenReturn(EventsConstants.DEFAULT_EVENTS_ROOT_NODE_PATH);
        when(resourceResolver.getResource(EventsConstants.DEFAULT_EVENTS_ROOT_NODE_PATH)).thenReturn(eventsRootNode);
        events = List.of(someResource);
        when(someResource.adaptTo(Event.class)).thenReturn(null);
        when(eventsRootNode.getChildren()).thenReturn(events);

        List<Event> actualResult = testInstance.getCurrentEvents(NOW);

        assertNotNull(actualResult);
        assertTrue(actualResult.isEmpty());
    }

    @Test
    public void shouldReturnCurrentEvents_whenEndDateIsNotDefined() throws LoginException {
        when(resourceResolverFactory.getServiceResourceResolver(anyMap())).thenReturn(resourceResolver);
        when(eventsConfiguration.getRootPath()).thenReturn(EventsConstants.DEFAULT_EVENTS_ROOT_NODE_PATH);
        when(resourceResolver.getResource(EventsConstants.DEFAULT_EVENTS_ROOT_NODE_PATH)).thenReturn(eventsRootNode);
        events = List.of(notCompletedEventResource);
        when(notCompletedEventResource.adaptTo(Event.class)).thenReturn(notCompletedEvent);
        when(notCompletedEvent.getEndDate()).thenReturn(null);
        when(eventsRootNode.getChildren()).thenReturn(events);
        when(notCompletedEvent.getStatus()).thenReturn(EventsConstants.APPROVED_STATUS);

        List<Event> actualResult = testInstance.getCurrentEvents(NOW);

        assertNotNull(actualResult);
        assertTrue(actualResult.contains(notCompletedEvent));
    }

    @Test
    public void shouldReturnEmptyList_whenRootEventsNodeNotFound() throws LoginException {
        when(resourceResolverFactory.getServiceResourceResolver(anyMap())).thenReturn(resourceResolver);
        when(eventsConfiguration.getRootPath()).thenReturn(EventsConstants.DEFAULT_EVENTS_ROOT_NODE_PATH);
        when(resourceResolver.getResource(EventsConstants.DEFAULT_EVENTS_ROOT_NODE_PATH)).thenReturn(null);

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

    @Test
    public void shouldNotReturnEvent_whenStatusIsRejected() throws LoginException {
        when(resourceResolverFactory.getServiceResourceResolver(anyMap())).thenReturn(resourceResolver);
        when(eventsConfiguration.getRootPath()).thenReturn(EventsConstants.DEFAULT_EVENTS_ROOT_NODE_PATH);
        when(resourceResolver.getResource(EventsConstants.DEFAULT_EVENTS_ROOT_NODE_PATH)).thenReturn(eventsRootNode);
        events = List.of(notCompletedEventResource);
        when(notCompletedEventResource.adaptTo(Event.class)).thenReturn(notCompletedEvent);
        when(eventsRootNode.getChildren()).thenReturn(events);
        when(notCompletedEvent.getStatus()).thenReturn(EventsConstants.REJECTED_STATUS);

        List<Event> actualResult = testInstance.getCurrentEvents(NOW);

        assertNotNull(actualResult);
        assertFalse(actualResult.contains(notCompletedEvent));
    }

    @Test
    public void shouldNotReturnEvent_whenStatusIsNull() throws LoginException {
        when(resourceResolverFactory.getServiceResourceResolver(anyMap())).thenReturn(resourceResolver);
        when(eventsConfiguration.getRootPath()).thenReturn(EventsConstants.DEFAULT_EVENTS_ROOT_NODE_PATH);
        when(resourceResolver.getResource(EventsConstants.DEFAULT_EVENTS_ROOT_NODE_PATH)).thenReturn(eventsRootNode);
        events = List.of(notCompletedEventResource);
        when(notCompletedEventResource.adaptTo(Event.class)).thenReturn(notCompletedEvent);
        when(eventsRootNode.getChildren()).thenReturn(events);
        when(notCompletedEvent.getStatus()).thenReturn(null);

        List<Event> actualResult = testInstance.getCurrentEvents(NOW);

        assertNotNull(actualResult);
        assertFalse(actualResult.contains(notCompletedEvent));
    }

    private void prepareHappyPath() throws LoginException {
        when(resourceResolverFactory.getServiceResourceResolver(anyMap())).thenReturn(resourceResolver);
        when(eventsConfiguration.getRootPath()).thenReturn(EventsConstants.DEFAULT_EVENTS_ROOT_NODE_PATH);
        when(resourceResolver.getResource(EventsConstants.DEFAULT_EVENTS_ROOT_NODE_PATH)).thenReturn(eventsRootNode);
        events = List.of(completedEventResource, notCompletedEventResource);
        when(completedEventResource.adaptTo(Event.class)).thenReturn(completedEvent);
        when(notCompletedEventResource.adaptTo(Event.class)).thenReturn(notCompletedEvent);
        when(eventsRootNode.getChildren()).thenReturn(events);
        when(completedEvent.getStatus()).thenReturn(EventsConstants.APPROVED_STATUS);
        when(notCompletedEvent.getStatus()).thenReturn(EventsConstants.APPROVED_STATUS);
    }
}