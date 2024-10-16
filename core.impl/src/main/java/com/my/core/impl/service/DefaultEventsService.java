package com.my.core.impl.service;

import com.my.core.impl.constants.EventsConstants;
import com.my.core.impl.utils.GeneralUtils;
import com.my.core.model.Event;
import com.my.core.service.EventsService;
import org.apache.sling.api.resource.LoginException;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ResourceResolverFactory;
import org.osgi.framework.ServiceException;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Component (
        service = EventsService.class,
        immediate = true
)
public class DefaultEventsService implements EventsService {

    private static final Logger LOGGER = LoggerFactory.getLogger(DefaultEventsService.class);

    @Reference
    private ResourceResolverFactory resourceResolverFactory;

    @Override
    public List<Event> getCurrentEvents(LocalDateTime now) {
        try (ResourceResolver resourceResolver = resourceResolverFactory.getServiceResourceResolver(getServiceUserParam())) {
            Resource eventsResource = resourceResolver.getResource(EventsConstants.EVENTS_ROOT_NODE_PATH);
            if (Objects.nonNull(eventsResource)) {
                return StreamSupport.stream(eventsResource.getChildren().spliterator(), false)
                        .map(resource -> resource.adaptTo(Event.class))
                        .filter(Objects::nonNull)
                        .filter(event -> now.isBefore(GeneralUtils.toLocalDateTime(event.getEndDate())))
                        .collect(Collectors.toList());
            } else {
                return new ArrayList<>();
            }
        } catch (LoginException exception) {
            LOGGER.error(exception.getMessage());
            throw new ServiceException(exception.getMessage());
        }
    }

    private Map<String, Object> getServiceUserParam() {
        return Map.of(ResourceResolverFactory.SUBSERVICE, EventsConstants.SERVICE_USER);
    }
}
