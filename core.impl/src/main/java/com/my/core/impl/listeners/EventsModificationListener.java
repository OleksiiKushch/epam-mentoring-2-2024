package com.my.core.impl.listeners;

import com.my.core.impl.constants.EventsConstants;
import com.my.core.impl.constants.GeneralConstants;
import com.my.core.impl.utils.JcrUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.jackrabbit.JcrConstants;
import org.apache.jackrabbit.api.observation.JackrabbitEventFilter;
import org.apache.jackrabbit.api.observation.JackrabbitObservationManager;
import org.apache.sling.jcr.api.SlingRepository;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Deactivate;
import org.osgi.service.component.annotations.Modified;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.jcr.RepositoryException;
import javax.jcr.Session;
import javax.jcr.Workspace;
import javax.jcr.observation.Event;
import javax.jcr.observation.EventIterator;
import javax.jcr.observation.EventListener;
import java.util.Map;
import java.util.Objects;

@Component (
        service = EventListener.class,
        immediate = true
        // TODO: The `@Activate` method with `immediate = true` runs before the config file with the required user service is applied,
        //  so it cannot get a session using `slingRepository.loginService` on the first build (deploy).
        //  Investigate how this can be fixed.
)
public class EventsModificationListener implements EventListener {

    private static final Logger LOGGER = LoggerFactory.getLogger(EventsModificationListener.class);

    private static final String SUCCESSFULLY_ACTIVATING_LOG_MSG = "Successfully activating the {}";
    private static final String SUCCESSFULLY_DEACTIVATING_LOG_MSG = "Successfully deactivating the {}";
    private static final String ERROR_ACTIVATING_LOG_MSG = "Error activating {}";
    private static final String ERROR_DEACTIVATING_LOG_MSG = "Error deactivating {}";
    private static final String EVENT_OCCURRED_LOG_MSG = "Modification event occurred (type: {}, user: {}) for '{}' node at path: {}. {}";
    private static final String PROPERTY_CHANGE_DETAILS_STRING_FORMAT = "Details: Property changes - Before: '%s', After: '%s'";
    private static final String ERROR_PROCESSION_LOG_MSG = "Error processing JCR event";

    private static final String TARGET_PATH = "/";
    private static final int EVENT_TYPES = Event.NODE_ADDED | Event.NODE_REMOVED | Event.PROPERTY_CHANGED;
    private static final boolean IS_DEEP = true;
    private static final boolean IS_NO_EXTERNAL = true;
    private static final boolean IS_NO_LOCAL = false;

    @Reference
    private SlingRepository slingRepository;

    private Session session;
    private JackrabbitObservationManager jackrabbitObservationManager;

    @Activate
    @Modified
    protected void activate() {
        try {
            // For some reason, it does not work (the listener does not handle events) when we get the Session by
            // adapting the Resource Resolver (obtaining it with the Resource Resolver Factory using
            // the `getServiceResourceResolver` method and the same service user). TODO: Investigate why.
            session = slingRepository.loginService(EventsConstants.CORE_SERVICE_USER, null);
            if (Objects.nonNull(session)) {
                JackrabbitEventFilter jackrabbitEventFilter = new JackrabbitEventFilter()
                        // Cannot use `nodeTypeNames` (Node Types property) and don't set it to `epm:event`, because this applies to the parent.
                        // And if it works when a property changes (`Event.PROPERTY_CHANGED`), that's because the parent of
                        // the property is the node that contains it (for example, an Event node with the type (`jcr:primaryType`) `epm:event`).
                        // But in the case of creating/adding (`Event.NODE_ADDED`) or deleting (`Event.NODE_REMOVED`) a node,
                        // this won't work because here the parent is the parent node, and we can't guarantee a specific type (`jcr:primaryType`) for
                        // the parent node of an Event (a node with the type (`jcr:primaryType`) `epm:event`).
                        .setAbsPath(TARGET_PATH)
                        .setEventTypes(EVENT_TYPES)
                        .setIsDeep(IS_DEEP)
                        .setNoExternal(IS_NO_EXTERNAL)
                        .setNoLocal(IS_NO_LOCAL);
                Workspace workspace = session.getWorkspace();
                if (Objects.nonNull(workspace)) {   // Is it required? If yes, add a log if it is null.
                    jackrabbitObservationManager = (JackrabbitObservationManager) workspace.getObservationManager();
                    if (Objects.nonNull(jackrabbitObservationManager)) {    // Is it required? If yes, add a log if it is null.
                        jackrabbitObservationManager.addEventListener(this, jackrabbitEventFilter);
                        LOGGER.info(SUCCESSFULLY_ACTIVATING_LOG_MSG, EventsModificationListener.class.getSimpleName());
                    }
                }
            }
        } catch (RepositoryException exception) {
            LOGGER.error(ERROR_ACTIVATING_LOG_MSG, EventsModificationListener.class.getSimpleName(), exception);
            if (Objects.nonNull(session) && session.isLive()) {
                session.logout();   // Is it required? If yes, add a log.
            }
        }
    }

    @Deactivate
    protected void deactivate() {
        if (Objects.nonNull(session) && session.isLive()) {
            try {
                if ((Objects.nonNull(jackrabbitObservationManager))) {  // Is it required? If yes, add a log if it is null.
                    jackrabbitObservationManager.removeEventListener(this);
                    LOGGER.info(SUCCESSFULLY_DEACTIVATING_LOG_MSG, EventsModificationListener.class.getSimpleName());
                }
            } catch (RepositoryException exception) {
                LOGGER.error(ERROR_DEACTIVATING_LOG_MSG, EventsModificationListener.class.getSimpleName(), exception);
            } finally {
                session.logout();   // Is it required? If yes, add a log.
            }
        }
    }

    @Override
    public void onEvent(EventIterator eventIterator) {
        while (eventIterator.hasNext()) {
            Event event = eventIterator.nextEvent();
            try {
                if (EventsConstants.EPM_EVENT.equals(event.getInfo().get(JcrConstants.JCR_PRIMARYTYPE))) {
                    LOGGER.info(EVENT_OCCURRED_LOG_MSG, JcrUtils.eventTypeNames.get(event.getType()), event.getUserID(),
                                EventsConstants.EPM_EVENT, event.getPath(), formDetailsForLogIfChangedProperty(event));
                }
            } catch (RepositoryException exception) {
                LOGGER.error(ERROR_PROCESSION_LOG_MSG, exception);
            }
        }
    }

    private String formDetailsForLogIfChangedProperty(Event event) throws RepositoryException {
        if (event.getType() == Event.PROPERTY_CHANGED) {
            Map<?, ?> info = event.getInfo();
            String beforeValue = (String) info.get(GeneralConstants.JcrObservationEventInfoProperty.BEFORE_VALUE);
            String afterValue = (String) info.get(GeneralConstants.JcrObservationEventInfoProperty.AFTER_VALUE);
            return String.format(PROPERTY_CHANGE_DETAILS_STRING_FORMAT, beforeValue, afterValue);
        }
        return StringUtils.EMPTY;
    }
}
