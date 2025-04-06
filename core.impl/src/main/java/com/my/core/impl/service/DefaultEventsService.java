package com.my.core.impl.service;

import com.my.core.config.EventsConfiguration;
import com.my.core.impl.constants.EventsConstants;
import com.my.core.impl.model.EventsReportImpl;
import com.my.core.impl.utils.GeneralUtils;
import com.my.core.impl.utils.SecurityHelper;
import com.my.core.impl.utils.ValidationUtils;
import com.my.core.model.Event;
import com.my.core.model.EventsReport;
import com.my.core.service.search.EventsSearchService;
import com.my.core.service.search.SearchServiceFactory;
import com.my.core.service.EventsService;
import org.apache.sling.api.resource.LoginException;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ResourceResolverFactory;
import org.osgi.framework.ServiceException;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.jcr.Node;
import javax.jcr.RepositoryException;
import javax.jcr.Session;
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
    private static final String RESOURCE_NOT_FOUND_ERROR_MESSAGE = "Resource not found for path: '%s'";
    private static final String ADAPT_TO_EVENT_ERROR_MESSAGE = "Failed to adapt resource at path: '%s' to Event sling model.";

    @Reference
    private ResourceResolverFactory resourceResolverFactory;
    @Reference
    private EventsConfiguration eventsConfiguration;
    @Reference
    private SearchServiceFactory<EventsSearchService> searchServiceFactory;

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
    public EventsReport getEventsReport() {
        try (ResourceResolver resourceResolver = SecurityHelper.getServiceResourceResolver(resourceResolverFactory, EventsConstants.CORE_SERVICE_USER)) {
            EventsSearchService searchService = searchServiceFactory.getSearchService();

            Session session = resourceResolver.adaptTo(Session.class);

            if (Objects.isNull(session)) {
                LOGGER.error(SESSION_IS_NULL_ERROR_MESSAGE);
                throw new ServiceException(SESSION_IS_NULL_ERROR_MESSAGE);
            }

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
            result.setNeverActivatedEventPagesCount(searchService.geAllNeverActivatedEventPages(session).size());

            Map<String, Integer> eventPagesWithEventCount =
                    Stream.concat(Stream.concat(completedEvents.stream(), ongoingEvents.stream()), upcomingEvents.stream())
                            .map(node -> adaptNodeToEvent(node, resourceResolver))
                            // TODO: Check difference between `event.getLink()` and `node.getPage()` for event node
                            .map(event -> Map.entry(event.getLink(), searchService.getAllEventPagesWithEvent(session, event).size()))
                            .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

            result.setEventPagesWithEventCount(eventPagesWithEventCount);
            return result;
        } catch (LoginException exception) {
            LOGGER.error(exception.getMessage());
            throw new ServiceException(exception.getMessage());
        }
    }

    private Event adaptNodeToEvent(Node node, ResourceResolver resourceResolver) {
        String nodePath;
        try {
            nodePath = node.getPath();
        } catch (RepositoryException exception) {
            LOGGER.error(exception.getMessage());
            throw new ServiceException(exception.getMessage());
        }

        Resource resource = resourceResolver.getResource(nodePath);
        if (Objects.isNull(resource)) {
            String message = formErrorMessage(RESOURCE_NOT_FOUND_ERROR_MESSAGE, nodePath);
            LOGGER.error(message);
            throw new ServiceException(message);
        }

        Event event = resource.adaptTo(Event.class);
        if (Objects.isNull(event)) {
            String message = formErrorMessage(ADAPT_TO_EVENT_ERROR_MESSAGE, nodePath);
            LOGGER.error(message);
            throw new ServiceException(message);
        }

        return event;
    }

    private String formErrorMessage(String message, Object... arguments) {
        return String.format(message, arguments);
    }
}
