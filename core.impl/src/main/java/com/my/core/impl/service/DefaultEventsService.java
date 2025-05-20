package com.my.core.impl.service;

import com.my.core.config.EventsConfiguration;
import com.my.core.impl.constants.EventsConstants;
import com.my.core.impl.utils.GeneralUtils;
import com.my.core.impl.utils.SecurityHelper;
import com.my.core.impl.utils.ValidationUtils;
import com.my.core.model.Event;
import com.my.core.service.EventsService;
import org.apache.sling.api.resource.LoginException;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ResourceResolverFactory;
import org.osgi.framework.ServiceException;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Component (service = EventsService.class, immediate = true)
public class DefaultEventsService implements EventsService {

    private static final Logger LOGGER = LoggerFactory.getLogger(DefaultEventsService.class);

    private static final String NOW_IS_NULL_ERROR_MESSAGE = "The argument \"now\" cannot be null.";

    @Reference
    private ResourceResolverFactory resourceResolverFactory;
    @Reference
    private EventsConfiguration eventsConfiguration;

    /**
     * Considers only the events located under the default root path for events, as defined in the configuration {@link com.my.core.impl.config.EventsConfigurationImpl}.
     */
    @Override
    public List<Event> getCurrentEvents(LocalDateTime now) {
        ValidationUtils.notNull(now, NOW_IS_NULL_ERROR_MESSAGE);
        try (ResourceResolver resourceResolver = SecurityHelper.getServiceResourceResolver(resourceResolverFactory, EventsConstants.EPAM_EVENTS_SERVICE_USER)) {
            return Optional.ofNullable(resourceResolver.getResource(eventsConfiguration.getRootPath()))
                    .map(rootNode -> GeneralUtils.toStream(rootNode.getChildren())
                            .map(resource -> resource.adaptTo(Event.class))
                            .filter(Objects::nonNull)
                            .filter(event -> Objects.isNull(event.getEndDate()) ||
                                    now.isBefore(GeneralUtils.toLocalDateTime(event.getEndDate())))
                            .collect(Collectors.toList())
                    ).orElseGet(Collections::emptyList);
        } catch (LoginException exception) {
            LOGGER.error(exception.getMessage());
            throw new ServiceException(exception.getMessage());
        }
    }
}
