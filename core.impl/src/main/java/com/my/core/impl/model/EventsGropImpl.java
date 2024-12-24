package com.my.core.impl.model;

import com.my.core.impl.constants.EventsConstants;
import com.my.core.model.EventInfo;
import com.my.core.model.EventsGrop;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Model (
        adaptables = Resource.class,
        adapters = EventsGrop.class,
        defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
public class EventsGropImpl implements EventsGrop {

    @ValueMapValue
    private String title;

    @ValueMapValue
    private String description;

    private final List<EventInfo> events;

    public EventsGropImpl(Resource resource) {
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
    public List<EventInfo> events() {
        return events;
    }


}
