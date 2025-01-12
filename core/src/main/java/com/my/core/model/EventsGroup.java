package com.my.core.model;

import java.util.List;

public interface EventsGroup {

    String getTitle();
    String getDescription();
    List<EventFromGroupInfo> getEvents();
}
