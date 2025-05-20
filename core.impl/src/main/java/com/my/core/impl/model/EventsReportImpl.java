package com.my.core.impl.model;

import com.my.core.model.EventsReportDTO;
import com.my.core.model.EventsReport;
import com.my.core.service.EventsService;
import com.my.core.service.search.SearchStrategy;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.OSGiService;

import javax.annotation.PostConstruct;
import java.time.Duration;
import java.util.Map;

@Model (adaptables = Resource.class, adapters = EventsReport.class)
public class EventsReportImpl implements EventsReport {

    @OSGiService
    private EventsService eventsService;

    private EventsReportDTO eventsReportDTO;

    @PostConstruct
    public void init() {
        eventsReportDTO = getEventsService().prepareEventsReport();
    }

    @Override
    public int getUnconfiguredEventInfoCount() {
        return eventsReportDTO.getUnconfiguredEventInfoCount();
    }

    @Override
    public int getCompletedEventsCount() {
        return eventsReportDTO.getCompletedEventsCount();
    }

    @Override
    public int getOngoingEventsCount() {
        return eventsReportDTO.getOngoingEventsCount();
    }

    @Override
    public int getUpcomingEventsCount() {
        return eventsReportDTO.getUpcomingEventsCount();
    }

    @Override
    public int getActivatedEventPagesCount() {
        return eventsReportDTO.getActivatedEventPagesCount();
    }

    @Override
    public int getDeactivatedEventPagesCount() {
        return eventsReportDTO.getDeactivatedEventPagesCount();
    }

    @Override
    public int getNeverActivatedEventPagesCount() {
        return eventsReportDTO.getNeverActivatedEventPagesCount();
    }

    @Override
    public Map<String, Integer> getEventPagesWithEventCount() {
        return eventsReportDTO.getEventPagesWithEventCount();
    }

    @Override
    public SearchStrategy getSearchStrategy() {
        return eventsReportDTO.getSearchStrategy();
    }

    @Override
    public Duration getTotalSearchTime() {
        return eventsReportDTO.getTotalSearchTime();
    }

    public EventsService getEventsService() {
        return eventsService;
    }
}
