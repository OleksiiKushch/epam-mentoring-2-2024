package com.my.core.impl.service.search;

import com.adobe.aemds.guide.utils.JcrResourceConstants;
import com.day.cq.replication.ReplicationActionType;
import com.day.cq.replication.ReplicationStatus;
import com.my.core.impl.constants.EventsConstants;
import com.my.core.impl.constants.GeneralConstants;
import com.my.core.impl.utils.ServiceUtils;
import com.my.core.service.search.EventsSearchService;
import com.my.core.service.search.SearchStrategy;
import org.apache.jackrabbit.JcrConstants;
import org.osgi.service.component.annotations.Component;

import javax.jcr.Node;
import javax.jcr.NodeIterator;
import javax.jcr.Session;
import javax.jcr.query.Query;
import javax.jcr.query.QueryResult;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Component (service = EventsSearchService.class, immediate = true)
public class EventsSearchServiceQueryManagerXPath extends EventsSearchServiceQueryManager {

    @Override
    public SearchStrategy getSearchStrategy() {
        return SearchStrategy.QUERY_MANAGER_XPATH;
    }

    @Override
    public List<Node> getAllUnconfiguredEventInfoComponents(Session session) {
        String queryString = "(/jcr:root" + GeneralConstants.CONTENT_ROOT_PATH + "//*" +
                    "[(@" + JcrResourceConstants.SLING_RESOURCE_TYPE_PROPERTY + " = '" + EventsConstants.EVENT_INFO_RESOURCE_TYPE + "' or " +
                        "@" + JcrResourceConstants.SLING_RESOURCE_TYPE_PROPERTY + " = '" + EventsConstants.EVENT_INFO_WITH_IMAGE_RESOURCE_TYPE + "') and " +
                        "not(@" + EventsConstants.EVENT_PROPERTY + ")] | " +
                "/jcr:root/conf//*" +
                    "[(@" + JcrResourceConstants.SLING_RESOURCE_TYPE_PROPERTY + " = '" + EventsConstants.EVENT_INFO_RESOURCE_TYPE + "' or " +
                        "@" + JcrResourceConstants.SLING_RESOURCE_TYPE_PROPERTY + " = '" + EventsConstants.EVENT_INFO_WITH_IMAGE_RESOURCE_TYPE + "') and " +
                        "not(@" + EventsConstants.EVENT_PROPERTY + ")])";

        Query query = createQuery(getQueryManager(session), queryString);

        QueryResult queryResult = executeQuery(query);

        return prepareResult(queryResult);
    }

    /**
     * <pre><code>
     * (
     *   /jcr:root/content/epam-mentoring-2-2024//element(*, epm:event)
     *   [
     *   ((@endDate < xs:dateTime('2025-04-17T00:07:15.000+03:00')))
     *   ]
     * |
     *   /jcr:root/etc/epam-mentoring-2-2024/events//element(*, epm:event)
     *   [
     *   ((@endDate < xs:dateTime('2025-04-17T00:07:15.000+03:00')))
     *   ]
     *   order by @name
     * )
     * </code></pre>
     */
    @Override
    public List<Node> getAllCompletedEvents(Session session) {
        String now = LocalDateTime.now().format(DATE_TIME_FORMATTER);
        String queryString = "(/jcr:root" + EventsConstants.SITE_CONTENT_ROOT_PATH + "//*" +
                "[@" + JcrConstants.JCR_PRIMARYTYPE +  "='" + EventsConstants.EPM_EVENT + "' and " +
                    "@" + EventsConstants.END_DATE_PROPERTY + " <= '" + now + "'] | " +
                "/jcr:root" + EventsConstants.SITE_ETC_EVENTS_ROOT_PATH + "//*" +
                "[@" + JcrConstants.JCR_PRIMARYTYPE + "='" + EventsConstants.EPM_EVENT + "' and " +
                    "@" + EventsConstants.END_DATE_PROPERTY + " <= '" + now + "'] " +
                "order by @" + EventsConstants.NAME_PROPERTY + ")";

        Query query = createQuery(getQueryManager(session), queryString);

        QueryResult queryResult = executeQuery(query);

        return prepareResult(queryResult);
    }

    @Override
    public List<Node> getAllOngoingEvents(Session session) {
        String now = LocalDateTime.now().format(DATE_TIME_FORMATTER);
        String queryString = "(/jcr:root" + EventsConstants.SITE_CONTENT_ROOT_PATH + "//*" +
                "[@" + JcrConstants.JCR_PRIMARYTYPE + "='" + EventsConstants.EPM_EVENT + "' and " +
                    "@" + EventsConstants.END_DATE_PROPERTY + " >= '" + now + "' and " +
                    "@" + EventsConstants.START_DATE_PROPERTY + " <= '" + now + "'] | " +
                "/jcr:root" + EventsConstants.SITE_ETC_EVENTS_ROOT_PATH + "//*" +
                "[@" + JcrConstants.JCR_PRIMARYTYPE + "='" + EventsConstants.EPM_EVENT + "' and " +
                    "@" + EventsConstants.END_DATE_PROPERTY + " >= '" + now + "' and " +
                    "@" + EventsConstants.START_DATE_PROPERTY + " <= '" + now + "']" +
                "order by @" + EventsConstants.NAME_PROPERTY + ")";

        Query query = createQuery(getQueryManager(session), queryString);

        QueryResult queryResult = executeQuery(query);

        return prepareResult(queryResult);
    }

    @Override
    public List<Node> getAllUpcomingEvents(Session session) {
        String now = LocalDateTime.now().format(DATE_TIME_FORMATTER);
        String queryString = "(/jcr:root" + EventsConstants.SITE_CONTENT_ROOT_PATH + "//*" +
                "[@" + JcrConstants.JCR_PRIMARYTYPE + "='" + EventsConstants.EPM_EVENT + "' and " +
                    "@" + EventsConstants.START_DATE_PROPERTY + " >= '" + now + "'] | " +
                "/jcr:root" + EventsConstants.SITE_ETC_EVENTS_ROOT_PATH + "//*" +
                "[@" + JcrConstants.JCR_PRIMARYTYPE + "='" + EventsConstants.EPM_EVENT + "' and " +
                    "@" + EventsConstants.START_DATE_PROPERTY + " >= '" + now + "']" +
                "order by @" + EventsConstants.NAME_PROPERTY + ")";

        Query query = createQuery(getQueryManager(session), queryString);

        QueryResult queryResult = executeQuery(query);

        return prepareResult(queryResult);
    }

    @Override
    public List<Node> getAllActivatedEventPages(Session session) {
        String queryString = "/jcr:root" + GeneralConstants.CONTENT_ROOT_PATH + "//*" +
                "[(@" + JcrConstants.JCR_PRIMARYTYPE + "='" + JcrResourceConstants.CQ_PAGE_CONTENT + "') and " +
                    "(@" + JcrResourceConstants.NT_TEMPLATE + "='" + EventsConstants.EVENT_PAGE_TEMPLATE_PATH + "') and " +
                    "(@" + ReplicationStatus.NODE_PROPERTY_LAST_REPLICATION_ACTION + "='" + ReplicationActionType.ACTIVATE.getName() + "')]";

        Query query = createQuery(getQueryManager(session), queryString);

        QueryResult queryResult = executeQuery(query);

        return prepareResult(queryResult);
    }

    @Override
    public List<Node> getAllDeactivatedEventPages(Session session) {
        String queryString = "/jcr:root" + GeneralConstants.CONTENT_ROOT_PATH + "//*" +
                "[(@" + JcrConstants.JCR_PRIMARYTYPE + "='" + JcrResourceConstants.CQ_PAGE_CONTENT + "') and " +
                    "(@" + JcrResourceConstants.NT_TEMPLATE + "='" + EventsConstants.EVENT_PAGE_TEMPLATE_PATH + "') and " +
                    "(@" + ReplicationStatus.NODE_PROPERTY_LAST_REPLICATION_ACTION + "='" + ReplicationActionType.DEACTIVATE.getName() + "')]";

        Query query = createQuery(getQueryManager(session), queryString);

        QueryResult queryResult = executeQuery(query);

        return prepareResult(queryResult);
    }

    @Override
    public List<Node> getAllNeverActivatedEventPages(Session session) {
        String queryString = "/jcr:root" + GeneralConstants.CONTENT_ROOT_PATH + "//*" +
                "[(@" + JcrConstants.JCR_PRIMARYTYPE + "='" + JcrResourceConstants.CQ_PAGE_CONTENT + "') and " +
                    "(@" + JcrResourceConstants.NT_TEMPLATE + "='" + EventsConstants.EVENT_PAGE_TEMPLATE_PATH + "') and " +
                    "not(@" + ReplicationStatus.NODE_PROPERTY_LAST_REPLICATION_ACTION + ")]";

        Query query = createQuery(getQueryManager(session), queryString);

        QueryResult queryResult = executeQuery(query);

        return prepareResult(queryResult);
    }

    @Override
    public List<Node> getAllEventPages(Session session) {
        String queryString = "/jcr:root" + GeneralConstants.CONTENT_ROOT_PATH + "//*" +
                "[(@" + JcrConstants.JCR_PRIMARYTYPE + "='" + JcrResourceConstants.CQ_PAGE_CONTENT + "') and " +
                    "(@" + JcrResourceConstants.NT_TEMPLATE + "='" + EventsConstants.EVENT_PAGE_TEMPLATE_PATH + "')]";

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

            String queryString = "/jcr:root" + eventPagePath + "//*" +
                    "[(@" + JcrResourceConstants.SLING_RESOURCE_TYPE_PROPERTY + "='" + EventsConstants.EVENT_INFO_RESOURCE_TYPE + "' or " +
                        "@" + JcrResourceConstants.SLING_RESOURCE_TYPE_PROPERTY + "='" + EventsConstants.EVENT_INFO_WITH_IMAGE_RESOURCE_TYPE + "') and " +
                        "@" + EventsConstants.EVENT_PROPERTY + "='" + eventPath + "']";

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
        throw new UnsupportedOperationException();
    }

    @Override
    public Map<String, Integer> getAllEventPagesWithUsedEvents(Session session) {
        String queryString = "/jcr:root" + GeneralConstants.CONTENT_ROOT_PATH + "//*" +
                "[(@" + JcrConstants.JCR_PRIMARYTYPE + "='" + JcrResourceConstants.CQ_PAGE_CONTENT + "') and " +
                "(@" + JcrResourceConstants.NT_TEMPLATE + "='" + EventsConstants.EVENT_PAGE_TEMPLATE_PATH + "')] " +
                    "//element(*, " + com.day.crx.JcrConstants.NT_UNSTRUCTURED + ") " +
                    "[(@" + JcrResourceConstants.SLING_RESOURCE_TYPE_PROPERTY + "='" + EventsConstants.EVENT_INFO_RESOURCE_TYPE + "' or " +
                        "@" + JcrResourceConstants.SLING_RESOURCE_TYPE_PROPERTY + "='" + EventsConstants.EVENT_INFO_WITH_IMAGE_RESOURCE_TYPE + "') and " +
                    "@" + EventsConstants.EVENT_PROPERTY + "] " +
                "order by @" + EventsConstants.EVENT_PROPERTY + " descending";   // Added just for fun (practice) (:

        Query query = createQuery(getQueryManager(session), queryString);

        QueryResult queryResult = executeQuery(query);

        return groupByStringProperty(prepareResult(queryResult), getEventPropertyFunction());
    }

    @Override
    protected QueryType getQueryType() {
        return QueryType.XPATH;
    }
}
