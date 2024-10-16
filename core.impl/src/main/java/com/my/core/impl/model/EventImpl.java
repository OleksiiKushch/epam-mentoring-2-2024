package com.my.core.impl.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.my.core.impl.constants.EventsConstants;
import com.my.core.impl.constants.GeneralConstants;
import com.my.core.model.Event;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;

import java.util.Date;

@Model (
        adaptables = Resource.class,
        adapters = Event.class
)
public class EventImpl implements Event {

    @ValueMapValue
    private String name;

    @ValueMapValue
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = EventsConstants.EVENT_DATE_FROMAT)
    private Date startDate;

    @ValueMapValue
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = EventsConstants.EVENT_DATE_FROMAT)
    private Date endDate;

    private final String link;

    public EventImpl(Resource resource) {
        this.link = resource.getPath() + GeneralConstants.HTML_EXTENSION_WITH_DOT;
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
}
