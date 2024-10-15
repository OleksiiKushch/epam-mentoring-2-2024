package com.my.core.impl.model;

import com.my.core.impl.constants.Constants;
import com.my.core.model.EventList;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.Model;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

@Model (
        adaptables = Resource.class,
        adapters = EventList.class
)
public class EventListImpl implements EventList {

    private static final String EVENTS_ROOT_NODE_PATH = "/content/epam-mentoring-2-2024/epamevents/jcr:content";

    private final List<String> eventPaths = new ArrayList<>();

    public EventListImpl(Resource resource) {
        Resource eventResource = resource.getResourceResolver().getResource(EVENTS_ROOT_NODE_PATH);
        if (Objects.nonNull(eventResource)) {
            Iterator<Resource> children = eventResource.listChildren();
            while (children.hasNext()) {
                Resource child = children.next();
                eventPaths.add(child.getPath() + Constants.DOT + Constants.HTML_EXTENSION);
            }
        }
    }

    @Override
    public List<String> getEventPaths() {
        return eventPaths;
    }
}
