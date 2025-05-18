package com.my.core.impl.service.search;

import com.my.core.impl.constants.EventsConstants;
import com.my.core.impl.utils.ServiceUtils;
import com.my.core.service.search.EventsSearchService;
import org.osgi.framework.ServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.jcr.Node;
import javax.jcr.NodeIterator;
import javax.jcr.RepositoryException;
import javax.jcr.Session;
import javax.jcr.query.Query;
import javax.jcr.query.QueryManager;
import javax.jcr.query.QueryResult;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public abstract class EventsSearchServiceQueryManager implements EventsSearchService {

    private static final Logger LOGGER = LoggerFactory.getLogger(EventsSearchServiceQueryManager.class);

    private static final String DATE_TIME_FORMAT = "yyyy-MM-dd'T'HH:mm:ss.SSS";

    protected static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern(DATE_TIME_FORMAT);

    protected abstract QueryType getQueryType();

    protected QueryManager getQueryManager(Session session) {
        try {
            return session.getWorkspace().getQueryManager();
        } catch (RepositoryException exception) {
            LOGGER.error(exception.getMessage());
            throw new ServiceException(exception.getMessage());
        }
    }

    protected Query createQuery(QueryManager queryManager, String query) {
        Query result;
        try {
            result = queryManager.createQuery(query, getQueryType().getTitle());
        } catch (RepositoryException exception) {
            LOGGER.error(exception.getMessage());
            throw new ServiceException(exception.getMessage());
        }
        return result;
    }

    protected QueryResult executeQuery(Query query) {
        QueryResult result;
        try {
            result = query.execute();
        } catch (RepositoryException exception) {
            LOGGER.error(exception.getMessage());
            throw new ServiceException(exception.getMessage());
        }
        return result;
    }

    protected List<Node> prepareResult(QueryResult queryResult) {
        NodeIterator nodeIterator = getResultNodeIterator(queryResult);

        List<Node> result = new ArrayList<>();

        if (Objects.isNull(nodeIterator))
            return result;

        while (nodeIterator.hasNext()) {
            result.add(nodeIterator.nextNode());
        }

        return result;
    }

    protected Map<String, Integer> prepareResultWithGroupByNodePath(QueryResult queryResult) {
        NodeIterator nodeIterator = getResultNodeIterator(queryResult);

        Map<String, Integer> result = new HashMap<>();

        if (Objects.isNull(nodeIterator))
            return result;

        while (nodeIterator.hasNext()) {
            String eventPath = ServiceUtils.getNodeStringProperty(nodeIterator.nextNode(), EventsConstants.EVENT_PROPERTY);
            result.put(eventPath, result.getOrDefault(eventPath, 0) + 1);
        }

        return result;
    }

    protected Map<String, Integer> groupByNodePath(List<Node> result) {
        return result.stream()
                .collect(Collectors.groupingBy(
                        node -> ServiceUtils.getNodeStringProperty(node, EventsConstants.EVENT_PROPERTY),
                        Collectors.reducing(0, e -> 1, Integer::sum)));
    }

    protected NodeIterator getResultNodeIterator(QueryResult queryResult) {
        try {
            return queryResult.getNodes();  // TODO: Check if the returned NodeIterator can be null. If yes, remove the nonNull check below.
        } catch (RepositoryException exception) {
            LOGGER.error(exception.getMessage());
            throw new ServiceException(exception.getMessage());
        }
    }

    protected enum QueryType {

        SQL2(Query.JCR_SQL2),
        XPATH(Query.XPATH);

        private final String title;

        QueryType(String title) {
            this.title = title;
        }

        public String getTitle() {
            return title;
        }
    }
}
