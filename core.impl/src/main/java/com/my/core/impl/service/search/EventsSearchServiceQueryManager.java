package com.my.core.impl.service.search;

import javax.jcr.Node;
import javax.jcr.NodeIterator;
import javax.jcr.query.Query;
import com.my.core.impl.constants.EventsConstants;
import com.my.core.service.search.EventsSearchService;
import org.osgi.framework.ServiceException;
import org.osgi.service.component.annotations.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.jcr.RepositoryException;
import javax.jcr.Session;
import javax.jcr.query.QueryManager;
import javax.jcr.query.QueryResult;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Component (service = EventsSearchService.class, immediate = true)
public class EventsSearchServiceQueryManager implements EventsSearchService {

    private static final Logger LOGGER = LoggerFactory.getLogger(EventsSearchServiceQueryManager.class);

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS");

    @Override
    public List<Node> getAllUnconfiguredEventInfoComponents(Session session) {
        String queryString = "SELECT * FROM [nt:unstructured] AS node " +
                "WHERE ISDESCENDANTNODE(node, '/content') AND (" +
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
                "node.[" + EventsConstants.END_DATE_PROPERTY + "] <= CAST('" + LocalDateTime.now().format(DATE_TIME_FORMATTER) + "' AS DATE)";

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
                "node.[" + EventsConstants.START_DATE_PROPERTY + "] <= CAST('" + currentDateTimeStr + "' AS DATE)";

        Query query = createQuery(getQueryManager(session), queryString);

        QueryResult queryResult = executeQuery(query);

        return prepareResult(queryResult);
    }

    @Override
    public List<Node> getAllUpcomingEvents(Session session) {
        String queryString = "SELECT * FROM [" + EventsConstants.EPM_EVENT + "] AS node " +
                "WHERE (ISDESCENDANTNODE(node, '/content/epam-mentoring-2-2024') OR " +
                "ISDESCENDANTNODE(node, '/etc/epam-mentoring-2-2024/events')) AND " +
                "node.[" + EventsConstants.START_DATE_PROPERTY + "] >= CAST('" + LocalDateTime.now().format(DATE_TIME_FORMATTER) + "' AS DATE)";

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
            String eventPagePath;
            try {
                eventPagePath = eventPage.getPath();
            } catch (RepositoryException exception) {
                LOGGER.error(exception.getMessage());
                throw new ServiceException(exception.getMessage());
            }

            String queryString = "SELECT * FROM [nt:unstructured] AS component " +
                    "WHERE ISDESCENDANTNODE(component, '" + eventPagePath + "') " +
                    "AND (component.[sling:resourceType] = 'epam-mentoring-2-2024/components/eventinfo' " +
                    "OR component.[sling:resourceType] = 'epam-mentoring-2-2024/components/eventinfowithimage') " +
                    "AND component.[event] = '" + eventPath + "'";

            Query query = createQuery(getQueryManager(session), queryString);

            QueryResult queryResult = executeQuery(query);

            NodeIterator resultIterator;
            try {
                resultIterator = queryResult.getNodes();
            } catch (RepositoryException exception) {
                LOGGER.error(exception.getMessage());
                throw new ServiceException(exception.getMessage());
            }

            if (resultIterator.hasNext()) {
                result.add(eventPage);
            }
        }

        return result;
    }

    private QueryManager getQueryManager(Session session) {
        try {
            return session.getWorkspace().getQueryManager();
        } catch (RepositoryException exception) {
            LOGGER.error(exception.getMessage());
            throw new ServiceException(exception.getMessage());
        }
    }

    private Query createQuery(QueryManager queryManager, String query) {
        Query result;
        try {
            result = queryManager.createQuery(query, Query.JCR_SQL2);
        } catch (RepositoryException exception) {
            LOGGER.error(exception.getMessage());
            throw new ServiceException(exception.getMessage());
        }
        return result;
    }

    private QueryResult executeQuery(Query query) {
        QueryResult result;
        try {
            result = query.execute();
        } catch (RepositoryException exception) {
            LOGGER.error(exception.getMessage());
            throw new ServiceException(exception.getMessage());
        }
        return result;
    }

    private List<Node> prepareResult(QueryResult queryResult) {
        List<Node> result = new ArrayList<>();
        NodeIterator nodeIterator;
        try {
            nodeIterator = queryResult.getNodes();  // TODO: Check if the returned NodeIterator can be null. If yes, remove the nonNull check below.
        } catch (RepositoryException exception) {
            LOGGER.error(exception.getMessage());
            throw new ServiceException(exception.getMessage());
        }

        while (Objects.nonNull(nodeIterator) && nodeIterator.hasNext()) {
            result.add(nodeIterator.nextNode());
        }

        return result;
    }
}
