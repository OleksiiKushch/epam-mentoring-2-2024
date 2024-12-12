package com.my.core.impl.constants;

public class GeneralConstants {

    public static final String SLASH = "/";
    public static final String COLON = ":";
    public static final String UNDERSCORE = "_";
    public static final String DOT = ".";
    public static final String ASTERISK = "*";
    public static final String EQUALS = "=";

    public static final String HTML_EXTENSION = DOT + Extensions.HTML;
    public static final String CATCH_ALL = SLASH + ASTERISK;

    public static class Extensions {
        public static final String HTML = "html";
        public static final String JSON = "json";
    }

    public static class MediaTypes {
        public static final String APPLICATION_JSON = "application/json";
    }

    public static final String ACS_ENSURE_SERVICE_USER_CLASS_NAME = "com.adobe.acs.commons.users.impl.EnsureServiceUser";
    public static final String ACES_ACS_ENSURE_SERVICE_USER_CONFIG_ATTR = "aces";
    public static final String ALLOW_READ_ACES_TEMPLATE = "type=allow;privileges=jcr:read;path=";

    public static final String VALUE_PROPERTY = "value";
    public static final String TEXT_PROPERTY = "text";

}
