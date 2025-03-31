package com.my.core.impl.service.search;

import com.day.cq.search.PredicateGroup;
import com.day.cq.search.Query;
import com.day.cq.search.QueryBuilder;
import com.day.cq.wcm.foundation.model.Page;
import com.my.core.impl.constants.EventsConstants;
import com.my.core.model.Event;
import com.my.core.model.EventInfo;
import com.my.core.service.search.EventsSearchService;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

import javax.jcr.Session;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component (service = EventsSearchService.class, immediate = true)
public class EventsSearchServiceQueryBuilder implements EventsSearchService {

    @Reference
    private QueryBuilder builder;

    // TODO: Write about that same components can be configured (with selected `event` property) but not selected in component,
    //  due to selected event is completed and not current.
    @Override
    public List<EventInfo> getAllUnconfiguredEventInfoComponents() {
        Map<String, String> queryMap = new HashMap<>();
        queryMap.put("path", "/content");
        queryMap.put("group.p.or", "true");
        queryMap.put("group.1_property", "sling:resourceType");
        queryMap.put("group.1_property.value", "epam-mentoring-2-2024/components/eventinfo");
        queryMap.put("group.2_property", "sling:resourceType");
        queryMap.put("group.2_property.value", "epam-mentoring-2-2024/components/eventinfowithimage");
        queryMap.put("property", "event");
        queryMap.put("property.operation", "not");
        queryMap.put("p.limit", "-1");

        // Query query = getBuilder().createQuery(PredicateGroup.create(queryMap), session);

        return Collections.emptyList();
    }

    @Override
    public List<Event> getAllCompletedEvents() {
        Map<String, String> queryMap = new HashMap<>();
        queryMap.put("group.p.or", "true");
        queryMap.put("group.1_path", "/content/epam-mentoring-2-2024");
        queryMap.put("group.2_path", "/etc/epam-mentoring-2-2024/events");
        queryMap.put("type", EventsConstants.EPM_EVENT);
        queryMap.put("daterange.property", EventsConstants.END_DATE_PROPERTY);
        queryMap.put("daterange.upperBound", LocalDateTime.now().toString());
        queryMap.put("p.limit", "-1");

        // Query query = getBuilder().createQuery(PredicateGroup.create(queryMap), session);

        return Collections.emptyList();
    }

    @Override
    public List<Event> getAllOngoingEvents() {
        String currentDateTimeStr = LocalDateTime.now().toString();
        Map<String, String> queryMap = new HashMap<>();
        queryMap.put("group.p.or", "true");
        queryMap.put("group.1_path", "/content/epam-mentoring-2-2024");
        queryMap.put("group.2_path", "/etc/epam-mentoring-2-2024/events");
        queryMap.put("type", EventsConstants.EPM_EVENT);
        queryMap.put("1_daterange.property", EventsConstants.END_DATE_PROPERTY);
        queryMap.put("1_daterange.lowerBound", currentDateTimeStr);
        queryMap.put("1_daterange.lowerOperation", ">=");
        queryMap.put("2_daterange.property", EventsConstants.START_DATE_PROPERTY);
        queryMap.put("2_daterange.upperBound", currentDateTimeStr);
        queryMap.put("p.limit", "-1");

        // Query query = getBuilder().createQuery(PredicateGroup.create(queryMap), session);

        return Collections.emptyList();
    }

    @Override
    public List<Event> getAllUpcomingEvents() {
        Map<String, String> queryMap = new HashMap<>();
        queryMap.put("group.p.or", "true");
        queryMap.put("group.1_path", "/content/epam-mentoring-2-2024");
        queryMap.put("group.2_path", "/etc/epam-mentoring-2-2024/events");
        queryMap.put("type", EventsConstants.EPM_EVENT);
        queryMap.put("daterange.property", EventsConstants.START_DATE_PROPERTY);
        queryMap.put("daterange.lowerBound", LocalDateTime.now().toString());
        queryMap.put("p.limit", "-1");

        // Query query = getBuilder().createQuery(PredicateGroup.create(queryMap), session);

        return Collections.emptyList();
    }

    @Override
    public List<Page> getAllActivatedEventPages() {
        Map<String, String> queryMap = new HashMap<>();
        queryMap.put("path", "/content");
        queryMap.put("type", "cq:PageContent");
        queryMap.put("1_property", "cq:template");
        queryMap.put("1_property.value", "/conf/epam-mentoring-2-2024/settings/wcm/templates/event-page");
        queryMap.put("2_property", "cq:lastReplicationAction");
        queryMap.put("2_property.value", "Activate");
        queryMap.put("p.limit", "-1");

        // Query query = getBuilder().createQuery(PredicateGroup.create(queryMap), session);

        return Collections.emptyList();
    }

    @Override
    public List<Page> getAllDeactivatedEventPages() {
        Map<String, String> queryMap = new HashMap<>();
        queryMap.put("path", "/content");
        queryMap.put("type", "cq:PageContent");
        queryMap.put("1_property", "cq:template");
        queryMap.put("1_property.value", "/conf/epam-mentoring-2-2024/settings/wcm/templates/event-page");
        queryMap.put("2_property", "cq:lastReplicationAction");
        queryMap.put("2_property.value", "Deactivate");
        queryMap.put("p.limit", "-1");

        // Query query = getBuilder().createQuery(PredicateGroup.create(queryMap), session);

        return Collections.emptyList();
    }

    @Override
    public List<Page> geAllNeverActivatedEventPages() {
        Map<String, String> queryMap = new HashMap<>();
        queryMap.put("path", "/content");
        queryMap.put("type", "cq:PageContent");
        queryMap.put("1_property", "cq:template");
        queryMap.put("1_property.value", "/conf/epam-mentoring-2-2024/settings/wcm/templates/event-page");
        queryMap.put("2_property", "cq:lastReplicationAction");
        queryMap.put("2_property.operation", "not");
        queryMap.put("p.limit", "-1");

        // Query query = getBuilder().createQuery(PredicateGroup.create(queryMap), session);

        return Collections.emptyList();
    }

    @Override
    public List<Page> getAllEventPagesWithEvent(Event event) {
        return Collections.emptyList();
    }

    public QueryBuilder getBuilder() {
        return builder;
    }
}
