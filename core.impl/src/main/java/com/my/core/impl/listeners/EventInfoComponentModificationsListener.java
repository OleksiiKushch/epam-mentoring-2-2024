package com.my.core.impl.listeners;

import com.my.core.impl.constants.EventsConstants;
import com.my.core.impl.constants.GeneralConstants;
import com.my.core.impl.utils.SecurityHelper;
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
import java.util.Objects;

@Component (service = ResourceChangeListener.class, immediate = true,
        property = {
                ResourceChangeListener.PATHS + GeneralConstants.EQUALS + "/content",
                ResourceChangeListener.CHANGES + GeneralConstants.EQUALS + "ADDED",
                ResourceChangeListener.CHANGES + GeneralConstants.EQUALS + "REMOVED",
                ResourceChangeListener.CHANGES + GeneralConstants.EQUALS + "CHANGED",
                ResourceChangeListener.PROPERTY_NAMES_HINT + GeneralConstants.EQUALS + "event",     // TODO: investigate how it's work
                ResourceChangeListener.PROPERTY_NAMES_HINT + GeneralConstants.EQUALS + "imageLink", // TODO: same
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
        try (ResourceResolver resourceResolver = SecurityHelper.getServiceResourceResolver(resourceResolverFactory, EventsConstants.CORE_SERVICE_USER)) {
            for (ResourceChange resourceChange : list) {
                // TODO: When the change type is `ChangeType.REMOVED`, it cannot find the resource (`getResource` method returns `null`).
                //  So, nothing is logged. We can log that something was removed, but how can we determine if the removed resource was an EventInfo component?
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
}
