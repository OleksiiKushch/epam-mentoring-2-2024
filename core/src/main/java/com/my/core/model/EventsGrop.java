package com.my.core.model;

import java.util.List;

public interface EventsGrop {   // TODO: Correct name: `EventsGroup`

    String getTitle();
    String getDescription();
    List<EventFromGroupInfo> events();  // TODO: rename to `getEvents`
}
