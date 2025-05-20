package com.my.core.model;

import com.my.core.service.search.SearchStrategy;

import java.time.Duration;
import java.util.Map;

public interface EventsReport {

    int getUnconfiguredEventInfoCount();
    int getCompletedEventsCount();
    int getOngoingEventsCount();
    int getUpcomingEventsCount();
    int getActivatedEventPagesCount();
    int getDeactivatedEventPagesCount();
    int getNeverActivatedEventPagesCount();
    Map<String, Integer> getEventPagesWithEventCount();

    SearchStrategy getSearchStrategy();
    Duration getTotalSearchTime();
}
