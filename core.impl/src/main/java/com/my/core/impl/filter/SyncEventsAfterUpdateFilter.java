package com.my.core.impl.filter;

import com.day.cq.search.PredicateGroup;
import com.day.cq.search.Query;
import com.day.cq.search.QueryBuilder;
import com.day.cq.search.result.SearchResult;
import com.my.core.impl.constants.EventsConstants;
import com.my.core.impl.constants.GeneralConstants;
import com.my.core.impl.utils.GeneralUtils;
import org.apache.jackrabbit.JcrConstants;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.resource.ModifiableValueMap;
import org.apache.sling.api.resource.PersistenceException;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.servlets.HttpConstants;
import org.apache.sling.api.wrappers.SlingHttpServletResponseWrapper;
import org.apache.sling.servlets.annotations.SlingServletFilter;
import org.apache.sling.servlets.annotations.SlingServletFilterScope;
import org.osgi.service.component.annotations.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.jcr.Session;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;

/**
 * A filter that handles requests for <b>updating</b> nodes (events) using the <i>Sling Default POST Servlet</i>.
 * <p>
 * It listens for requests on specific paths, applying a default value defined by the {@code pattern} filter property.
 * This default value can be dynamically modified through OSGi configuration.
 * </p>
 * @see     com.my.core.impl.config.EventsConfigurationImpl
 * @see     com.my.core.impl.filter.RedirectionAfterCreationEventFilter
 */
@Component (service = Filter.class)
@SlingServletFilter (
        scope = SlingServletFilterScope.REQUEST,
        pattern = EventsConstants.DEFAULT_EVENTS_ROOT_NODE_PATH + GeneralConstants.WILDCARD_ANY_SEGMENT,
        methods = HttpConstants.METHOD_POST
)
public class SyncEventsAfterUpdateFilter implements Filter {

    private static final Logger LOGGER = LoggerFactory.getLogger(SyncEventsAfterUpdateFilter.class);

    private static final String PARSING_DATE_ERROR_LOG_MESSAGE = "An error occurred while parsing the date: {}";
    private static final String BEGIN_UPDATE_LOG_MESSAGE =
            "Beginning the update (sync) of event data for all Events Group components containing the event: {}";
    private static final String UPDATE_EVENT_LOG_MESSAGE = "Updating event data at the following path: {}";
    private static final String CANNOT_ADAPT_TO_MODIFIABLE_VALUE_MAP_ERROR_LOG_MESSAGE =
            "Failed to adapt the resource to a ModifiableValueMap.";
    private static final String RESOURCES_NOT_FOUND_LOG_MESSAGE =
            "No Events Group components were found with the specified event for update (sync): {}";
    private static final String COMMITTED_SUCCESSFULLY_LOG_MESSAGE = "All changes have been committed successfully.";
    private static final String FAILED_TO_COMMIT_CHANGES_ERROR_LOG_MESSAGE = "An error occurred while committing changes: {}";
    private static final String QUERY_BUILDER_IS_UNAVAILABLE_ERROR_LOG_MESSAGE = "QueryBuilder is unavailable.";

    @Override
    public void init(FilterConfig filterConfig) {
    }

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws ServletException, IOException {
        SlingHttpServletRequest slingRequest = (SlingHttpServletRequest) servletRequest;
        SlingHttpServletResponse slingResponse = (SlingHttpServletResponse) servletResponse;

        SlingHttpServletResponseWrapper responseWrapper = new SlingHttpServletResponseWrapper(slingResponse) {
            @Override
            public void setStatus(int sc) {
                super.setStatus(sc);

                if (isUpdateRequest(slingRequest, sc)) {
                    updateEventDataInAllEventsGroupComponents(slingRequest);
                }
            }
            @Override
            public void sendRedirect(String location) throws IOException {
                super.sendRedirect(location);
                this.setStatus(HttpServletResponse.SC_FOUND);
            }
        };

        filterChain.doFilter(servletRequest, responseWrapper);
    }

    @Override
    public void destroy() {
    }

    private boolean isUpdateRequest(SlingHttpServletRequest slingRequest, int status) {
        // Update requests with the Sling Default POST Servlet don't have the `:operation` parameter.
        // It is guaranteed that this is not a `delete` operation with the Sling Default POST Servlet.
        if (Objects.isNull(slingRequest.getParameter(GeneralConstants.DefaultSlingPostServlet.OPERATION_PARAM))) {
            // It is also not a `create` operation because it returns a 201 status code, not a 200 (OK) status code like an `update` operation.
            if (status == HttpServletResponse.SC_OK) {
                return true;
            }

            // Request to update from old console (`/content/epam-mentoring-2-2024/epamevents/_jcr_content/<event_id>.html`).
            if (status == HttpServletResponse.SC_FOUND) {
                String redirectPath = slingRequest.getParameter(GeneralConstants.DefaultSlingPostServlet.REDIRECT_PARAM);
                if (Objects.nonNull(redirectPath)) {
                    // On the following page, it does not redirect to a different location and stays with the same resource.
                    return redirectPath.startsWith(slingRequest.getResource().getPath());
                }
                return false;
            }
        }
        return false;
    }

    private void updateEventDataInAllEventsGroupComponents(SlingHttpServletRequest slingRequest) {
        ResourceResolver resourceResolver = slingRequest.getResourceResolver();
        QueryBuilder queryBuilder = resourceResolver.adaptTo(QueryBuilder.class);

        if (Objects.nonNull(queryBuilder)) {
            String targetEventPath = slingRequest.getResource().getPath();
            String targetEventName = slingRequest.getParameter(EventsConstants.EVENT_NAME_PROPERTY);
            // TODO: Consider moving the logic of obtaining the result date to a separate method and documenting it.
            //  Return null if something goes wrong, then perform validation (e.g., check for null or empty values)
            //  and return from the method if something is incorrect.
            String targetEventStringStartDate = slingRequest.getParameter(EventsConstants.EVENT_START_DATE_PROPERTY);
            String targetEventStringEndDate = slingRequest.getParameter(EventsConstants.EVENT_END_DATE_PROPERTY);
            // TODO: May be make it a static field of this class and use `org.apache.commons.lang3.time.FastDateFormat`.
            SimpleDateFormat dateFormat = new SimpleDateFormat(EventsConstants.EVENT_DATE_FROMAT);
            Date targetEventStartDate;
            Date targetEventEndDate;
            try {
                targetEventStartDate = dateFormat.parse(targetEventStringStartDate);
                targetEventEndDate = dateFormat.parse(targetEventStringEndDate);
            } catch (ParseException exception) {
                LOGGER.error(PARSING_DATE_ERROR_LOG_MESSAGE, exception.getMessage());
                return;
            }
            Calendar targetEventStartDateCalendar = GeneralUtils.toGregorianCalendar(targetEventStartDate);
            Calendar targetEventEndDateCalendar = GeneralUtils.toGregorianCalendar(targetEventEndDate);

            // TODO: Consider moving all the logic below to a separate service (for example into `DefaultEventsService`).
            Map<String, String> params = new HashMap<>();
            params.put(GeneralConstants.QueryBuilder.P_LIMIT_PARAM, GeneralConstants.QueryBuilder.UNLIMITED);
            params.put(GeneralConstants.QueryBuilder.TYPE_PARAM, JcrConstants.NT_UNSTRUCTURED);
            params.put(GeneralConstants.QueryBuilder.PATH_PARAM, GeneralConstants.CONTENT_ROOT_PATH);
            params.put(GeneralConstants.QueryBuilder.PROPERTY_PARAM, GeneralConstants.SLING_RESOURCE_TYPE_PROPERTY);
            params.put(GeneralConstants.QueryBuilder.PROPERTY_VALUE_PARAM, EventsConstants.EVENTS_GROUP_SLING_RESOURCE_TYPE);

            Query query = queryBuilder.createQuery(PredicateGroup.create(params), resourceResolver.adaptTo(Session.class));
            SearchResult result = query.getResult();


            Iterator<Resource> resources = result.getResources();
            if (resources.hasNext()) {
                resourceResolver.refresh();
                LOGGER.info(BEGIN_UPDATE_LOG_MESSAGE, targetEventPath);
                while (resources.hasNext()) {
                    Resource resource = resources.next();
                    Resource eventsNode = resource.getChild(EventsConstants.EVENTS_GROUP_ITEMS_ROOT_NODE_NAME);
                    if (Objects.nonNull(eventsNode)) {
                        for (Resource event : eventsNode.getChildren()) {
                            String eventPath = event.getValueMap().get(EventsConstants.EVENTS_GROUP_ITEM_PATH_PROPERTY, String.class);
                            if (Objects.equals(eventPath, targetEventPath)) {
                                ModifiableValueMap properties = event.adaptTo(ModifiableValueMap.class);
                                if (Objects.nonNull(properties)) {
                                    properties.put(EventsConstants.EVENTS_GROUP_ITEM_NAME_PROPERTY, targetEventName);
                                    properties.put(EventsConstants.EVENTS_GROUP_ITEM_START_DATE_PROPERTY, targetEventStartDateCalendar);
                                    properties.put(EventsConstants.EVENTS_GROUP_ITEM_END_DATE_PROPERTY, targetEventEndDateCalendar);
                                    LOGGER.info(UPDATE_EVENT_LOG_MESSAGE, event.getPath());
                                } else {
                                    LOGGER.error(CANNOT_ADAPT_TO_MODIFIABLE_VALUE_MAP_ERROR_LOG_MESSAGE);
                                }
                            }
                        }
                    }
                }
            } else {
                // It may seem that this never occurs, since when updating from the Events Group component dialog, it
                // always finds at least one resource — itself (the one that was updated).
                // However, if we update it from an old page (/content/epam-mentoring-2-2024/epamevents.html), and
                // not a single Events Group component has a target event, this flow occurs.
                LOGGER.info(RESOURCES_NOT_FOUND_LOG_MESSAGE, targetEventPath);
                return;
            }
            try {
                resourceResolver.commit();
                LOGGER.info(COMMITTED_SUCCESSFULLY_LOG_MESSAGE);
            } catch (PersistenceException exception) {
                LOGGER.error(FAILED_TO_COMMIT_CHANGES_ERROR_LOG_MESSAGE, exception.getMessage());
                resourceResolver.revert();
            }
        } else {
            LOGGER.error(QUERY_BUILDER_IS_UNAVAILABLE_ERROR_LOG_MESSAGE);
        }
    }
}
