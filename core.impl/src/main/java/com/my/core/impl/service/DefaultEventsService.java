package com.my.core.impl.service;

import com.my.core.config.EventsConfiguration;
import com.my.core.impl.constants.EventsConstants;
import com.my.core.impl.model.EventsReportImpl;
import com.my.core.impl.utils.GeneralUtils;
import com.my.core.impl.utils.SecurityHelper;
import com.my.core.impl.utils.ServiceUtils;
import com.my.core.impl.utils.ValidationUtils;
import com.my.core.model.Event;
import com.my.core.model.EventsReport;
import com.my.core.service.search.EventsSearchService;
import com.my.core.service.search.SearchServiceProvider;
import com.my.core.service.EventsService;
import org.apache.sling.api.resource.LoginException;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ResourceResolverFactory;
import org.osgi.framework.ServiceException;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.jcr.Node;
import javax.jcr.Session;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Component (service = EventsService.class, immediate = true)
public class DefaultEventsService implements EventsService {

    private static final Logger LOGGER = LoggerFactory.getLogger(DefaultEventsService.class);

    private static final String NOW_IS_NULL_ERROR_MESSAGE = "The argument \"now\" cannot be null.";
    private static final String SESSION_IS_NULL_ERROR_MESSAGE = "Failed to retrieve the session.";

    @Reference
    private ResourceResolverFactory resourceResolverFactory;
    @Reference
    private EventsConfiguration eventsConfiguration;
    @Reference
    private SearchServiceProvider<EventsSearchService> searchServiceProvider;

    /**
     * Considers only the events located under the default root path for events, as defined in the configuration {@link com.my.core.impl.config.EventsConfigurationImpl}.
     */
    @Override
    public List<Event> getCurrentEvents(LocalDateTime now) {
        ValidationUtils.notNull(now, NOW_IS_NULL_ERROR_MESSAGE);
        try (ResourceResolver resourceResolver = SecurityHelper.getServiceResourceResolver(resourceResolverFactory, EventsConstants.EPAM_EVENTS_SERVICE_USER)) {
            return Optional.ofNullable(resourceResolver.getResource(eventsConfiguration.getRootPath()))
                    .map(rootNode -> GeneralUtils.toStream(rootNode.getChildren())
                            .map(resource -> resource.adaptTo(Event.class))
                            .filter(Objects::nonNull)
                            .filter(event -> Objects.isNull(event.getEndDate()) ||
                                    now.isBefore(GeneralUtils.toLocalDateTime(event.getEndDate())))
                            .collect(Collectors.toList())
                    ).orElseGet(Collections::emptyList);
        } catch (LoginException exception) {
            LOGGER.error(exception.getMessage());
            throw new ServiceException(exception.getMessage());
        }
    }

    @Override
    public EventsReport prepareEventsReport() {
        try (ResourceResolver resourceResolver = SecurityHelper.getServiceResourceResolver(
                resourceResolverFactory, EventsConstants.EPAM_EVENTS_SEARCH_SERVICE_USER)) {
            EventsSearchService searchService = searchServiceProvider.getSearchService();

            Session session = resourceResolver.adaptTo(Session.class);

            if (Objects.isNull(session)) {
                LOGGER.error(SESSION_IS_NULL_ERROR_MESSAGE);
                throw new ServiceException(SESSION_IS_NULL_ERROR_MESSAGE);
            }

            Instant beforeTimeInstant = Instant.now();

            List<Node> completedEvents = searchService.getAllCompletedEvents(session);
            List<Node> ongoingEvents = searchService.getAllOngoingEvents(session);
            List<Node> upcomingEvents = searchService.getAllUpcomingEvents(session);

            EventsReportImpl result = new EventsReportImpl();

            result.setUnconfiguredEventInfoCount(searchService.getAllUnconfiguredEventInfoComponents(session).size());
            result.setCompletedEventsCount(completedEvents.size());
            result.setOngoingEventsCount(ongoingEvents.size());
            result.setUpcomingEventsCount(upcomingEvents.size());
            result.setActivatedEventPagesCount(searchService.getAllActivatedEventPages(session).size());
            result.setDeactivatedEventPagesCount(searchService.getAllDeactivatedEventPages(session).size());
            result.setNeverActivatedEventPagesCount(searchService.getAllNeverActivatedEventPages(session).size());

            Map<String, Integer> eventPagesWithEventCount =
                    Stream.concat(Stream.concat(completedEvents.stream(), ongoingEvents.stream()), upcomingEvents.stream())
                            .map(ServiceUtils::getNodePath)
                            .map(eventPath -> Map.entry(eventPath, searchService.getAllEventPagesWithEvent(session, eventPath).size()))
                            .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
            result.setEventPagesWithEventCount(eventPagesWithEventCount);

            // Alternative implementation of getting event pages with event count (`setEventPagesWithEventCount` method) via a single query (using techniques such as JOIN).
            // Warning: The Query Builder implementation is limited in nesting (how deep the component containing the event is). This is configurable in the corresponding implementation.
            // Also, as a result, this implementation does not include events that are not used anywhere in the content (not configured in any EventInfo component or its descendants (like EventInfoWithImage)).
            // result.setEventPagesWithEventCount(searchService.getAllEventPagesWithUsedEvents(session));

            result.setSearchStrategy(searchServiceProvider.getSearchStrategy());
            result.setTotalSearchTime(Duration.between(beforeTimeInstant, Instant.now()));

            return result;
        } catch (LoginException exception) {
            LOGGER.error(exception.getMessage());
            throw new ServiceException(exception.getMessage());
        }
    }
}
