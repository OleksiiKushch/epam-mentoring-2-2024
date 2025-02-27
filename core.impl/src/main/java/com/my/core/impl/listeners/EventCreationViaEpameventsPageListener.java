package com.my.core.impl.listeners;

import com.my.core.impl.constants.EventsConstants;
import com.my.core.impl.constants.GeneralConstants;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.event.Event;
import org.osgi.service.event.EventConstants;
import org.osgi.service.event.EventHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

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
            "Create new event. Node created at path: {}; Event Name: {} | Event Start Date: {} | Event End Date: {}";

    @Override
    public void handleEvent(Event event) {
        String eventName = (String) event.getProperty(EventsConstants.NAME_PROPERTY);
        String eventStartDate = (String) event.getProperty(EventsConstants.NAME_PROPERTY);
        String eventEndDate = (String) event.getProperty(EventsConstants.NAME_PROPERTY);
        String nodePath = (String) event.getProperty(EventsConstants.PATH_PROPERTY);
        LOGGER.info(CREATE_EVENT_LOG_MESSAGE, nodePath, eventName, eventStartDate, eventEndDate);
    }
}
