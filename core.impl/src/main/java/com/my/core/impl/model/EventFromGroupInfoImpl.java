package com.my.core.impl.model;

import com.my.core.impl.constants.EventsConstants;
import com.my.core.model.EventFromGroupInfo;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.Self;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;

import java.util.Date;

@Model (
        adaptables = Resource.class,
        adapters = EventFromGroupInfo.class
)
public class EventFromGroupInfoImpl implements EventFromGroupInfo {

    @Self
    private Resource resource;

    @ValueMapValue
    private String eventPath;

    @ValueMapValue (name = "eventName")
    private String name;

    @ValueMapValue (name = "eventStartDate")
    private Date startDate;

    @ValueMapValue (name = "eventEndDate")
    private Date endDate;

    @Override
    public Resource getResource() {
        return resource;
    }

    @Override
    public String getEventPath() {
        return eventPath;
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
