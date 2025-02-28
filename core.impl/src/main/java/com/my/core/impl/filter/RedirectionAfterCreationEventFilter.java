package com.my.core.impl.filter;

import com.my.core.impl.constants.EventsConstants;
import com.my.core.impl.constants.GeneralConstants;
import org.apache.http.HttpHeaders;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.servlets.HttpConstants;
import org.apache.sling.api.wrappers.SlingHttpServletResponseWrapper;
import org.apache.sling.servlets.annotations.SlingServletFilter;
import org.apache.sling.servlets.annotations.SlingServletFilterScope;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.event.Event;
import org.osgi.service.event.EventAdmin;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.Map;

// TODO: Investigate how it works and possibly find a better solution.

/**
 * A filter that handles requests for <b>creating</b> nodes (events) using the <i>Sling Default POST Servlet</i>.
 * <p>
 * It listens for requests on specific paths, applying a default value defined by the {@code pattern} filter property.
 * This default value can be dynamically modified through OSGi configuration.
 * </p>
 * @see     com.my.core.impl.config.EventsConfigurationImpl
 */
@Component (service = Filter.class)
@SlingServletFilter (
        scope = SlingServletFilterScope.REQUEST,
        pattern = EventsConstants.DEFAULT_EVENTS_ROOT_NODE_PATH,
        methods = HttpConstants.METHOD_POST
)
public class RedirectionAfterCreationEventFilter implements Filter {

    private static final Logger LOGGER = LoggerFactory.getLogger(RedirectionAfterCreationEventFilter.class);

    private static final String PREPARED_PROPERTIES_LOG_MESSAGE = "Prepared Properties for the Event (event topic: {}): {}";

    @Reference
    private EventAdmin eventAdmin;

    @Override
    public void init(FilterConfig filterConfig) {
    }

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
        SlingHttpServletRequest slingRequest = (SlingHttpServletRequest) servletRequest;
        SlingHttpServletResponse slingResponse = (SlingHttpServletResponse) servletResponse;

        BufferedResponseWrapper wrappedResponse = new BufferedResponseWrapper(slingResponse);

        filterChain.doFilter(servletRequest, wrappedResponse);

        publishEvent(prepareEventProperties(slingRequest, slingResponse));

        slingResponse.sendRedirect(slingResponse.getHeader(HttpHeaders.LOCATION));
    }

    @Override
    public void destroy() {
    }

    private void publishEvent(Map<String, Object> properties) {
        Event osgiEvent = new Event(EventsConstants.LOG_CREATED_EVENT_OSGI_EVENT_TOPIC, properties);
        eventAdmin.postEvent(osgiEvent); // Asynchronously sends the event
        // TODO: Write about second method (`sendEvent`).
    }

    private Map<String, Object> prepareEventProperties(SlingHttpServletRequest slingRequest, SlingHttpServletResponse slingResponse) {
        Map<String, Object> result = new HashMap<>();
        Map<String, String[]> requestParameters = slingRequest.getParameterMap();
        result.put(EventsConstants.NAME_PROPERTY, requestParameters.get(EventsConstants.NAME_PROPERTY));
        result.put(EventsConstants.START_DATE_PROPERTY, requestParameters.get(EventsConstants.START_DATE_PROPERTY));
        result.put(EventsConstants.END_DATE_PROPERTY, requestParameters.get(EventsConstants.END_DATE_PROPERTY));
        result.put(EventsConstants.PATH_PROPERTY, formJcrPathOfCreatedEvent(slingRequest, slingResponse));
        LOGGER.debug(PREPARED_PROPERTIES_LOG_MESSAGE, EventsConstants.LOG_CREATED_EVENT_OSGI_EVENT_TOPIC, result);
        return result;
    }

    private String formJcrPathOfCreatedEvent(SlingHttpServletRequest slingRequest, SlingHttpServletResponse slingResponse) {
        String urlOfCreatedEvent = slingResponse.getHeader(HttpHeaders.LOCATION);
        String createdEventNodeName = getCreatedNodeName(urlOfCreatedEvent);
        return slingRequest.getRequestPathInfo().getResourcePath() + GeneralConstants.SLASH + createdEventNodeName;
    }

    private String getCreatedNodeName(String url) {
        return url.substring(url.lastIndexOf(GeneralConstants.SLASH) + 1, url.lastIndexOf(GeneralConstants.DOT));
    }

    private static class BufferedResponseWrapper extends SlingHttpServletResponseWrapper {

        private final PrintWriter writer;

        public BufferedResponseWrapper(SlingHttpServletResponse response) {
            super(response);
            this.writer = new PrintWriter(new ByteArrayOutputStream(), true);
        }

        @Override
        public PrintWriter getWriter() {
            return writer;
        }
    }
}
