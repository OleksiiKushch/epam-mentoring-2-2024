package com.my.core.impl.model;

import com.my.core.model.Event;
import com.my.core.model.EventList;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.Model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Model (
        adaptables = Resource.class,
        adapters = EventList.class
)
public class EventListImpl implements EventList {

    private static final String EVENTS_ROOT_NODE_PATH = "/content/epam-mentoring-2-2024/epamevents/jcr:content";

    private final List<Event> events = new ArrayList<>();

    public EventListImpl(Resource resource) {
        Resource eventsRootResource = resource.getResourceResolver().getResource(EVENTS_ROOT_NODE_PATH);

        if (Objects.nonNull(eventsRootResource)) {
            for (Resource eventResource : eventsRootResource.getChildren()) {
                Event event = eventResource.adaptTo(Event.class);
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
}
