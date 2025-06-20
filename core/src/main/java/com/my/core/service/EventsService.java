package com.my.core.service;

import com.my.core.model.Event;
import com.my.core.model.EventsReportDTO;

import java.time.LocalDateTime;
import java.util.List;

public interface EventsService {

    /**
     * Returns list of current events (ongoing and upcoming) (event end date is after current date (parameter `now`))
     *  and those that were approved (has the property `status` with the value "APPROVED").
     */
    List<Event> getCurrentEvents(LocalDateTime now);

    EventsReportDTO prepareEventsReport();
}
