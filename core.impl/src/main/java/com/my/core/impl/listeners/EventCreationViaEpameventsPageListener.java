package com.my.core.impl.listeners;

import com.my.core.impl.constants.EventsConstants;
import com.my.core.impl.constants.GeneralConstants;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.event.Event;
import org.osgi.service.event.EventConstants;
import org.osgi.service.event.EventHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Handle events that were created using the form under the following page: `/content/epam-mentoring-2-2024/epamevents.html`.
 */
@Component (
        service = EventHandler.class,
        immediate = true,
        property = {
                EventConstants.EVENT_TOPIC + GeneralConstants.EQUALS + EventsConstants.LOG_CREATED_EVENT_OSGI_EVENT_TOPIC,
        }
)
public class EventCreationViaEpameventsPageListener implements EventHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(EventCreationViaEpameventsPageListener.class);

    private static final String CREATE_EVENT_LOG_MESSAGE =
            "Create new Event. Node created at path: {}; Event Name: {} | Event Start Date: {} | Event End Date: {}";

    @Override
    public void handleEvent(Event event) {
        LOGGER.info(CREATE_EVENT_LOG_MESSAGE,
                    event.getProperty(EventsConstants.PATH_PROPERTY),
                    event.getProperty(EventsConstants.NAME_PROPERTY),
                    event.getProperty(EventsConstants.START_DATE_PROPERTY),
                    event.getProperty(EventsConstants.END_DATE_PROPERTY));
    }
}
