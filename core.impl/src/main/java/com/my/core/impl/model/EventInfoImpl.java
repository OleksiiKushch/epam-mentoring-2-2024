package com.my.core.impl.model;

import com.my.core.impl.constants.EventsConstants;
import com.my.core.model.Event;
import com.my.core.model.EventInfo;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.SlingObject;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;

import javax.annotation.PostConstruct;
import java.util.Date;
import java.util.Objects;

@Model (
        adaptables = Resource.class,
        adapters = EventInfo.class,
        resourceType = EventInfoImpl.RESOURCE_TYPE,
        defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
public class EventInfoImpl implements EventInfo {

    protected static final String RESOURCE_TYPE = "epam-mentoring-2-2024/components/eventinfo";

    @ValueMapValue(name = "event")
    private String resourcePath;

    @SlingObject
    private ResourceResolver resourceResolver;

    private String name;
    private Date startDate;
    private Date endDate;

    @PostConstruct
    public void init() {
        Resource resource = resourceResolver.getResource(resourcePath);
        if (Objects.nonNull(resource)) {
            Event event = resource.adaptTo(Event.class);
            if (Objects.nonNull(event)) {
                name = event.getName();
                startDate = event.getStartDate();
                endDate = event.getEndDate();
            }
        }
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public Date getStartDate() {
        return startDate;
    }

    @Override
    public Date getEndDate() {
        return endDate;
    }

    @Override
    public String getDateFormat() {
        return EventsConstants.EVENT_INFO_DATE_FROMAT;
    }
}
