package com.my.core.impl.model;

import com.my.core.impl.constants.EventsConstants;
import com.my.core.model.EventInfo;
import com.my.core.model.EventsGroup;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Model (
        adaptables = Resource.class,
        adapters = EventsGroup.class,
        defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
public class EventsGroupImpl implements EventsGroup {

    @ValueMapValue
    private String title;

    @ValueMapValue
    private String description;

    private final List<EventInfo> events;

    public EventsGroupImpl(Resource resource) {
        events = new ArrayList<>();
        Resource itemsResource = resource.getChild(EventsConstants.EVENTS_GROUP_ITEMS_ROOT_NODE_NAME);
        if (Objects.nonNull(itemsResource)) {
            Iterable<Resource> eventResources = itemsResource.getChildren();
            for (Resource eventResource : eventResources) {
                EventInfo eventInfo = eventResource.adaptTo(EventInfo.class);
                if (Objects.nonNull(eventInfo)) {
                    events.add(eventInfo);
                }
            }
        }
    }

    @Override
    public String getTitle() {
        return title;
    }

    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public List<EventInfo> getEvents() {
        return events;
    }

}
