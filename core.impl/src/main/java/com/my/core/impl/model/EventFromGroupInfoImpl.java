package com.my.core.impl.model;

import com.my.core.impl.constants.EventsConstants;
import com.my.core.model.EventInfo;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;

import java.util.Date;

@Model (
        adaptables = Resource.class,
        adapters = EventInfo.class
)
public class EventFromGroupInfoImpl implements EventInfo {

    @ValueMapValue (name = "eventName")
    private String name;

    @ValueMapValue (name = "eventStartDate")
    private Date startDate;

    @ValueMapValue (name = "eventEndDate")
    private Date endDate;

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
