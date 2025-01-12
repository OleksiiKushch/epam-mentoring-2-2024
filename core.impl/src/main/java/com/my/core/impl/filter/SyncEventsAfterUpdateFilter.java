package com.my.core.impl.filter;

import com.my.core.impl.constants.EventsConstants;
import com.my.core.impl.constants.GeneralConstants;
import com.my.core.impl.utils.GeneralUtils;
import com.my.core.model.EventFromGroupInfo;
import com.my.core.model.EventsGrop;
import com.my.core.service.EventsGroupService;
import org.apache.commons.lang3.time.FastDateFormat;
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
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.text.ParseException;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * A filter that handles requests for <b>updating</b> nodes (events) using the <i>Sling Default POST Servlet</i>.
 * <p>
 * It listens for requests on specific paths, applying a default value defined by the {@code pattern} filter property.
 * This default value can be dynamically modified through OSGi configuration.
 * </p>
 *
 * @see com.my.core.impl.config.EventsConfigurationImpl
 * @see com.my.core.impl.filter.RedirectionAfterCreationEventFilter
 */
@Component (service = Filter.class)
@SlingServletFilter (scope = SlingServletFilterScope.REQUEST, pattern = EventsConstants.DEFAULT_EVENTS_ROOT_NODE_PATH + GeneralConstants.WILDCARD_ANY_SEGMENT, methods = HttpConstants.METHOD_POST)
public class SyncEventsAfterUpdateFilter implements Filter {

    private static final Logger LOGGER = LoggerFactory.getLogger(SyncEventsAfterUpdateFilter.class);

    private static final String PARSING_DATE_ERROR_LOG_MESSAGE = "An error occurred while parsing the date: {}";
    private static final String BEGIN_UPDATE_LOG_MESSAGE = "Beginning the update (sync) of event data for all Events Group components containing the event: {}";
    private static final String UPDATE_EVENT_LOG_MESSAGE = "Updating event data at the following path: {}";
    private static final String CANNOT_ADAPT_TO_MODIFIABLE_VALUE_MAP_ERROR_LOG_MESSAGE = "Failed to adapt the resource to a ModifiableValueMap.";
    private static final String EVENTS_GROUP_COMPONENTS_NOT_FOUND_LOG_MESSAGE = "No Events Group components were found.";
    private static final String EVENTS_NOT_FOUND_LOG_MESSAGE = "No events in the responsive events group were found with the specified event for update (sync): {}";
    private static final String COMMITTED_SUCCESSFULLY_LOG_MESSAGE = "All changes have been committed successfully.";
    private static final String FAILED_TO_COMMIT_CHANGES_ERROR_LOG_MESSAGE = "An error occurred while committing changes: {}";

    // TODO: Create a separate provider as an OSGi service that provides the following date formatter.
    private static final FastDateFormat dateFormat = FastDateFormat.getInstance(EventsConstants.EVENT_DATE_FROMAT);

    @Reference
    private EventsGroupService eventsGroupService;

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
        EventChangeData eventChangeData;
        try {
            eventChangeData = prepareEventChangeData(slingRequest);
        } catch (ParseException exception) {
            LOGGER.error(PARSING_DATE_ERROR_LOG_MESSAGE, exception.getMessage());
            return;
        }

        ResourceResolver resourceResolver = slingRequest.getResourceResolver();

        List<EventsGrop> eventsGroups = eventsGroupService.findAllEventsGroupComponents(resourceResolver);

        if (eventsGroups.isEmpty()) {
            LOGGER.info(EVENTS_GROUP_COMPONENTS_NOT_FOUND_LOG_MESSAGE);
            return;
        }

        // TODO: Since the same events can't appear in groups more than once, there's no need to check further after finding the matching event.
        List<EventFromGroupInfo> eventsInfo = eventsGroups.stream()
                .flatMap(eventsGroup -> eventsGroup.events().stream())
                .filter(eventInfo -> Objects.equals(eventInfo.getEventPath(), eventChangeData.getPath()))
                .collect(Collectors.toList());

        if (!eventsInfo.isEmpty()) {
            resourceResolver.refresh(); // TODO: Investigate whether it is required or not.
            LOGGER.info(BEGIN_UPDATE_LOG_MESSAGE, eventChangeData.getPath());
            eventsInfo.forEach(eventInfo -> updateEventData(eventInfo, eventChangeData));
        } else {
            LOGGER.info(EVENTS_NOT_FOUND_LOG_MESSAGE, eventChangeData.getPath());
            return;
        }

        commitChanges(resourceResolver);
    }

    private EventChangeData prepareEventChangeData(SlingHttpServletRequest slingRequest) throws ParseException {
        String path = slingRequest.getResource().getPath();

        String name = slingRequest.getParameter(EventsConstants.EVENT_NAME_PROPERTY);

        String startDateString = slingRequest.getParameter(EventsConstants.EVENT_START_DATE_PROPERTY);
        String endDateString = slingRequest.getParameter(EventsConstants.EVENT_END_DATE_PROPERTY);
        Date startDate = dateFormat.parse(startDateString);
        Date eventEndDate = dateFormat.parse(endDateString);
        Calendar startDateCalendar = GeneralUtils.toGregorianCalendar(startDate);
        Calendar endDateCalendar = GeneralUtils.toGregorianCalendar(eventEndDate);

        return new EventChangeData(path, name, startDateCalendar, endDateCalendar);
    }

    private void updateEventData(EventFromGroupInfo eventInfo, EventChangeData changeData) {
        Resource resource = eventInfo.getResource();
        ModifiableValueMap properties = resource.adaptTo(ModifiableValueMap.class);
        if (Objects.nonNull(properties)) {
            properties.put(EventsConstants.EVENTS_GROUP_ITEM_NAME_PROPERTY, changeData.getName());
            properties.put(EventsConstants.EVENTS_GROUP_ITEM_START_DATE_PROPERTY, changeData.getStartDate());
            properties.put(EventsConstants.EVENTS_GROUP_ITEM_END_DATE_PROPERTY, changeData.getEndDate());
            LOGGER.info(UPDATE_EVENT_LOG_MESSAGE, resource.getPath());
        } else {
            LOGGER.error(CANNOT_ADAPT_TO_MODIFIABLE_VALUE_MAP_ERROR_LOG_MESSAGE);
        }
    }

    private void commitChanges(ResourceResolver resourceResolver) {
        try {
            resourceResolver.commit();
            LOGGER.info(COMMITTED_SUCCESSFULLY_LOG_MESSAGE);
        } catch (PersistenceException exception) {
            LOGGER.error(FAILED_TO_COMMIT_CHANGES_ERROR_LOG_MESSAGE, exception.getMessage());
            resourceResolver.revert();
        }
    }

    private static class EventChangeData {

        private final String path;
        private final String name;
        private final Calendar startDate;
        private final Calendar endDate;

        public EventChangeData(String path, String name, Calendar startDate, Calendar endDate) {
            this.path = path;
            this.name = name;
            this.startDate = startDate;
            this.endDate = endDate;
        }

        public String getPath() {
            return path;
        }

        public String getName() {
            return name;
        }

        public Calendar getStartDate() {
            return startDate;
        }

        public Calendar getEndDate() {
            return endDate;
        }
    }
}
