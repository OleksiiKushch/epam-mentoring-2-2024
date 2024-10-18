package com.my.core.impl.constants;

public class GeneralConstants {

    public static final String SLASH = "/";
    public static final String COLON = ":";
    public static final String UNDERSCORE = "_";
    public static final String EQUAL_SIGN = "=";
    public static final String DOT = ".";
    public static final String ASTERISK = "*";

    public static final String HTML_EXTENSION = DOT + Extensions.HTML;
    public static final String CATCH_ALL = SLASH + ASTERISK;

    public static class Extensions {
        public static final String HTML = "html";
        public static final String JSON = "json";
    }

    public static class MediaTypes {
        public static final String APPLICATION_JSON = "application/json";
    }

    public static class Selectors {
        public static final String RTL = "rtl";
        public static final String PREVIEW = "preview";
    }
}
