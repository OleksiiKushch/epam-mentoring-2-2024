package com.my.core.impl.activator;

import org.osgi.framework.BundleActivator;
import org.osgi.framework.BundleContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CoreImplBundleActivator implements BundleActivator {

    private static final Logger LOGGER = LoggerFactory.getLogger(CoreImplBundleActivator.class);

    private static final String START_BUNDLE_LOG_MESSAGE = "Starting bundle: {}";
    private static final String STOP_BUNDLE_LOG_MESSAGE = "Stopping bundle: {}";

    public void start(BundleContext context) {
        LOGGER.debug(START_BUNDLE_LOG_MESSAGE, context.getBundle().getSymbolicName());
    }

    public void stop(BundleContext context) {
        LOGGER.debug(STOP_BUNDLE_LOG_MESSAGE, context.getBundle().getSymbolicName());
    }
}
