package com.my.core.impl.service.search;

import com.my.core.impl.constants.EventsConstants;
import com.my.core.impl.constants.GeneralConstants;
import com.my.core.impl.utils.ServiceUtils;
import com.my.core.service.search.EventsSearchService;
import com.my.core.service.search.SearchStrategy;
import org.osgi.service.component.annotations.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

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

@Component (
        service = EventsSearchService.class,
        immediate = true,
        property = {
                EventsConstants.SEARCH_STRATEGY_PROPERTY + GeneralConstants.EQUALS + "QUERY_MANAGER_XPATH"
        })
public class EventsSearchServiceQueryManagerXPath extends EventsSearchServiceQueryManager {

    private static final Logger LOGGER = LoggerFactory.getLogger(EventsSearchServiceQueryManagerXPath.class);

    @Override
    public SearchStrategy getSearchStrategy() {
        return SearchStrategy.QUERY_MANAGER_XPATH;
    }

    @Override
    public List<Node> getAllUnconfiguredEventInfoComponents(Session session) {
        String queryString = "(/jcr:root/content//*" +
                    "[(@sling:resourceType = 'epam-mentoring-2-2024/components/eventinfo' or " +
                        "@sling:resourceType = 'epam-mentoring-2-2024/components/eventinfowithimage') and " +
                        "not(@event)] | " +
                "/jcr:root/conf//*" +
                    "[(@sling:resourceType = 'epam-mentoring-2-2024/components/eventinfo' or " +
                        "@sling:resourceType = 'epam-mentoring-2-2024/components/eventinfowithimage') and " +
                        "not(@event)])";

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
        String queryString = "(/jcr:root/content/epam-mentoring-2-2024//*" +
                "[@jcr:primaryType='" + EventsConstants.EPM_EVENT + "' and " +
                    "@endDate <= '" + now + "'] | " +
                "/jcr:root/etc/epam-mentoring-2-2024/events//*" +
                "[@jcr:primaryType='" + EventsConstants.EPM_EVENT + "' and " +
                    "@endDate <= '" + now + "'] " +
                "order by @name)";

        Query query = createQuery(getQueryManager(session), queryString);

        QueryResult queryResult = executeQuery(query);

        return prepareResult(queryResult);
    }

    @Override
    public List<Node> getAllOngoingEvents(Session session) {
        String now = LocalDateTime.now().format(DATE_TIME_FORMATTER);
        String queryString = "(/jcr:root/content/epam-mentoring-2-2024//*" +
                "[@jcr:primaryType='" + EventsConstants.EPM_EVENT + "' and " +
                    "@endDate >= '" + now + "' and " +
                    "@startDate <= '" + now + "'] | " +
                "/jcr:root/etc/epam-mentoring-2-2024/events//*" +
                "[@jcr:primaryType='" + EventsConstants.EPM_EVENT + "' and " +
                    "@endDate >= '" + now + "' and " +
                    "@startDate <= '" + now + "']" +
                "order by @name)";

        Query query = createQuery(getQueryManager(session), queryString);

        QueryResult queryResult = executeQuery(query);

        return prepareResult(queryResult);
    }

    @Override
    public List<Node> getAllUpcomingEvents(Session session) {
        String now = LocalDateTime.now().format(DATE_TIME_FORMATTER);
        String queryString = "(/jcr:root/content/epam-mentoring-2-2024//*" +
                "[@jcr:primaryType='" + EventsConstants.EPM_EVENT + "' and " +
                    "@startDate >= '" + now + "'] | " +
                "/jcr:root/etc/epam-mentoring-2-2024/events//*" +
                "[@jcr:primaryType='" + EventsConstants.EPM_EVENT + "' and " +
                    "@startDate >= '" + now + "']" +
                "order by @name)";

        Query query = createQuery(getQueryManager(session), queryString);

        QueryResult queryResult = executeQuery(query);

        return prepareResult(queryResult);
    }

    @Override
    public List<Node> getAllActivatedEventPages(Session session) {
        String queryString = "/jcr:root/content//*" +
                "[(@jcr:primaryType='cq:PageContent') and " +
                    "(@cq:template='/conf/epam-mentoring-2-2024/settings/wcm/templates/event-page') and " +
                    "(@cq:lastReplicationAction='Activate')]";

        Query query = createQuery(getQueryManager(session), queryString);

        QueryResult queryResult = executeQuery(query);

        return prepareResult(queryResult);
    }

    @Override
    public List<Node> getAllDeactivatedEventPages(Session session) {
        String queryString = "/jcr:root/content//*" +
                "[(@jcr:primaryType='cq:PageContent') and " +
                    "(@cq:template='/conf/epam-mentoring-2-2024/settings/wcm/templates/event-page') and " +
                    "(@cq:lastReplicationAction='Deactivate')]";

        Query query = createQuery(getQueryManager(session), queryString);

        QueryResult queryResult = executeQuery(query);

        return prepareResult(queryResult);
    }

    @Override
    public List<Node> getAllNeverActivatedEventPages(Session session) {
        String queryString = "/jcr:root/content//*" +
                "[(@jcr:primaryType='cq:PageContent') and " +
                "(@cq:template='/conf/epam-mentoring-2-2024/settings/wcm/templates/event-page') and " +
                "not(@cq:lastReplicationAction)]";

        Query query = createQuery(getQueryManager(session), queryString);

        QueryResult queryResult = executeQuery(query);

        return prepareResult(queryResult);
    }

    @Override
    public List<Node> getAllEventPages(Session session) {
        String queryString = "/jcr:root/content//*" +
                "[(@jcr:primaryType='cq:PageContent') and " +
                    "(@cq:template='/conf/epam-mentoring-2-2024/settings/wcm/templates/event-page')]";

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
                    "[(@sling:resourceType='epam-mentoring-2-2024/components/eventinfo' or " +
                        "@sling:resourceType='epam-mentoring-2-2024/components/eventinfowithimage') and " +
                        "@event='" + eventPath + "']";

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
        String queryString = "/jcr:root/content//*" +
                "[(@jcr:primaryType='cq:PageContent') and " +
                "(@cq:template='/conf/epam-mentoring-2-2024/settings/wcm/templates/event-page')] " +
                    "//element(*, nt:unstructured) " +
                    "[(@sling:resourceType='epam-mentoring-2-2024/components/eventinfo' or " +
                        "@sling:resourceType='epam-mentoring-2-2024/components/eventinfowithimage') and " +
                    "@event] " +
                "order by @event descending";

        Query query = createQuery(getQueryManager(session), queryString);

        QueryResult queryResult = executeQuery(query);

        return groupByStringProperty(prepareResult(queryResult), getEventPropertyFunction());
    }

    @Override
    protected QueryType getQueryType() {
        return QueryType.XPATH;
    }
}
