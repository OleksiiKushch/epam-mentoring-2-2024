package com.my.core.impl.model;

import com.my.core.config.EventsConfiguration;
import com.my.core.model.Event;
import com.my.core.model.EventsPage;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.OSGiService;
import org.apache.sling.models.annotations.injectorspecific.SlingObject;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Model (adaptables = Resource.class, adapters = EventsPage.class)
public class EventsPageImpl implements EventsPage {

    private final List<Event> events = new ArrayList<>();

    @SlingObject
    private ResourceResolver resourceResolver;

    @OSGiService
    private EventsConfiguration eventsConfiguration;

    @PostConstruct
    public void init() {
        Resource eventsRootResource = resourceResolver.getResource(eventsConfiguration.getRootPath());
        if (Objects.nonNull(eventsRootResource)) {
            for (Resource childResource : eventsRootResource.getChildren()) {
                Event event = childResource.adaptTo(Event.class);
                if (Objects.nonNull(event)) {
                    events.add(event);
                }
            }
        }
    }

    @Override
    public List<Event> getEvents() {
        return events;
    }

    @Override
    public String getRootPath() {
        return eventsConfiguration.getRootPath();
    }
}
