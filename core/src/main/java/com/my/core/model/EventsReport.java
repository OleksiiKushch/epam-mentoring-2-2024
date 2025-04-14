package com.my.core.model;

import com.my.core.service.search.SearchServiceFactory;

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

    SearchServiceFactory.SearchStrategy getSearchStrategy();
    Duration getTotalSearchTime();
}
