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

// TODO: add some documentation
// TODO: Investigate how it works and possibly find a better solution.
// TODO: After reloading the bundle (for example, build and deploy new code from the project, or simply stop and run the AEM instance),
//  it doesn't work. Possible problems:
//  - dynamic pattern;
//  - incorrect pattern;
//  - second filter related to this request (this).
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
