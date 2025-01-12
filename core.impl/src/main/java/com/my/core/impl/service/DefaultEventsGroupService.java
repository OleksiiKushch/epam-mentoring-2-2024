package com.my.core.impl.service;

import com.day.cq.search.PredicateGroup;
import com.day.cq.search.Query;
import com.day.cq.search.QueryBuilder;
import com.day.cq.search.result.SearchResult;
import com.my.core.impl.constants.EventsConstants;
import com.my.core.impl.constants.GeneralConstants;
import com.my.core.model.EventsGroup;
import com.my.core.service.EventsGroupService;
import org.apache.jackrabbit.JcrConstants;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.osgi.service.component.annotations.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.jcr.Session;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Component (service = EventsGroupService.class, immediate = true)
public class DefaultEventsGroupService implements EventsGroupService {

    private static final Logger LOGGER = LoggerFactory.getLogger(DefaultEventsGroupService.class);

    private static final String QUERY_BUILDER_IS_UNAVAILABLE_ERROR_LOG_MESSAGE = "QueryBuilder is unavailable.";

    @Override
    public List<EventsGroup> findAllEventsGroupComponents(ResourceResolver resourceResolver) {
        QueryBuilder queryBuilder = resourceResolver.adaptTo(QueryBuilder.class);

        if (Objects.nonNull(queryBuilder)) {
            Map<String, String> params = new HashMap<>();
            params.put(GeneralConstants.QueryBuilder.P_LIMIT_PARAM, GeneralConstants.QueryBuilder.UNLIMITED);
            params.put(GeneralConstants.QueryBuilder.TYPE_PARAM, JcrConstants.NT_UNSTRUCTURED);
            params.put(GeneralConstants.QueryBuilder.PATH_PARAM, GeneralConstants.CONTENT_ROOT_PATH);
            params.put(GeneralConstants.QueryBuilder.PROPERTY_PARAM, GeneralConstants.SLING_RESOURCE_TYPE_PROPERTY);
            params.put(GeneralConstants.QueryBuilder.PROPERTY_VALUE_PARAM, EventsConstants.EVENTS_GROUP_SLING_RESOURCE_TYPE);

            Query query = queryBuilder.createQuery(PredicateGroup.create(params), resourceResolver.adaptTo(Session.class));
            SearchResult searchResult = query.getResult();

            Iterator<Resource> resources = searchResult.getResources();

            List<EventsGroup> result = new ArrayList<>();
            resources.forEachRemaining(resource -> {
                EventsGroup eventGroup = resource.adaptTo(EventsGroup.class);
                if (eventGroup != null) {
                    result.add(eventGroup);
                }
            });

            return result;
        } else {
            LOGGER.error(QUERY_BUILDER_IS_UNAVAILABLE_ERROR_LOG_MESSAGE);
            return Collections.emptyList();
        }
    }
}
