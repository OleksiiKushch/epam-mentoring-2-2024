package com.my.core.impl.service.search;

import com.day.cq.search.PredicateGroup;
import com.day.cq.search.Query;
import com.day.cq.search.QueryBuilder;
import com.day.cq.search.result.Hit;
import com.my.core.impl.constants.EventsConstants;
import com.my.core.service.search.EventsSearchService;
import com.my.core.service.search.SearchStrategy;
import org.osgi.framework.ServiceException;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.jcr.Node;
import javax.jcr.RepositoryException;
import javax.jcr.Session;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component (service = EventsSearchService.class, immediate = true)
public class EventsSearchServiceQueryBuilder implements EventsSearchService {

    private static final Logger LOGGER = LoggerFactory.getLogger(EventsSearchServiceQueryBuilder.class);

    @Reference
    private QueryBuilder builder;

    @Override
    public SearchStrategy getSearchStrategy() {
        return SearchStrategy.QUERY_BUILDER;
    }

    @Override
    public List<Node> getAllUnconfiguredEventInfoComponents(Session session) {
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

        Query query = getBuilder().createQuery(PredicateGroup.create(queryMap), session);

        return prepareResult(query);
    }

    @Override
    public List<Node> getAllCompletedEvents(Session session) {
        Map<String, String> queryMap = new HashMap<>();
        queryMap.put("group.p.or", "true");
        queryMap.put("group.1_path", "/content/epam-mentoring-2-2024");
        queryMap.put("group.2_path", "/etc/epam-mentoring-2-2024/events");
        queryMap.put("type", EventsConstants.EPM_EVENT);
        queryMap.put("daterange.property", EventsConstants.END_DATE_PROPERTY);
        queryMap.put("daterange.upperBound", LocalDateTime.now().toString());
        queryMap.put("p.limit", "-1");

        Query query = getBuilder().createQuery(PredicateGroup.create(queryMap), session);

        return prepareResult(query);
    }

    @Override
    public List<Node> getAllOngoingEvents(Session session) {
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

        Query query = getBuilder().createQuery(PredicateGroup.create(queryMap), session);

        return prepareResult(query);
    }

    @Override
    public List<Node> getAllUpcomingEvents(Session session) {
        Map<String, String> queryMap = new HashMap<>();
        queryMap.put("group.p.or", "true");
        queryMap.put("group.1_path", "/content/epam-mentoring-2-2024");
        queryMap.put("group.2_path", "/etc/epam-mentoring-2-2024/events");
        queryMap.put("type", EventsConstants.EPM_EVENT);
        queryMap.put("daterange.property", EventsConstants.START_DATE_PROPERTY);
        queryMap.put("daterange.lowerBound", LocalDateTime.now().toString());
        queryMap.put("p.limit", "-1");

        Query query = getBuilder().createQuery(PredicateGroup.create(queryMap), session);

        return prepareResult(query);
    }

    @Override
    public List<Node> getAllActivatedEventPages(Session session) {
        Map<String, String> queryMap = new HashMap<>();
        queryMap.put("path", "/content");
        queryMap.put("type", "cq:PageContent");
        queryMap.put("1_property", "cq:template");
        queryMap.put("1_property.value", "/conf/epam-mentoring-2-2024/settings/wcm/templates/event-page");
        queryMap.put("2_property", "cq:lastReplicationAction");
        queryMap.put("2_property.value", "Activate");
        queryMap.put("p.limit", "-1");

        Query query = getBuilder().createQuery(PredicateGroup.create(queryMap), session);

        return prepareResult(query);
    }

    @Override
    public List<Node> getAllDeactivatedEventPages(Session session) {
        Map<String, String> queryMap = new HashMap<>();
        queryMap.put("path", "/content");
        queryMap.put("type", "cq:PageContent");
        queryMap.put("1_property", "cq:template");
        queryMap.put("1_property.value", "/conf/epam-mentoring-2-2024/settings/wcm/templates/event-page");
        queryMap.put("2_property", "cq:lastReplicationAction");
        queryMap.put("2_property.value", "Deactivate");
        queryMap.put("p.limit", "-1");

        Query query = getBuilder().createQuery(PredicateGroup.create(queryMap), session);

        return prepareResult(query);
    }

    @Override
    public List<Node> getAllNeverActivatedEventPages(Session session) {
        Map<String, String> queryMap = new HashMap<>();
        queryMap.put("path", "/content");
        queryMap.put("type", "cq:PageContent");
        queryMap.put("1_property", "cq:template");
        queryMap.put("1_property.value", "/conf/epam-mentoring-2-2024/settings/wcm/templates/event-page");
        queryMap.put("2_property", "cq:lastReplicationAction");
        queryMap.put("2_property.operation", "not");
        queryMap.put("p.limit", "-1");

        Query query = getBuilder().createQuery(PredicateGroup.create(queryMap), session);

        return prepareResult(query);
    }

    @Override
    public List<Node> getAllEventPages(Session session) {
        Map<String, String> queryMap = new HashMap<>();
        queryMap.put("path", "/content");
        queryMap.put("type", "cq:PageContent");
        queryMap.put("1_property", "cq:template");
        queryMap.put("1_property.value", "/conf/epam-mentoring-2-2024/settings/wcm/templates/event-page");
        queryMap.put("p.limit", "-1");

        Query query = getBuilder().createQuery(PredicateGroup.create(queryMap), session);

        return prepareResult(query);
    }

    @Override
    public List<Node> getAllEventPagesWithEvent(Session session, String eventPath) {
        List<Node> eventPages = getAllEventPages(session);

        List<Node> result = new ArrayList<>();
        for (Node eventPage : eventPages) {
            String eventPagePath;
            try {
                eventPagePath = eventPage.getPath();
            } catch (RepositoryException exception) {
                LOGGER.error(exception.getMessage());
                throw new ServiceException(exception.getMessage());
            }
            Map<String, String> queryMap = new HashMap<>();
            queryMap.put("path", eventPagePath);
            queryMap.put("type", "nt:unstructured");
            queryMap.put("group.p.or", "true");
            queryMap.put("group.1_property", "sling:resourceType");
            queryMap.put("group.1_property.value", "epam-mentoring-2-2024/components/eventinfo");
            queryMap.put("group.2_property", "sling:resourceType");
            queryMap.put("group.2_property.value", "epam-mentoring-2-2024/components/eventinfowithimage");
            queryMap.put("property", "event");
            queryMap.put("property.value", eventPath);
            queryMap.put("p.limit", "-1");

            Query query = getBuilder().createQuery(PredicateGroup.create(queryMap), session);

            if (!query.getResult().getHits().isEmpty()) {
                result.add(eventPage);
            }
        }

        return result;
    }

    private List<Node> prepareResult(Query query) {
        List<Node> result = new ArrayList<>();
        for (Hit hit : query.getResult().getHits()) {
            try {
                result.add(hit.getNode());
            } catch(RepositoryException exception) {
                LOGGER.error(exception.getMessage());
                throw new ServiceException(exception.getMessage());
            }
        }
        return result;
    }

    public QueryBuilder getBuilder() {
        return builder;
    }
}
