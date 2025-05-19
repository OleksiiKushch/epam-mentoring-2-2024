package com.my.core.impl.service.search;

import javax.jcr.Node;
import javax.jcr.NodeIterator;
import javax.jcr.query.Query;
import com.my.core.impl.constants.EventsConstants;
import com.my.core.impl.constants.GeneralConstants;
import com.my.core.impl.utils.ServiceUtils;
import com.my.core.service.search.EventsSearchService;
import com.my.core.service.search.SearchStrategy;
import org.osgi.service.component.annotations.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.jcr.Session;
import javax.jcr.query.QueryResult;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Component (
        service = EventsSearchService.class,
        immediate = true,
        property = {
                EventsConstants.SEARCH_STRATEGY_PROPERTY + GeneralConstants.EQUALS + "QUERY_MANAGER_SQL2"
        })
public class EventsSearchServiceQueryManagerSQL2 extends EventsSearchServiceQueryManager {

    private static final Logger LOGGER = LoggerFactory.getLogger(EventsSearchServiceQueryManagerSQL2.class);

    @Override
    public SearchStrategy getSearchStrategy() {
        return SearchStrategy.QUERY_MANAGER_SQL2;
    }

    @Override
    public List<Node> getAllUnconfiguredEventInfoComponents(Session session) {
        String queryString = "SELECT * FROM [nt:unstructured] AS node " +
                "WHERE (ISDESCENDANTNODE(node, '/content') OR ISDESCENDANTNODE(node, '/conf')) AND (" +
                "node.[sling:resourceType] = 'epam-mentoring-2-2024/components/eventinfo' OR " +
                "node.[sling:resourceType] = 'epam-mentoring-2-2024/components/eventinfowithimage') AND " +
                "node.[event] IS NULL";

        Query query = createQuery(getQueryManager(session), queryString);

        QueryResult queryResult = executeQuery(query);

        return prepareResult(queryResult);
    }

    @Override
    public List<Node> getAllCompletedEvents(Session session) {
        String queryString = "SELECT * FROM [" + EventsConstants.EPM_EVENT + "] AS node " +
                "WHERE (ISDESCENDANTNODE(node, '/content/epam-mentoring-2-2024') OR " +
                "ISDESCENDANTNODE(node, '/etc/epam-mentoring-2-2024/events')) AND " +
                "node.[" + EventsConstants.END_DATE_PROPERTY + "] <= CAST('" + LocalDateTime.now().format(DATE_TIME_FORMATTER) + "' AS DATE) " +
                "ORDER BY node.[" + EventsConstants.NAME_PROPERTY + "]";

        Query query = createQuery(getQueryManager(session), queryString);

        QueryResult queryResult = executeQuery(query);

        return prepareResult(queryResult);
    }

    @Override
    public List<Node> getAllOngoingEvents(Session session) {
        String currentDateTimeStr = LocalDateTime.now().format(DATE_TIME_FORMATTER);
        String queryString = "SELECT * FROM [" + EventsConstants.EPM_EVENT + "] AS node " +
                "WHERE (ISDESCENDANTNODE(node, '/content/epam-mentoring-2-2024') OR " +
                "ISDESCENDANTNODE(node, '/etc/epam-mentoring-2-2024/events')) AND " +
                "node.[" + EventsConstants.END_DATE_PROPERTY + "] >= CAST('" + currentDateTimeStr + "' AS DATE) AND " +
                "node.[" + EventsConstants.START_DATE_PROPERTY + "] <= CAST('" + currentDateTimeStr + "' AS DATE) " +
                "ORDER BY node.[" + EventsConstants.NAME_PROPERTY + "]";

        Query query = createQuery(getQueryManager(session), queryString);

        QueryResult queryResult = executeQuery(query);

        return prepareResult(queryResult);
    }

    @Override
    public List<Node> getAllUpcomingEvents(Session session) {
        String queryString = "SELECT * FROM [" + EventsConstants.EPM_EVENT + "] AS node " +
                "WHERE (ISDESCENDANTNODE(node, '/content/epam-mentoring-2-2024') OR " +
                "ISDESCENDANTNODE(node, '/etc/epam-mentoring-2-2024/events')) AND " +
                "node.[" + EventsConstants.START_DATE_PROPERTY + "] >= CAST('" + LocalDateTime.now().format(DATE_TIME_FORMATTER) + "' AS DATE) " +
                "ORDER BY node.[" + EventsConstants.NAME_PROPERTY + "]";

        Query query = createQuery(getQueryManager(session), queryString);

        QueryResult queryResult = executeQuery(query);

        return prepareResult(queryResult);
    }

    @Override
    public List<Node> getAllActivatedEventPages(Session session) {
        String queryString = "SELECT * FROM [cq:PageContent] AS node " +
                "WHERE ISDESCENDANTNODE(node, '/content') AND " +
                "node.[cq:template] = '/conf/epam-mentoring-2-2024/settings/wcm/templates/event-page' AND " +
                "node.[cq:lastReplicationAction] = 'Activate'";

        Query query = createQuery(getQueryManager(session), queryString);

        QueryResult queryResult = executeQuery(query);

        return prepareResult(queryResult);
    }

    @Override
    public List<Node> getAllDeactivatedEventPages(Session session) {
        String queryString = "SELECT * FROM [cq:PageContent] AS node " +
                "WHERE ISDESCENDANTNODE(node, '/content') AND " +
                "node.[cq:template] = '/conf/epam-mentoring-2-2024/settings/wcm/templates/event-page' AND " +
                "node.[cq:lastReplicationAction] = 'Deactivate'";

        Query query = createQuery(getQueryManager(session), queryString);

        QueryResult queryResult = executeQuery(query);

        return prepareResult(queryResult);
    }

    @Override
    public List<Node> getAllNeverActivatedEventPages(Session session) {
        String queryString = "SELECT * FROM [cq:PageContent] AS node " +
                "WHERE ISDESCENDANTNODE(node, '/content') AND " +
                "node.[cq:template] = '/conf/epam-mentoring-2-2024/settings/wcm/templates/event-page' AND " +
                "node.[cq:lastReplicationAction] IS NULL";

        Query query = createQuery(getQueryManager(session), queryString);

        QueryResult queryResult = executeQuery(query);

        return prepareResult(queryResult);
    }

    @Override
    public List<Node> getAllEventPages(Session session) {
        String queryString = "SELECT * FROM [cq:PageContent] AS node " +
                "WHERE ISDESCENDANTNODE(node, '/content') AND " +
                "node.[cq:template] = '/conf/epam-mentoring-2-2024/settings/wcm/templates/event-page'";

        Query query = createQuery(getQueryManager(session), queryString);

        QueryResult queryResult = executeQuery(query);

        return prepareResult(queryResult);
    }

    @Override
    public List<Node> getAllEventPagesWithEvent(Session session, String eventPath) {
        List<Node> eventPages = getAllEventPages(session);

        List<Node> result = new ArrayList<>();
        for (Node eventPage : eventPages) {
            String eventPagePath = ServiceUtils.getNodePath(eventPage);

            String queryString = "SELECT * FROM [nt:unstructured] AS component " +
                    "WHERE ISDESCENDANTNODE(component, '" + eventPagePath + "') " +
                    "AND (component.[sling:resourceType] = 'epam-mentoring-2-2024/components/eventinfo' " +
                    "OR component.[sling:resourceType] = 'epam-mentoring-2-2024/components/eventinfowithimage') " +
                    "AND component.[event] = '" + eventPath + "'";

            Query query = createQuery(getQueryManager(session), queryString);

            QueryResult queryResult = executeQuery(query);

            NodeIterator resultIterator = getResultNodeIterator(queryResult);

            if (Objects.nonNull(resultIterator) && resultIterator.hasNext()) {
                result.add(eventPage);
            }
        }

        return result;
    }

    @Override
    public Map<String, Integer> getAllEventPagesWithUsedEvents(Session session) {
        String queryString = "SELECT childnode.* FROM [cq:PageContent] AS page " +
                "INNER JOIN [nt:unstructured] AS childnode " +
                "ON ISDESCENDANTNODE(childnode, page) " +
                "WHERE ISDESCENDANTNODE(page, '/content') " +
                    "AND page.[cq:template] = '/conf/epam-mentoring-2-2024/settings/wcm/templates/event-page' " +
                    "AND childnode.[sling:resourceType] IN('epam-mentoring-2-2024/components/eventinfo', 'epam-mentoring-2-2024/components/eventinfowithimage') " +
                    "AND childnode.[event] IS NOT NULL " +
                "ORDER BY childnode.[event] DESC";

        Query query = createQuery(getQueryManager(session), queryString);

        QueryResult queryResult = executeQuery(query);

        return groupByStringProperty(prepareResult(queryResult), getEventPropertyFunction());
    }

    @Override
    protected QueryType getQueryType() {
        return QueryType.SQL2;
    }
}
