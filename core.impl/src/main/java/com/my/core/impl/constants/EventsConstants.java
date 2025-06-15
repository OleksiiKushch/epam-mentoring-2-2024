package com.my.core.impl.constants;

public class EventsConstants {

    public static final String NOW_PARAMETER = "now";

    // It's not recommended to make this configurable,
    // because the input field with the `datetime-local` type on the frontend has this exact format,
    // and it's very difficult to change it on the frontend (required hard JavaScript customization).
    public static final String EVENT_DATE_FROMAT = "yyyy-MM-dd'T'HH:mm";

    public static final String EVENT_INFO_DATE_FROMAT = "EEEE, MMMM d 'at' hh:mm a, yyyy";

    public static final String SITE_NAME = "epam-mentoring-2-2024";

    public static final String GENERAL_SERVICE_VENDOR = "EPAM Events";

    public static final String SITE_CONTENT_ROOT_PATH = GeneralConstants.CONTENT_ROOT_PATH + GeneralConstants.SLASH + SITE_NAME;
    public static final String SITE_CONF_ROOT_PATH = GeneralConstants.CONF_ROOT_PATH + GeneralConstants.SLASH + SITE_NAME;

    public static final String DEFAULT_EVENTS_ROOT_NODE_PATH = SITE_CONTENT_ROOT_PATH + "/epamevents/jcr:content";
    public static final String SITE_ETC_EVENTS_ROOT_PATH = "/etc/" + SITE_NAME + "/events";

    public static final String EVENT_PAGE_TEMPLATE_PATH = SITE_CONF_ROOT_PATH + "/settings/wcm/templates/event-page";

    public static final String EPAM_EVENTS_SERVICE_USER = "epameventsserviceuser";
    public static final String EPAM_EVENTS_SERVICE_USER_PRINCIPAL_NAME = "epam-events-service-user";
    public static final String CORE_SERVICE_USER = "coreserviceuser";
    public static final String EPAM_EVENTS_SEARCH_SERVICE_USER = "epameventssearchserviceuser";
    public static final String TAG_MANAGER_SERVICE_USER = "tagmanagerserviceuser";

    public static final String EPM_EVENT = "epm:event";

    public static final String NAME_PROPERTY = "name";
    public static final String START_DATE_PROPERTY = "startDate";
    public static final String END_DATE_PROPERTY = "endDate";
    public static final String PATH_PROPERTY = "path";
    public static final String EVENT_PROPERTY = "event";
    public static final String STATUS_PROPERTY = "status";

    public static final String EMAIL_SUBJECT_PARAM = "subject";
    public static final String EMAIL_SENDER_EMAIL_PARAM = "senderEmail";
    public static final String EMAIL_SENDER_NAME_PARAM = "senderName";
    public static final String EMAIL_RECIPIENT_NAME_PARAM = "recipientName";
    public static final String EMAIL_APPROVER_EMAIL_PARAM = "approverEmail";
    public static final String EMAIL_COMMENT_PARAM = "comment";
    public static final String EMAIL_EVENT_PATH_PARAM = "eventPath";

    public static final String EVENT_RESULT_STATUS_PROPERTY = "resultStatus";
    public static final String EVENT_RESULT_COMMENT_PROPERTY = "resultComment";

    public static final String EVENT_USER_ID_PROPERTY = "userId";

    public static final String APPROVED_STATUS = "APPROVED";
    public static final String REJECTED_STATUS = "REJECTED";

    public static final String WORKFLOW_STEP_RECIPIENTS_PROPERTY = "RECIPIENTS";
    public static final String WORKFLOW_STEP_SUBJECT_PROPERTY = "SUBJECT";
    public static final String WORKFLOW_STEP_SENDER_ID_PROPERTY = "SENDER_ID";

    public static final String EPM_EVENT_NODE_PREDICATE = "epmEventNodePredicate";

    public static final String EVENTS_GROUP_ITEMS_ROOT_NODE_NAME = "events";

    public static final String ROOT_PATH_EVENTS_GROUP_DIALOG_VARIABLE = "eventsRootPath";

    public static final String COMPONENTS_ROOT_PATH = SITE_NAME + "/components/";
    public static final String EVENTSGROUP_COMPONENT_NAME = "eventsgroup";
    public static final String EVENTS_GROUP_RESOURCE_TYPE = COMPONENTS_ROOT_PATH + EVENTSGROUP_COMPONENT_NAME;
    public static final String EVENT_INFO_RESOURCE_TYPE = COMPONENTS_ROOT_PATH + "eventinfo";
    public static final String EVENT_INFO_WITH_IMAGE_RESOURCE_TYPE = COMPONENTS_ROOT_PATH + "eventinfowithimage";

    // Unique identifiers for event listeners (i.e., event topics).
    public static final String LOG_CREATED_EVENT_OSGI_EVENT_TOPIC  = "logCreatedEvent/event";

}
