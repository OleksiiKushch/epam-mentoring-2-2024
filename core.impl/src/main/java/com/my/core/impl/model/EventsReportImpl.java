package com.my.core.impl.model;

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

    private int unconfiguredEventInfoCount;
    private int completedEventsCount;
    private int ongoingEventsCount;
    private int upcomingEventsCount;
    private int activatedEventPagesCount;
    private int deactivatedEventPagesCount;
    private int neverActivatedEventPagesCount;
    private Map<String, Integer> eventPagesWithEventCount;

    private SearchStrategy searchStrategy;
    private Duration totalSearchTime;

    @PostConstruct
    public void init() {
        EventsReport eventsReport = getEventsService().prepareEventsReport();
        this.unconfiguredEventInfoCount = eventsReport.getUnconfiguredEventInfoCount();
        this.completedEventsCount = eventsReport.getCompletedEventsCount();
        this.ongoingEventsCount = eventsReport.getOngoingEventsCount();
        this.upcomingEventsCount = eventsReport.getUpcomingEventsCount();
        this.activatedEventPagesCount = eventsReport.getActivatedEventPagesCount();
        this.deactivatedEventPagesCount = eventsReport.getDeactivatedEventPagesCount();
        this.neverActivatedEventPagesCount = eventsReport.getNeverActivatedEventPagesCount();
        this.eventPagesWithEventCount = eventsReport.getEventPagesWithEventCount();
        this.searchStrategy = eventsReport.getSearchStrategy();
        this.totalSearchTime = eventsReport.getTotalSearchTime();
    }

    @Override
    public int getUnconfiguredEventInfoCount() {
        return unconfiguredEventInfoCount;
    }

    @Override
    public int getCompletedEventsCount() {
        return completedEventsCount;
    }

    @Override
    public int getOngoingEventsCount() {
        return ongoingEventsCount;
    }

    @Override
    public int getUpcomingEventsCount() {
        return upcomingEventsCount;
    }

    @Override
    public int getActivatedEventPagesCount() {
        return activatedEventPagesCount;
    }

    @Override
    public int getDeactivatedEventPagesCount() {
        return deactivatedEventPagesCount;
    }

    @Override
    public int getNeverActivatedEventPagesCount() {
        return neverActivatedEventPagesCount;
    }

    @Override
    public Map<String, Integer> getEventPagesWithEventCount() {
        return eventPagesWithEventCount;
    }

    @Override
    public SearchStrategy getSearchStrategy() {
        return searchStrategy;
    }

    @Override
    public Duration getTotalSearchTime() {
        return totalSearchTime;
    }

    public EventsService getEventsService() {
        return eventsService;
    }

    public void setUnconfiguredEventInfoCount(int unconfiguredEventInfoCount) {
        this.unconfiguredEventInfoCount = unconfiguredEventInfoCount;
    }

    public void setCompletedEventsCount(int completedEventsCount) {
        this.completedEventsCount = completedEventsCount;
    }

    public void setOngoingEventsCount(int ongoingEventsCount) {
        this.ongoingEventsCount = ongoingEventsCount;
    }

    public void setUpcomingEventsCount(int upcomingEventsCount) {
        this.upcomingEventsCount = upcomingEventsCount;
    }

    public void setActivatedEventPagesCount(int activatedEventPagesCount) {
        this.activatedEventPagesCount = activatedEventPagesCount;
    }

    public void setDeactivatedEventPagesCount(int deactivatedEventPagesCount) {
        this.deactivatedEventPagesCount = deactivatedEventPagesCount;
    }

    public void setNeverActivatedEventPagesCount(int neverActivatedEventPagesCount) {
        this.neverActivatedEventPagesCount = neverActivatedEventPagesCount;
    }

    public void setEventPagesWithEventCount(Map<String, Integer> eventPagesWithEventCount) {
        this.eventPagesWithEventCount = eventPagesWithEventCount;
    }

    public void setSearchStrategy(SearchStrategy searchStrategy) {
        this.searchStrategy = searchStrategy;
    }

    public void setTotalSearchTime(Duration totalSearchTime) {
        this.totalSearchTime = totalSearchTime;
    }

    public void setEventsService(EventsService eventsService) {
        this.eventsService = eventsService;
    }
}
