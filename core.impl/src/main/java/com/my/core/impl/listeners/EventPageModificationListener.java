package com.my.core.impl.listeners;

import com.adobe.aemds.guide.utils.JcrResourceConstants;
import com.day.cq.wcm.api.Page;
import com.day.cq.wcm.api.PageEvent;
import com.day.cq.wcm.api.PageModification;
import com.my.core.impl.constants.EventsConstants;
import com.my.core.impl.constants.GeneralConstants;
import org.apache.sling.api.resource.LoginException;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ResourceResolverFactory;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.event.Event;
import org.osgi.service.event.EventConstants;
import org.osgi.service.event.EventHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Iterator;
import java.util.Map;
import java.util.Objects;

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
    private static final String PAGE_MODIFICATION_LOG_MESSAGE = "Page modified: {} | Modification Type: {}";
    private static final String PROPERTY_MODIFICATION_LOG_MESSAGE = "Key: {}; Value: {};";

    @Reference
    private ResourceResolverFactory resourceResolverFactory;

    @Override
    public void handleEvent(Event event) {
        try (ResourceResolver resourceResolver = resourceResolverFactory.getServiceResourceResolver(getServiceUserParam())) {
            Iterator<PageModification> pageModificationIterator = PageEvent.fromEvent(event).getModifications();
            while (pageModificationIterator.hasNext()) {
                PageModification pageModification = pageModificationIterator.next();

                Resource pageResource = resourceResolver.getResource(pageModification.getPath());
                if (Objects.nonNull(pageResource)) {
                    Page page = pageResource.adaptTo(Page.class);
                    if (Objects.nonNull(page)) {
                        String templatePath = page.getProperties().get(JcrResourceConstants.NT_TEMPLATE, String.class);
                        if (EventsConstants.EVENT_PAGE_TEMPLATE_PATH.equals(templatePath)) {
                            LOGGER.info(PAGE_MODIFICATION_LOG_MESSAGE, pageModification.getPath(), pageModification.getType());
                            pageModification.getEventProperties()
                                    .forEach((key, value) -> LOGGER.info(PROPERTY_MODIFICATION_LOG_MESSAGE, key, value));
                        }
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
