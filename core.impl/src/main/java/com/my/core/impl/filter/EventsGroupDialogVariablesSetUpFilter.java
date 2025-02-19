package com.my.core.impl.filter;

import com.adobe.granite.ui.components.ExpressionCustomizer;
import com.my.core.config.EventsConfiguration;
import com.my.core.impl.constants.EventsConstants;
import com.my.core.impl.constants.GeneralConstants;
import org.apache.sling.servlets.annotations.SlingServletFilter;
import org.apache.sling.servlets.annotations.SlingServletFilterScope;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import java.io.IOException;

/**
 * A filter that handles dialog requests for the Events Group component and adds custom variables
 * used in the configuration of the associated component dialog.
 * <br/>
 * Example of a captured request:
 * /mnt/override/apps/epam-mentoring-2-2024/components/eventsgroup/_cq_dialog.html/content/epam-mentoring-2-2024/test_page/jcr:content/responsivegrid/eventsgroup_1195925013?resourceType=epam-mentoring-2-2024%2Fcomponents%2Feventsgroup
 * Structure:
 * - resourcePath: /mnt/override/apps/<project>/components/eventsgroup/cq:dialog
 * - suffix: /content/<project>/<page>/jcr:content/<component_container>/<eventsgroup>
 */
@Component (service = Filter.class)
@SlingServletFilter (
        scope = SlingServletFilterScope.REQUEST,
        pattern = "/mnt/override/apps/" + EventsConstants.EVENTS_GROUP_SLING_RESOURCE_TYPE + "/cq:dialog",
        suffix_pattern = GeneralConstants.CONTENT_ROOT_PATH + GeneralConstants.WILDCARD_ANY_AMOUNT_OF_SEGMENTS +
                EventsConstants.EVENTSGROUP_COMPONENT_NAME + GeneralConstants.WILDCARD_ANY_SUFFIX,
        extensions = GeneralConstants.Extensions.HTML
)
public class EventsGroupDialogVariablesSetUpFilter implements Filter {

    @Reference
    private EventsConfiguration eventsConfiguration;

    @Override
    public final void init(final FilterConfig filterConfig) {
    }

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws ServletException, IOException {
        ExpressionCustomizer customizer = ExpressionCustomizer.from(servletRequest);

        customizer.setVariable(EventsConstants.ROOT_PATH_EVENTS_GROUP_DIALOG_VARIABLE, eventsConfiguration.getRootPath());

        filterChain.doFilter(servletRequest, servletResponse);
    }

    @Override
    public final void destroy() {
    }
}
