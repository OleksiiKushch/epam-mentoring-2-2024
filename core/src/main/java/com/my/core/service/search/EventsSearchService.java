package com.my.core.service.search;

import javax.jcr.Node;
import javax.jcr.Session;
import java.util.List;

public interface EventsSearchService {

    SearchStrategy getSearchStrategy();
    // TODO: Write about that same components can be configured (with selected `event` property) but not selected in component,
    //  due to selected event is completed and not current.
    // TODO: Add some documentation.
    List<Node> getAllUnconfiguredEventInfoComponents(Session session);  // Maybe use List<Resource> as the return type.
    // TODO: Add a parameter for the current date time (`now`).
    //  It is useful for creating a consistent report where the same date is used everywhere.
    //  If it is null, generate the current date time automatically.
    //  Maybe also add it to Report model.
    List<Node> getAllCompletedEvents(Session session);                  // Maybe use List<Event> as the return type.
    List<Node> getAllOngoingEvents(Session session);                    // Maybe use List<Event> as the return type.
    List<Node> getAllUpcomingEvents(Session session);                   // Maybe use List<Event> as the return type.
    List<Node> getAllActivatedEventPages(Session session);              // Maybe use List<Page> as the return type.
    List<Node> getAllDeactivatedEventPages(Session session);            // Maybe use List<Page> as the return type.
    List<Node> getAllNeverActivatedEventPages(Session session);          // Maybe use List<Page> as the return type.
    List<Node> getAllEventPages(Session session);
    List<Node> getAllEventPagesWithEvent(Session session, String eventPath); // Maybe use List<Page> as the return type.
}
