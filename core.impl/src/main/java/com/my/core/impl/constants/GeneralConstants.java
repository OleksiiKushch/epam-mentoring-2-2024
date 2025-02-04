package com.my.core.impl.constants;

public class GeneralConstants {

    public static final String SLASH = "/";
    public static final String COLON = ":";
    public static final String UNDERSCORE = "_";
    public static final String DOT = ".";
    public static final String ASTERISK = "*";
    public static final String EQUALS = "=";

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

    public static class QueryBuilder {
        public static final String P_LIMIT_PARAM = "p.limit";
        public static final String TYPE_PARAM = "type";
        public static final String PATH_PARAM = "path";
        public static final String PROPERTY_PARAM = "property";
        public static final String PROPERTY_VALUE_PARAM = "property.value";

        public static final String UNLIMITED = "-1";
    }

    public static class DefaultSlingPostServlet {
        public static final String OPERATION_PARAM = ":operation";
        public static final String REDIRECT_PARAM = ":redirect";
    }

    public static final String ACS_ENSURE_SERVICE_USER_CLASS_NAME = "com.adobe.acs.commons.users.impl.EnsureServiceUser";
    public static final String ACES_ACS_ENSURE_SERVICE_USER_CONFIG_ATTR = "aces";
    public static final String PRINCIPAL_NAME_ACS_ENSURE_SERVICE_USER_CONFIG_ATTR = "principalName";
    public static final String ALLOW_READ_ACES_TEMPLATE = "type=allow;privileges=jcr:read;path=";

    public static final String PREDICATE_NAME_PROPERTY = "predicate.name";

    public static final String SLING_RESOURCE_TYPE_PROPERTY = "sling:resourceType";

    public static final String CONTENT_ROOT_PATH = "/content";

    public static final String VALUE_PROPERTY = "value";
    public static final String TEXT_PROPERTY = "text";

}
