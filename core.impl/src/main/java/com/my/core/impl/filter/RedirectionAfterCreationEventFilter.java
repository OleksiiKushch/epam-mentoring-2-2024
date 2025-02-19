package com.my.core.impl.filter;

import com.my.core.impl.constants.EventsConstants;
import com.my.core.impl.constants.GeneralConstants;
import org.apache.http.HttpHeaders;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.servlets.HttpConstants;
import org.apache.sling.api.wrappers.SlingHttpServletResponseWrapper;
import org.apache.sling.servlets.annotations.SlingServletFilter;
import org.apache.sling.servlets.annotations.SlingServletFilterScope;
import org.osgi.service.component.annotations.Component;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintWriter;

// TODO: Investigate how it works and possibly find a better solution (see also: com.my.core.impl.filter.SyncEventsAfterUpdateFilter).

/**
 * A filter that handles requests for <b>creating</b> nodes (events) using the <i>Sling Default POST Servlet</i>.
 * <p>
 * It listens for requests on specific paths, applying a default value defined by the {@code pattern} filter property.
 * This default value can be dynamically modified through OSGi configuration.
 * </p>
 * @see     com.my.core.impl.config.EventsConfigurationImpl
 * @see     com.my.core.impl.filter.SyncEventsAfterUpdateFilter
 */
@Component (service = Filter.class)
@SlingServletFilter (
        scope = SlingServletFilterScope.REQUEST,
        pattern = EventsConstants.DEFAULT_EVENTS_ROOT_NODE_PATH,
        methods = HttpConstants.METHOD_POST
)
public class RedirectionAfterCreationEventFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) {
    }

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
        SlingHttpServletResponse slingResponse = (SlingHttpServletResponse) servletResponse;

        BufferedResponseWrapper wrappedResponse = new BufferedResponseWrapper(slingResponse);

        filterChain.doFilter(servletRequest, wrappedResponse);

        slingResponse.sendRedirect((slingResponse).getHeader(HttpHeaders.LOCATION) + GeneralConstants.HTML_EXTENSION);
    }

    @Override
    public void destroy() {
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
