package com.my.core.service;

import com.my.core.model.EventsGroup;
import org.apache.sling.api.resource.ResourceResolver;

import java.util.List;

public interface EventsGroupService {

    List<EventsGroup> findAllEventsGroupComponents(ResourceResolver resourceResolver);
}
