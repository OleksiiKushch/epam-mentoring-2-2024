package com.my.core.impl.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.my.core.impl.constants.EventsConstants;
import com.my.core.impl.constants.GeneralConstants;
import com.my.core.model.Event;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.InjectionStrategy;
import org.apache.sling.models.annotations.injectorspecific.ScriptVariable;
import org.apache.sling.models.annotations.injectorspecific.SlingObject;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;

import javax.annotation.PostConstruct;
import java.util.Date;
import java.util.Objects;

@Model (
        adaptables = { Resource.class, SlingHttpServletRequest.class },
        adapters = Event.class
)
public class EventImpl implements Event {

    @ValueMapValue
    private String name;

    @ValueMapValue
    private Date startDate;

    @ValueMapValue
    private Date endDate;

    private String link;

    private boolean isRtl;

    private boolean isPreview;

    @SlingObject
    private Resource resource;

    @ScriptVariable(injectionStrategy = InjectionStrategy.OPTIONAL)
    private SlingHttpServletRequest request;

    @PostConstruct
    public void init() {
        this.link = resource.getPath() + GeneralConstants.HTML_EXTENSION_WITH_DOT;
        if (Objects.nonNull(request)) {
            String[] selectors = request.getRequestPathInfo().getSelectors();
            this.isRtl = ArrayUtils.contains(selectors, GeneralConstants.RTL_SELECTOR);
            this.isPreview = ArrayUtils.contains(selectors, GeneralConstants.PREVIEW_SELECTOR);
        }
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
    @JsonIgnore
    public boolean isRtl() {
        return isRtl;
    }

    @Override
    @JsonIgnore
    public boolean isPreview() {
        return isPreview;
    }
}
