package com.my.core.impl.servlet;

import com.adobe.cq.commerce.common.ValueMapDecorator;
import com.adobe.granite.ui.components.ds.DataSource;
import com.adobe.granite.ui.components.ds.EmptyDataSource;
import com.adobe.granite.ui.components.ds.SimpleDataSource;
import com.adobe.granite.ui.components.ds.ValueMapResource;
import com.day.crx.JcrConstants;
import com.my.core.impl.constants.GeneralConstants;
import com.my.core.model.Event;
import com.my.core.service.EventsService;
import org.apache.commons.io.FilenameUtils;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceMetadata;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ValueMap;
import org.apache.sling.api.servlets.HttpConstants;
import org.apache.sling.api.servlets.SlingSafeMethodsServlet;
import org.apache.sling.servlets.annotations.SlingServletResourceTypes;
import org.jetbrains.annotations.NotNull;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

import javax.servlet.Servlet;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * Sling Servlet that represents source of data (current active (incoming) events,
 * that are either not completed or did not start yet, or in other words, ongoing and upcoming events).
 */
@Component (service = Servlet.class)
@SlingServletResourceTypes (
        resourceTypes = "epam-mentoring-2-2024/currentevents/datasource",
        methods = HttpConstants.METHOD_GET
)
public class CurrentEventsDatasourceServlet extends SlingSafeMethodsServlet {

    @Reference
    private EventsService eventsService;

    @Override
    protected void doGet(@NotNull SlingHttpServletRequest request, @NotNull SlingHttpServletResponse response) {
        request.setAttribute(DataSource.class.getName(), prepareDataSource(
                eventsService.getCurrentEvents(LocalDateTime.now()), request.getResourceResolver()));
    }

    private DataSource prepareDataSource(List<Event> events, ResourceResolver resourceResolver) {
        if (events.isEmpty()) {
            return EmptyDataSource.instance();
        }

        List<Resource> options = new ArrayList<>();
        for (Event event : events) {
            ValueMap properties = new ValueMapDecorator(new HashMap<>());
            properties.put(GeneralConstants.VALUE_PROPERTY, prepareValue(event.getLink()));
            properties.put(GeneralConstants.TEXT_PROPERTY, event.getName());
            options.add(new ValueMapResource(resourceResolver, new ResourceMetadata(), JcrConstants.NT_UNSTRUCTURED, properties));
        }
        return new SimpleDataSource(options.iterator());
    }

    private String prepareValue(String eventLink) {
        return FilenameUtils.removeExtension(eventLink);
    }
}
