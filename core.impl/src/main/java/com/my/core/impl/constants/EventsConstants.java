package com.my.core.impl.constants;

public class EventsConstants {

    public static final String NOW_PARAMETER = "now";

    // It's not recommended to make this configurable,
    // because the input field with the `datetime-local` type on the frontend has this exact format,
    // and it's very difficult to change it on the frontend (required hard JavaScript customization).
    public static final String EVENT_DATE_FROMAT = "yyyy-MM-dd'T'HH:mm";

    public static final String EVENT_INFO_DATE_FROMAT = "EEEE, MMMM d 'at' hh:mm a, yyyy";

    public static final String DEFAULT_EVENTS_ROOT_NODE_PATH = "/content/epam-mentoring-2-2024/epamevents/jcr:content";

    public static final String SERVICE_USER = "epameventsserviceuser";
    public static final String EVENTS_SERVICE_USER_PRINCIPAL_NAME = "epam-events-service-user";

    public static final String EPM_EVENT = "epm:event";

    public static final String EPM_EVENT_NODE_PREDICATE = "epmEventNodePredicate";

    public static final String EVENT_NAME_PROPERTY = "name";
    public static final String EVENT_START_DATE_PROPERTY = "startDate";
    public static final String EVENT_END_DATE_PROPERTY = "endDate";

    public static final String EVENTS_GROUP_ITEMS_ROOT_NODE_NAME = "events";

    public static final String ROOT_PATH_EVENTS_GROUP_DIALOG_VARIABLE = "eventsRootPath";

    public static final String EVENTS_GROUP_ITEM_PATH_PROPERTY = "eventPath";
    public static final String EVENTS_GROUP_ITEM_NAME_PROPERTY = "eventName";
    public static final String EVENTS_GROUP_ITEM_START_DATE_PROPERTY = "eventStartDate";
    public static final String EVENTS_GROUP_ITEM_END_DATE_PROPERTY = "eventEndDate";

    public static final String EVENTSGROUP_COMPONENT_NAME = "eventsgroup";
    public static final String EVENTS_GROUP_SLING_RESOURCE_TYPE = "epam-mentoring-2-2024/components/" + EVENTSGROUP_COMPONENT_NAME;
}
