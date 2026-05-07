package com.my.core.impl.service.search;

import javax.jcr.Node;
import javax.jcr.NodeIterator;
import javax.jcr.query.Query;

import com.adobe.aemds.guide.utils.JcrResourceConstants;
import com.day.cq.replication.ReplicationActionType;
import com.day.cq.replication.ReplicationStatus;
import com.day.crx.JcrConstants;
import com.my.core.impl.constants.EventsConstants;
import com.my.core.impl.constants.GeneralConstants;
import com.my.core.impl.utils.ServiceUtils;
import com.my.core.service.search.EventsSearchService;
import com.my.core.service.search.SearchStrategy;
import org.osgi.service.component.annotations.Component;

import javax.jcr.Session;
import javax.jcr.query.QueryResult;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Component (service = EventsSearchService.class, immediate = true)
public class EventsSearchServiceQueryManagerSQL2 extends EventsSearchServiceQueryManager {

    @Override
    public SearchStrategy getSearchStrategy() {
        return SearchStrategy.QUERY_MANAGER_SQL2;
    }

    @Override
    public List<Node> getAllUnconfiguredEventInfoComponents(Session session) {
        String queryString = "SELECT * FROM [" + JcrConstants.NT_UNSTRUCTURED + "] AS node " +
                "WHERE (ISDESCENDANTNODE(node, '" + GeneralConstants.CONTENT_ROOT_PATH + "') OR " +
                    "ISDESCENDANTNODE(node, '" + GeneralConstants.CONF_ROOT_PATH + "')) AND (" +
                "node.[" + JcrResourceConstants.SLING_RESOURCE_TYPE_PROPERTY + "] = '" + EventsConstants.EVENT_INFO_RESOURCE_TYPE + "' OR " +
                "node.[" + JcrResourceConstants.SLING_RESOURCE_TYPE_PROPERTY + "] = '" + EventsConstants.EVENT_INFO_WITH_IMAGE_RESOURCE_TYPE + "') AND " +
                "node.[" + EventsConstants.EVENT_PROPERTY + "] IS NULL";

        Query query = createQuery(getQueryManager(session), queryString);

        QueryResult queryResult = executeQuery(query);

        return prepareResult(queryResult);
    }

    @Override
    public List<Node> getAllCompletedEvents(Session session) {
        String queryString = "SELECT * FROM [" + EventsConstants.EPM_EVENT + "] AS node " +
                "WHERE (ISDESCENDANTNODE(node, '" + EventsConstants.SITE_CONTENT_ROOT_PATH + "') OR " +
                "ISDESCENDANTNODE(node, '" + EventsConstants.SITE_ETC_EVENTS_ROOT_PATH + "')) AND " +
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
                "WHERE (ISDESCENDANTNODE(node, '" + EventsConstants.SITE_CONTENT_ROOT_PATH + "') OR " +
                "ISDESCENDANTNODE(node, '" + EventsConstants.SITE_ETC_EVENTS_ROOT_PATH + "')) AND " +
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
                "WHERE (ISDESCENDANTNODE(node, '" + EventsConstants.SITE_CONTENT_ROOT_PATH + "') OR " +
                "ISDESCENDANTNODE(node, '" + EventsConstants.SITE_ETC_EVENTS_ROOT_PATH + "')) AND " +
                "node.[" + EventsConstants.START_DATE_PROPERTY + "] >= CAST('" + LocalDateTime.now().format(DATE_TIME_FORMATTER) + "' AS DATE) " +
                "ORDER BY node.[" + EventsConstants.NAME_PROPERTY + "]";

        Query query = createQuery(getQueryManager(session), queryString);

        QueryResult queryResult = executeQuery(query);

        return prepareResult(queryResult);
    }

    @Override
    public List<Node> getAllActivatedEventPages(Session session) {
        String queryString = "SELECT * FROM [" + JcrResourceConstants.CQ_PAGE_CONTENT + "] AS node " +
                "WHERE ISDESCENDANTNODE(node, '" + GeneralConstants.CONTENT_ROOT_PATH + "') AND " +
                "node.[" + JcrResourceConstants.NT_TEMPLATE + "] = '" + EventsConstants.EVENT_PAGE_TEMPLATE_PATH + "' AND " +
                "node.[" + ReplicationStatus.NODE_PROPERTY_LAST_REPLICATION_ACTION + "] = '" + ReplicationActionType.ACTIVATE.getName() + "'";

        Query query = createQuery(getQueryManager(session), queryString);

        QueryResult queryResult = executeQuery(query);

        return prepareResult(queryResult);
    }

    @Override
    public List<Node> getAllDeactivatedEventPages(Session session) {
        String queryString = "SELECT * FROM [" + JcrResourceConstants.CQ_PAGE_CONTENT + "] AS node " +
                "WHERE ISDESCENDANTNODE(node, '" + GeneralConstants.CONTENT_ROOT_PATH + "') AND " +
                "node.[" + JcrResourceConstants.NT_TEMPLATE + "] = '" + EventsConstants.EVENT_PAGE_TEMPLATE_PATH + "' AND " +
                "node.[" + ReplicationStatus.NODE_PROPERTY_LAST_REPLICATION_ACTION + "] = '" + ReplicationActionType.DEACTIVATE.getName() + "'";

        Query query = createQuery(getQueryManager(session), queryString);

        QueryResult queryResult = executeQuery(query);

        return prepareResult(queryResult);
    }

    @Override
    public List<Node> getAllNeverActivatedEventPages(Session session) {
        String queryString = "SELECT * FROM [" + JcrResourceConstants.CQ_PAGE_CONTENT + "] AS node " +
                "WHERE ISDESCENDANTNODE(node, '" + GeneralConstants.CONTENT_ROOT_PATH + "') AND " +
                "node.[" + JcrResourceConstants.NT_TEMPLATE + "] = '" + EventsConstants.EVENT_PAGE_TEMPLATE_PATH + "' AND " +
                "node.[" + ReplicationStatus.NODE_PROPERTY_LAST_REPLICATION_ACTION + "] IS NULL";

        Query query = createQuery(getQueryManager(session), queryString);

        QueryResult queryResult = executeQuery(query);

        return prepareResult(queryResult);
    }

    @Override
    public List<Node> getAllEventPages(Session session) {
        String queryString = "SELECT * FROM [" + JcrResourceConstants.CQ_PAGE_CONTENT + "] AS node " +
                "WHERE ISDESCENDANTNODE(node, '" + GeneralConstants.CONTENT_ROOT_PATH + "') AND " +
                "node.[" + JcrResourceConstants.NT_TEMPLATE + "] = '" + EventsConstants.EVENT_PAGE_TEMPLATE_PATH + "'";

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

            String queryString = "SELECT * FROM [" + JcrConstants.NT_UNSTRUCTURED + "] AS component " +
                    "WHERE ISDESCENDANTNODE(component, '" + eventPagePath + "') " +
                    "AND (component.[" + JcrResourceConstants.SLING_RESOURCE_TYPE_PROPERTY + "] = '" + EventsConstants.EVENT_INFO_RESOURCE_TYPE + "' " +
                    "OR component.[" + JcrResourceConstants.SLING_RESOURCE_TYPE_PROPERTY + "] = '" + EventsConstants.EVENT_INFO_WITH_IMAGE_RESOURCE_TYPE + "') " +
                    "AND component.[" + EventsConstants.EVENT_PROPERTY + "] = '" + eventPath + "'";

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
    public List<Node> getAllEventPagesWithEvent2(Session session, String eventPath) {
        String queryString = "SELECT page.* FROM [JcrResourceConstants.CQ_PAGE_CONTENT] AS page " +
                "INNER JOIN [" + JcrConstants.NT_UNSTRUCTURED + "] AS childnode " +
                "ON ISDESCENDANTNODE(childnode, page) " +
                "WHERE ISDESCENDANTNODE(page, '" + GeneralConstants.CONTENT_ROOT_PATH + "') " +
                    "AND page.[" + JcrResourceConstants.NT_TEMPLATE + "] = '" + EventsConstants.EVENT_PAGE_TEMPLATE_PATH + "' " +
                    "AND childnode.[" + JcrResourceConstants.SLING_RESOURCE_TYPE_PROPERTY + "] " +
                        "IN('" + EventsConstants.EVENT_INFO_RESOURCE_TYPE + "', '" + EventsConstants.EVENT_INFO_WITH_IMAGE_RESOURCE_TYPE + "') " +
                    "AND childnode.[event] = '" + eventPath + "'";

        Query query = createQuery(getQueryManager(session), queryString);

        QueryResult queryResult = executeQuery(query);

        return prepareResult(queryResult);
    }

    @Override
    public Map<String, Integer> getAllEventPagesWithUsedEvents(Session session) {
        String queryString = "SELECT childnode.* FROM [" + JcrResourceConstants.CQ_PAGE_CONTENT + "] AS page " +
                "INNER JOIN [" + JcrConstants.NT_UNSTRUCTURED + "] AS childnode " +
                "ON ISDESCENDANTNODE(childnode, page) " +
                "WHERE ISDESCENDANTNODE(page, '" + GeneralConstants.CONTENT_ROOT_PATH + "') " +
                    "AND page.[" + JcrResourceConstants.NT_TEMPLATE + "] = '" + EventsConstants.EVENT_PAGE_TEMPLATE_PATH + "' " +
                    "AND childnode.[" + JcrResourceConstants.SLING_RESOURCE_TYPE_PROPERTY + "] " +
                        "IN('" + EventsConstants.EVENT_INFO_RESOURCE_TYPE + "', '" + EventsConstants.EVENT_INFO_WITH_IMAGE_RESOURCE_TYPE + "') " +
                    "AND childnode.[" + EventsConstants.EVENT_PROPERTY + "] IS NOT NULL " +
                "ORDER BY childnode.[" + EventsConstants.EVENT_PROPERTY + "] DESC"; // Added just for fun (practice) (:

        Query query = createQuery(getQueryManager(session), queryString);

        QueryResult queryResult = executeQuery(query);

        return groupByStringProperty(prepareResult(queryResult), getEventPropertyFunction());
    }

    @Override
    protected QueryType getQueryType() {
        return QueryType.SQL2;
    }
}
