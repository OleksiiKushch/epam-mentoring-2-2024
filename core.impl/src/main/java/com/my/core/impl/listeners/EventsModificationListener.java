package com.my.core.impl.listeners;

import com.my.core.impl.constants.EventsConstants;
import com.my.core.impl.service.DefaultEventsService;
import org.apache.sling.api.resource.LoginException;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ResourceResolverFactory;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Deactivate;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.jcr.RepositoryException;
import javax.jcr.Session;
import javax.jcr.observation.Event;
import javax.jcr.observation.EventIterator;
import javax.jcr.observation.EventListener;
import javax.jcr.observation.ObservationManager;
import java.util.Map;
import java.util.Objects;

@Component (service = EventListener.class, immediate = true)
public class EventsModificationListener implements EventListener {

    private static final Logger LOGGER = LoggerFactory.getLogger(DefaultEventsService.class);

    private static final String ACTIVATING_LOG_MSG = "Activating the {}";
    private static final String ERROR_ACTIVATING_LOG_MSG = "Error activating {}";
    private static final String ERROR_DEACTIVATING_LOG_MSG = "Error deactivating {}";
    private static final String EVENT_OCCURRED_LOG_MSG = "Modification event occurred for \"{}\" node at path: {}";
    private static final String ERROR_PROCESSION_LOG_MSG = "Error processing JCR event";

    private static final String TARGET_PATH = "/";
    private static final boolean IS_DEEP = true;
    private static final String[] UUID_S_OF_IGNORED_NODES = null;
    private static final String[] NODE_TYPES = new String[] { EventsConstants.EPM_EVENT };
    private static final boolean IS_NO_LOCAL = false;

    @Reference
    private ResourceResolverFactory resourceResolverFactory;

    private Session session;

    @Activate
    protected void activate() throws RepositoryException, LoginException {
        try (ResourceResolver resourceResolver = resourceResolverFactory.getServiceResourceResolver(getServiceUserParam())) {
            session = resourceResolver.adaptTo(Session.class);
            if (Objects.nonNull(session)) {
                ObservationManager observationManager = session.getWorkspace().getObservationManager();
                observationManager.addEventListener(
                        this,
                        Event.NODE_ADDED | Event.NODE_REMOVED | Event.PROPERTY_CHANGED,
                        TARGET_PATH,
                        IS_DEEP,
                        UUID_S_OF_IGNORED_NODES,
                        NODE_TYPES,
                        IS_NO_LOCAL
                );
                LOGGER.info(ACTIVATING_LOG_MSG, EventsModificationListener.class.getSimpleName());
            }
        } catch (LoginException exception) {
            LOGGER.error(ERROR_ACTIVATING_LOG_MSG, EventsModificationListener.class.getSimpleName(), exception);
        }
    }

    @Deactivate
    private void deactivate() {
        if (Objects.nonNull(session)) {
            try {
                ObservationManager observationManager = session.getWorkspace().getObservationManager();
                observationManager.removeEventListener(this);
                session.logout();
            } catch (RepositoryException exception) {
                LOGGER.error(ERROR_DEACTIVATING_LOG_MSG, EventsModificationListener.class.getSimpleName(), exception);
            }
        }
    }

    @Override
    public void onEvent(EventIterator eventIterator) {
        while (eventIterator.hasNext()) {
            Event event = eventIterator.nextEvent();
            try {
                LOGGER.info(EVENT_OCCURRED_LOG_MSG, EventsConstants.EPM_EVENT, event.getPath());
            } catch (RepositoryException exception) {
                LOGGER.error(ERROR_PROCESSION_LOG_MSG, exception);
            }
        }
    }

    private Map<String, Object> getServiceUserParam() {
        return Map.of(ResourceResolverFactory.SUBSERVICE, EventsConstants.SERVICE_USER);
    }
}
