package com.my.core.impl.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.my.core.impl.constants.EventsConstants;
import com.my.core.impl.constants.GeneralConstants;
import com.my.core.model.Event;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.InjectionStrategy;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;

import java.util.Date;

@Model (adaptables = Resource.class, adapters = Event.class)
public class EventImpl implements Event {

    @ValueMapValue
    private String name;

    @ValueMapValue
    private Date startDate;

    @ValueMapValue
    private Date endDate;

    @ValueMapValue (injectionStrategy = InjectionStrategy.OPTIONAL)
    private String status;

    private final String link;

    public EventImpl(Resource resource) {
        link = resource.getPath() + GeneralConstants.HTML_EXTENSION;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = EventsConstants.EVENT_DATE_FROMAT)
    public Date getStartDate() {
        return startDate;
    }

    @Override
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = EventsConstants.EVENT_DATE_FROMAT)
    public Date getEndDate() {
        return endDate;
    }

    @Override
    public String getLink() {
        return link;
    }

    @Override
    @JsonIgnore
    public String getDateFormat() {
        return EventsConstants.EVENT_DATE_FROMAT;
    }

    @Override
    public String getStatus() {
        return status;
    }
}
