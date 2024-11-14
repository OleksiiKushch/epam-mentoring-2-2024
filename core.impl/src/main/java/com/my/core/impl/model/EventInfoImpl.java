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
        defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
public class EventInfoImpl implements EventInfo {

    @ValueMapValue
    private String imageLink;
    @ValueMapValue(name = "event")
    private String resourcePath;

    @SlingObject
    private ResourceResolver resourceResolver;

    private String name;
    private Date startDate;
    private Date endDate;
    private String link;

    @PostConstruct
    public void init() {
        Resource resource = resourceResolver.getResource(resourcePath);
        if (Objects.nonNull(resource)) {
            Event event = resource.adaptTo(Event.class);
            if (Objects.nonNull(event)) {
                name = event.getName();
                startDate = event.getStartDate();
                endDate = event.getEndDate();
                link = event.getLink();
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
    public String getLink() {
        return link;
    }

    @Override
    public String getDateFormat() {
        return EventsConstants.EVENT_INFO_DATE_FROMAT;
    }

    @Override
    public String imageLink() {
        return imageLink;
    }
}
