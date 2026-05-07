package com.my.core.service.search;

import javax.jcr.Node;
import javax.jcr.Session;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public interface EventsSearchService {

    SearchStrategy getSearchStrategy();

    /**
     * Returns list of nodes of Event Info components (and its descendants, e.g., Event Info With Image) that are not configured.
     * Not configured means, i.e., event is not selected in corresponding component (empty value or there is no `event` property at all).
     * This method searches through all pages under the `/content` folder, and it also looks under the `/conf` folder.
     * Specifically, we're interested in the fact that components can also be on the templates themselves — in the **structure** content.
     * Unfortunately, the current implementation also searches in the **initial** content, which we are not really interested in.
     * Ideally, we want it to only search in the **structure** mode. However, it's very difficult and not practical to limit the search in that way.
     * <p>
     * Notes: Pay attention that component can be configured (with some actual value on `event` property), but on page not,
     * not selected in component dialog; as a result, not displayed corresponding data on page. It's because Event Info components and its descendants
     * only work with current (ongoing and upcoming) events, and if the event is already over (completed), it ignores it. And also
     * it considers only the events located under the default root path for events as defined in the configuration {@link com.my.core.impl.config.EventsConfigurationImpl}
     * @see com.my.core.service.EventsService#getCurrentEvents(java.time.LocalDateTime)
     * @see com.my.core.impl.service.DefaultEventsService#getCurrentEvents(java.time.LocalDateTime)
     * @see com.my.core.impl.servlet.CurrentEventsDatasourceServlet
     * </p>
     */
    List<Node> getAllUnconfiguredEventInfoComponents(Session session);

    // TODO: Add a parameter for the current date time (`now`). Same for `getAllOngoingEvents` and `getAllUpcomingEvents` methods.
    //  It is useful for creating a consistent report where the same date is used everywhere. Maybe also add it to Report model.
    //  If it is null, generate the current date time automatically.
    /**
     * Returns list of nodes of events that already finished (completed) (event end date is before current date). Also, result list sorted by event name.
     */
    List<Node> getAllCompletedEvents(Session session);

    /**
     * Returns list of nodes of events that are in progress (ongoing) (event start date is before current date and event end date is after or equal to current date). Also, result list is sorted by event name.
     */
    List<Node> getAllOngoingEvents(Session session);

    /**
     * Returns list of nodes of events that are not yet started (upcoming) (event start date is after current date). Also, result list sorted by event name.
     */
    List<Node> getAllUpcomingEvents(Session session);

    List<Node> getAllActivatedEventPages(Session session);

    List<Node> getAllDeactivatedEventPages(Session session);

    List<Node> getAllNeverActivatedEventPages(Session session);

    List<Node> getAllEventPages(Session session);

    List<Node> getAllEventPagesWithEvent(Session session, String eventPath);

    /**
     * Similar to {@link EventsSearchService#getAllEventPagesWithEvent}, but uses a JOIN or JOIN-like approach.
     */
    List<Node> getAllEventPagesWithEvent2(Session session, String eventPath);

    /**
     * Returns a map where the key represents the path to the same event and the value is the number of event pages
     * (pages based on the event template ('/conf/epam-mentoring-2-2024/settings/wcm/templates/event-page')) where this event is used.
     * <p>
     * Notes: The implementation of this method is mostly for learning purposes and was created for practice.
     * The desired (similar) result can be achieved by combining two queries (calling the methods above).
     * The goal of the practice was to try to implement the same functionality via a single query (using techniques such as JOIN, or other mechanisms if JOIN is not supported).
     * As a result, these implementations have some limitations. For example, result does not include events that
     * are not used anywhere in the content (not configured in any EventInfo component or its descendants (like EventInfoWithImage)).
     * Also, some specific implementations have other limitations, for example, Query Builder implementation is limited in nesting
     * (how deep the component containing the event is). This is configurable in the corresponding implementation
     * (see more about: {@link com.my.core.impl.service.search.EventsSearchServiceQueryBuilder}).
     * </p>
     */
    Map<String, Integer> getAllEventPagesWithUsedEvents(Session session);

    default Map<String, Integer> groupByStringProperty(List<Node> result, Function<Node, String> getProperty) {
        return result.stream()
                .collect(Collectors.groupingBy(getProperty, Collectors.reducing(0, e -> 1, Integer::sum)));
    }
}
