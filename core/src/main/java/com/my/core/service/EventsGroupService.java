package com.my.core.service;

import com.my.core.model.EventsGrop;
import org.apache.sling.api.resource.ResourceResolver;

import java.util.List;

public interface EventsGroupService {

    List<EventsGrop> findAllEventsGroupComponents(ResourceResolver resourceResolver);
}
