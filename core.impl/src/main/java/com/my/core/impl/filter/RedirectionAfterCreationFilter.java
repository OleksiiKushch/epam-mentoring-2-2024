package com.my.core.impl.filter;

import com.my.core.impl.constants.GeneralConstants;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.servlets.HttpConstants;
import org.apache.sling.api.wrappers.SlingHttpServletResponseWrapper;
import org.apache.sling.engine.EngineConstants;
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

@Component (service = Filter.class,
        property = {
                EngineConstants.SLING_FILTER_SCOPE  + GeneralConstants.EQUAL_SIGN + EngineConstants.FILTER_SCOPE_REQUEST,
                EngineConstants.SLING_FILTER_PATTERN + GeneralConstants.EQUAL_SIGN + "/content/epam-mentoring-2-2024/epamevents/jcr:content/*",
                EngineConstants.SLING_FILTER_METHODS + GeneralConstants.EQUAL_SIGN + HttpConstants.METHOD_POST
        })
public class RedirectionAfterCreationFilter implements Filter {

    public static final String LOCATION_HEADER_PROPERTY = "Location";

    @Override
    public void init(FilterConfig filterConfig) {
    }

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
        SlingHttpServletResponse slingResponse = (SlingHttpServletResponse) servletResponse;

        BufferedResponseWrapper wrappedResponse = new BufferedResponseWrapper(slingResponse);

        filterChain.doFilter(servletRequest, wrappedResponse);

        slingResponse.sendRedirect((slingResponse).getHeader(LOCATION_HEADER_PROPERTY) + GeneralConstants.DOT + GeneralConstants.HTML_EXTENSION);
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
