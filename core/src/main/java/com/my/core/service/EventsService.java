package com.my.core.service;

import com.my.core.model.Event;

import java.time.LocalDateTime;
import java.util.List;

public interface EventsService {

    List<Event> getCurrentEvents(LocalDateTime now);
}
