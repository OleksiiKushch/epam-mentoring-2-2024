package com.my.core.impl.service.search;

import com.day.cq.wcm.foundation.model.Page;
import com.my.core.model.Event;
import com.my.core.model.EventInfo;
import com.my.core.service.search.EventsSearchService;
import org.osgi.service.component.annotations.Component;

import java.util.Collections;
import java.util.List;

@Component (service = EventsSearchService.class, immediate = true)
public class EventsSearchServiceQueryBuilder implements EventsSearchService {

    @Override
    public List<EventInfo> getAllUnconfiguredEventInfoComponents() {
        return Collections.emptyList();
    }

    @Override
    public List<Event> getAllCompletedEvents() {
        return Collections.emptyList();
    }

    @Override
    public List<Event> getAllOngoingEvents() {
        return Collections.emptyList();
    }

    @Override
    public List<Event> getAllUpcomingEvents() {
        return Collections.emptyList();
    }

    @Override
    public List<Page> getAllActivatedEventPages() {
        return Collections.emptyList();
    }

    @Override
    public List<Page> getAllDeactivatedEventPages() {
        return Collections.emptyList();
    }

    @Override
    public List<Page> geAllNeverActivatedEventPages() {
        return Collections.emptyList();
    }

    @Override
    public List<Page> getAllEventPagesWithEvent(Event event) {
        return Collections.emptyList();
    }
}
