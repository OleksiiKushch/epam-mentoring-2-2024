package com.my.core.service.search;

import com.my.core.model.Event;

import javax.jcr.Node;
import javax.jcr.Session;
import java.util.List;

public interface EventsSearchService {

    // TODO: Write about that same components can be configured (with selected `event` property) but not selected in component,
    //  due to selected event is completed and not current.
    // TODO: Add some documentation.
    List<Node> getAllUnconfiguredEventInfoComponents(Session session);  // Maybe use List<Resource> as the return type.
    List<Node> getAllCompletedEvents(Session session);                  // Maybe use List<Event> as the return type.
    List<Node> getAllOngoingEvents(Session session);                    // Maybe use List<Event> as the return type.
    List<Node> getAllUpcomingEvents(Session session);                   // Maybe use List<Event> as the return type.
    List<Node> getAllActivatedEventPages(Session session);              // Maybe use List<Page> as the return type.
    List<Node> getAllDeactivatedEventPages(Session session);            // Maybe use List<Page> as the return type.
    List<Node> getAllNeverActivatedEventPages(Session session);          // Maybe use List<Page> as the return type.
    List<Node> getAllEventPages(Session session);
    List<Node> getAllEventPagesWithEvent(Session session, String eventPath); // Maybe use List<Page> as the return type.
}
