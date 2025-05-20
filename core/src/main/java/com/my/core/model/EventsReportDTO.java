package com.my.core.model;

import com.my.core.service.search.SearchStrategy;

import java.time.Duration;
import java.util.Map;

public class EventsReportDTO {

    private final int unconfiguredEventInfoCount;
    private final int completedEventsCount;
    private final int ongoingEventsCount;
    private final int upcomingEventsCount;
    private final int activatedEventPagesCount;
    private final int deactivatedEventPagesCount;
    private final int neverActivatedEventPagesCount;
    private final Map<String, Integer> eventPagesWithEventCount;
    private final SearchStrategy searchStrategy;
    private final Duration totalSearchTime;

    public EventsReportDTO(
            int unconfiguredEventInfoCount,
            int completedEventsCount,
            int ongoingEventsCount,
            int upcomingEventsCount,
            int activatedEventPagesCount,
            int deactivatedEventPagesCount,
            int neverActivatedEventPagesCount,
            Map<String, Integer> eventPagesWithEventCount,
            SearchStrategy searchStrategy,
            Duration totalSearchTime) {
        this.unconfiguredEventInfoCount = unconfiguredEventInfoCount;
        this.completedEventsCount = completedEventsCount;
        this.ongoingEventsCount = ongoingEventsCount;
        this.upcomingEventsCount = upcomingEventsCount;
        this.activatedEventPagesCount = activatedEventPagesCount;
        this.deactivatedEventPagesCount = deactivatedEventPagesCount;
        this.neverActivatedEventPagesCount = neverActivatedEventPagesCount;
        this.eventPagesWithEventCount = eventPagesWithEventCount;
        this.searchStrategy = searchStrategy;
        this.totalSearchTime = totalSearchTime;
    }

    public int getUnconfiguredEventInfoCount() {
        return unconfiguredEventInfoCount;
    }

    public int getCompletedEventsCount() {
        return completedEventsCount;
    }

    public int getOngoingEventsCount() {
        return ongoingEventsCount;
    }

    public int getUpcomingEventsCount() {
        return upcomingEventsCount;
    }

    public int getActivatedEventPagesCount() {
        return activatedEventPagesCount;
    }

    public int getDeactivatedEventPagesCount() {
        return deactivatedEventPagesCount;
    }

    public int getNeverActivatedEventPagesCount() {
        return neverActivatedEventPagesCount;
    }

    public Map<String, Integer> getEventPagesWithEventCount() {
        return eventPagesWithEventCount;
    }

    public SearchStrategy getSearchStrategy() {
        return searchStrategy;
    }

    public Duration getTotalSearchTime() {
        return totalSearchTime;
    }
}
