package com.my.core.impl.listeners;

import com.adobe.aemds.guide.utils.JcrResourceConstants;
import com.day.cq.wcm.api.Page;
import com.day.cq.wcm.api.PageEvent;
import com.day.cq.wcm.api.PageModification;
import com.my.core.impl.constants.EventsConstants;
import com.my.core.impl.constants.GeneralConstants;
import com.my.core.impl.utils.SecurityHelper;
import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.resource.LoginException;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ResourceResolverFactory;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.event.Event;
import org.osgi.service.event.EventConstants;
import org.osgi.service.event.EventHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;
import java.util.stream.Collectors;

@Component (
        service = EventHandler.class,
        immediate = true,
        property = {
                EventConstants.EVENT_TOPIC + GeneralConstants.EQUALS + PageEvent.EVENT_TOPIC,
        }
)
public class EventPageModificationListener implements EventHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(EventPageModificationListener.class);

    private static final String ERROR_GETTING_RESOURCE_RESOLVER_LOG_MSG = "Error getting resource resolver: {}";
    private static final String PAGE_MODIFICATION_LOG_MESSAGE = "Page modified: {} | Modification Type: {} | Properties: {}";
    private static final String KEY_VALUE_STRING_FORMAT = "{ Key: %s; Value: %s; }";

    @Reference
    private ResourceResolverFactory resourceResolverFactory;

    @Override
    public void handleEvent(Event event) {
        try (ResourceResolver resourceResolver = SecurityHelper.getServiceResourceResolver(resourceResolverFactory, EventsConstants.CORE_SERVICE_USER)) {
            Optional.ofNullable(PageEvent.fromEvent(event))
                    .map(PageEvent::getModifications)
                    .ifPresent(pageModificationIterator -> {
                        while (pageModificationIterator.hasNext()) {
                            PageModification pageModification = pageModificationIterator.next();

                            Optional.ofNullable(resourceResolver.getResource(pageModification.getPath()))
                                    .map(resource -> resource.adaptTo(Page.class))
                                    .map(page -> page.getProperties().get(JcrResourceConstants.NT_TEMPLATE, String.class))
                                    .filter(EventsConstants.EVENT_PAGE_TEMPLATE_PATH::equals)
                                    .ifPresent(templatePath -> LOGGER.info(PAGE_MODIFICATION_LOG_MESSAGE,
                                                                           pageModification.getPath(),
                                                                           pageModification.getType(),
                                                                           preparePropertiesLog(pageModification)));
                        }
                    });
        } catch (LoginException exception) {
            LOGGER.error(ERROR_GETTING_RESOURCE_RESOLVER_LOG_MSG, exception.getMessage(), exception);
        }
    }

    private String preparePropertiesLog(PageModification pageModification) {
        return pageModification.getEventProperties().entrySet().stream()
                .map(entry -> String.format(KEY_VALUE_STRING_FORMAT, entry.getKey(), entry.getValue()))
                .collect(Collectors.joining(GeneralConstants.COMMA + StringUtils.SPACE));
    }
}
