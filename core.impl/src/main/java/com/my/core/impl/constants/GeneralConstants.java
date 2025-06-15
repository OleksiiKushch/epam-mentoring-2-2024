package com.my.core.impl.constants;

public class GeneralConstants {

    public static final String SLASH = "/";
    public static final String COLON = ":";
    public static final String UNDERSCORE = "_";
    public static final String DOT = ".";
    public static final String COMMA = ",";
    public static final String ASTERISK = "*";
    public static final String EQUALS = "=";

    public static final int FIRST_INDEX = 0;

    public static final String HTML_EXTENSION = DOT + Extensions.HTML;
    public static final String WILDCARD_ANY_SUFFIX = DOT + ASTERISK;
    public static final String WILDCARD_ANY_SEGMENT = SLASH + WILDCARD_ANY_SUFFIX;
    public static final String WILDCARD_ANY_AMOUNT_OF_SEGMENTS = WILDCARD_ANY_SEGMENT + SLASH;

    public static class Extensions {
        public static final String HTML = "html";
        public static final String JSON = "json";
    }

    public static class MediaTypes {
        public static final String APPLICATION_JSON = "application/json";
    }

    public static final String WORKFLOW_JCR_PATH_PAYLOAD_TYPE = "JCR_PATH";

    public static final String STRING_PROPERTY_TYPE = "string"; // TODO: Remove this and use `String.class` instead.

    public static final String ACS_ENSURE_SERVICE_USER_CLASS_NAME = "com.adobe.acs.commons.users.impl.EnsureServiceUser";
    public static final String ACES_ACS_ENSURE_SERVICE_USER_CONFIG_ATTR = "aces";
    public static final String PRINCIPAL_NAME_ACS_ENSURE_SERVICE_USER_CONFIG_ATTR = "principalName";
    public static final String ALLOW_READ_ACES_TEMPLATE = "type=allow;privileges=jcr:read;path=";

    public static final String PREDICATE_NAME_PROPERTY = "predicate.name";
    public static final String WORKFLOW_PROCESS_LABEL_PROPERTY = "process.label";

    public static final String USER_PROFILE_EMAIL_PROPERTY = "profile/email";
    public static final String USER_PROFILE_FAMILY_NAME_PROPERTY = "profile/familyName";
    public static final String USER_PROFILE_GIVEN_NAME_PROPERTY = "profile/givenName";

    public static final String WORKFLOW_PROCESS_ARGUMENTS_PROPERTY = "PROCESS_ARGS";

    public static final String WORKFLOW_STEP_COMMENT_PROPERTY = "comment";

    public static final String CONTENT_ROOT_PATH = "/content";
    public static final String CONF_ROOT_PATH = "/conf";

    public static final String VALUE_PROPERTY = "value";
    public static final String TEXT_PROPERTY = "text";
    public static final String USER_ID_PROPERTY = "userId";

    public static final String AUTHOR_RUN_MODE = "author";

    public static final String ANONYMOUS_USER_ID = "Anonymous";

    public static class JcrObservationEventInfoProperty {
        public static final String BEFORE_VALUE = "beforeValue";
        public static final String AFTER_VALUE = "afterValue";
    }
}
