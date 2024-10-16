package com.my.core.impl.model;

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
    private Date startDate;

    @ValueMapValue
    private Date endDate;

    private final String link;

    public EventImpl(Resource resource) {
        this.link = resource.getPath() + GeneralConstants.DOT + GeneralConstants.HTML_EXTENSION;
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
