package com.my.core.impl.jobs;

import com.my.core.impl.constants.GeneralConstants;
import com.my.core.model.EventsReportDTO;
import com.my.core.service.EventsService;
import org.apache.sling.event.jobs.Job;
import org.apache.sling.event.jobs.consumer.JobConsumer;
import org.osgi.framework.Constants;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.stream.Collectors;

@Component (
        service = JobConsumer.class,
        immediate = true,
        property = {
                Constants.SERVICE_DESCRIPTION + GeneralConstants.EQUALS + "Log Events Report Job",
                JobConsumer.PROPERTY_TOPICS + GeneralConstants.EQUALS + LogEventsReportJob.TOPIC
        }
)
public class LogEventsReportJob implements JobConsumer {

    public static final String TOPIC = "logEventsReport/job";

    private static final Logger LOGGER = LoggerFactory.getLogger(LogEventsReportJob.class);

    private static final String MAIN_INDENTATION = "\n\t";
    private static final String INDENTATION_EVENT_PAGES_WITH_EVENT_COUNT = MAIN_INDENTATION + "\t";
    private static final String EVENT_PAGES_WITH_EVENT_COUNT_ENTRY_DELIMETER = " - ";

    private static final String REPORT_LOG = "Event Report (search strategy: {}; total search time in milliseconds: {} ms):" +
            MAIN_INDENTATION + "Number of unconfigured Event Info components and its descendants: {}" +
            MAIN_INDENTATION + "Number of COMPLETED Events: {}" +
            MAIN_INDENTATION + "Number of ONGOING Events: {}" +
            MAIN_INDENTATION + "Number of UPCOMING Events: {}" +
            MAIN_INDENTATION + "Number of ACTIVATED pages based on the Event Page template: {}" +
            MAIN_INDENTATION + "Number of DEACTIVATED pages based on the Event Page template: {}" +
            MAIN_INDENTATION + "Number of NEVER ACTIVATED pages based on the Event Page template: {}" +
            MAIN_INDENTATION + "Number of pages based on the Event Page template and with the following Event (ID): " +
            INDENTATION_EVENT_PAGES_WITH_EVENT_COUNT + "{}";
    private static final String NO_EVENTS_LOG = "No Events found in the system!";

    @Reference
    private EventsService eventsService;

    @Override
    public JobResult process(Job job) {
        EventsReportDTO result = eventsService.prepareEventsReport();
        LOGGER.info(REPORT_LOG, result.getSearchStrategy(), result.getTotalSearchTime().toMillis(),
                    result.getUnconfiguredEventInfoCount(),
                    result.getCompletedEventsCount(),
                    result.getOngoingEventsCount(),
                    result.getUpcomingEventsCount(),
                    result.getActivatedEventPagesCount(),
                    result.getDeactivatedEventPagesCount(),
                    result.getNeverActivatedEventPagesCount(),
                    formLogMsgForEventPagesWithEventCount(result.getEventPagesWithEventCount()));
        return JobConsumer.JobResult.OK;
    }

    private String formLogMsgForEventPagesWithEventCount(Map<String, Integer> map) {
        if (map.isEmpty()) {
            return NO_EVENTS_LOG;
        }
        return map.entrySet().stream()
                .map(this::formatEntry)
                .collect(Collectors.joining(INDENTATION_EVENT_PAGES_WITH_EVENT_COUNT));
    }

    private String formatEntry(Map.Entry<String, Integer> entry) {
        return entry.getValue() + EVENT_PAGES_WITH_EVENT_COUNT_ENTRY_DELIMETER + entry.getKey();
    }
}
