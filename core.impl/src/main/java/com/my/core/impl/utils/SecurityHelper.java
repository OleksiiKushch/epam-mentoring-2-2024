package com.my.core.impl.utils;

import org.apache.sling.api.resource.LoginException;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ResourceResolverFactory;

import java.util.HashMap;
import java.util.Map;

public final class SecurityHelper {

    private SecurityHelper() {}

    public static ResourceResolver getServiceResourceResolver(ResourceResolverFactory resolverFactory, String serviceName) throws LoginException {
        return resolverFactory.getServiceResourceResolver(prepareAuthorizationParams(serviceName));
    }

    private static Map<String, Object> prepareAuthorizationParams(String serviceName) {
        Map<String, Object> params = new HashMap<>();
        params.put(ResourceResolverFactory.SUBSERVICE, serviceName);
        return params;
    }
}
