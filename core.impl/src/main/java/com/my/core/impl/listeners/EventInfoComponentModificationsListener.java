package com.my.core.impl.listeners;

import com.my.core.impl.constants.EventsConstants;
import com.my.core.impl.constants.GeneralConstants;
import org.apache.sling.api.resource.LoginException;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ResourceResolverFactory;
import org.apache.sling.api.resource.observation.ResourceChange;
import org.apache.sling.api.resource.observation.ResourceChangeListener;
import org.apache.sling.jcr.resource.api.JcrResourceConstants;
import org.jetbrains.annotations.NotNull;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.util.Objects;

@Component (service = ResourceChangeListener.class, immediate = true,
        property = {
                ResourceChangeListener.PATHS + GeneralConstants.EQUALS + "/",
                ResourceChangeListener.CHANGES + GeneralConstants.EQUALS + "ADDED",
                ResourceChangeListener.CHANGES + GeneralConstants.EQUALS + "REMOVED",
                ResourceChangeListener.CHANGES + GeneralConstants.EQUALS + "CHANGED",
                ResourceChangeListener.PROPERTY_NAMES_HINT + GeneralConstants.EQUALS + "event",
                ResourceChangeListener.PROPERTY_NAMES_HINT + GeneralConstants.EQUALS + "imageLink",
        })
public class EventInfoComponentModificationsListener implements ResourceChangeListener {

    private static final Logger LOGGER = LoggerFactory.getLogger(EventInfoComponentModificationsListener.class);

    private static final String CHANGE_RESOURCE_LOG_MSG =
            "Changed resource (component type Event Info): operation - {}, path - {}, user ID - {}";
    private static final String ERROR_GETTING_RESOURCE_RESOLVER_LOG_MSG = "Error getting resource resolver: {}";

    @Reference
    private ResourceResolverFactory resourceResolverFactory;

    @Override
    public void onChange(@NotNull List<ResourceChange> list) {
        try (ResourceResolver resourceResolver = resourceResolverFactory.getServiceResourceResolver(getServiceUserParam())) {
            for (ResourceChange resourceChange : list) {
                Resource resource = resourceResolver.getResource(resourceChange.getPath());
                if (Objects.nonNull(resource)) {
                    String resourceType = resource.getValueMap().get(JcrResourceConstants.SLING_RESOURCE_TYPE_PROPERTY, String.class);
                    if (Objects.nonNull(resourceType) && resourceType.startsWith(EventsConstants.EVENT_INFO_RESOURCE_TYPE)) {
                        LOGGER.info(CHANGE_RESOURCE_LOG_MSG,
                                    resourceChange.getType(), resourceChange.getPath(), resourceChange.getUserId());
                    }
                }
            }
        } catch (LoginException exception) {
            LOGGER.error(ERROR_GETTING_RESOURCE_RESOLVER_LOG_MSG, exception.getMessage(), exception);
        }
    }

    private Map<String, Object> getServiceUserParam() {
        return Map.of(ResourceResolverFactory.SUBSERVICE, EventsConstants.SERVICE_USER);
    }
}
