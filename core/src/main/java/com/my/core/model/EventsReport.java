package com.my.core.model;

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
}
