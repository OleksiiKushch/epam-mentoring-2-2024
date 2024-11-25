package com.my.core.impl.model;

import com.my.core.model.EventInfoWithImage;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;

@Model (
        adaptables = Resource.class,
        adapters = EventInfoWithImage.class,
        defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
public class EventInfoWithImageImpl extends EventInfoImpl implements EventInfoWithImage {

    @ValueMapValue
    private String imageLink;

    @Override
    public String imageLink() {
        return imageLink;
    }
}
