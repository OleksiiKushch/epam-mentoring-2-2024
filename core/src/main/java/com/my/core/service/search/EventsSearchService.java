package com.my.core.service.search;

import com.day.cq.wcm.foundation.model.Page;
import com.my.core.model.Event;
import com.my.core.model.EventInfo;

import java.util.List;

public interface EventsSearchService {

    List<EventInfo> getAllUnconfiguredEventInfoComponents();
    List<Event> getAllCompletedEvents();
    List<Event> getAllOngoingEvents();
    List<Event> getAllUpcomingEvents();
    List<Page> getAllActivatedEventPages();
    List<Page> getAllDeactivatedEventPages();
    List<Page> geAllNeverActivatedEventPages();
    List<Page> getAllEventPagesWithEvent(Event event);
}
