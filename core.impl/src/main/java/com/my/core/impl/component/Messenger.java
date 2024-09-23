package com.my.core.impl.component;

import com.my.core.service.MessageProvider;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Deactivate;
import org.osgi.service.component.annotations.Modified;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.component.annotations.ReferenceCardinality;
import org.osgi.service.component.annotations.ReferencePolicyOption;
import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.Designate;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Uses message providers to receive messages and log them.
 */
@Component (immediate = true)
@Designate (ocd = Messenger.Configuration.class)
public class Messenger {

    private static final Logger LOGGER = LoggerFactory.getLogger(Messenger.class);

    private static final String COMPONENT_ACTIVATE_LOG_MESSAGE = "Component activated successfully. Messenger scheduler has started.";
    private static final String COMPONENT_DEACTIVATE_LOG_MESSAGE = "Component deactivated successfully. Messenger scheduler has stopped.";
    private static final String NO_MESSAGE_PROVIDER_LOG_MESSAGE = "No Message Provider services are bound.";
    private static final String RECEIVED_MESSAGE_LOG_MESSAGE = "Received message ({}): {}";

    private static final int DEFAULT_EXECUTION_PERIOD = 30;
    private static final int SHEDULER_INITIAL_DELAY = 0;

    @Reference(cardinality = ReferenceCardinality.MULTIPLE, policyOption = ReferencePolicyOption.GREEDY)
    private List<MessageProvider> messageProviders;

    private ScheduledExecutorService executor;

    @Activate
    @Modified
    protected void activate(Configuration configuration) {
        if (messageProviders.isEmpty()) {
            LOGGER.error(NO_MESSAGE_PROVIDER_LOG_MESSAGE);
            return;
        }
        startExecuting(configuration.executionPeriod());
    }

    @Deactivate
    protected void deactivate() {
        stopExecuting();
        LOGGER.debug(COMPONENT_DEACTIVATE_LOG_MESSAGE);
    }

    private void startExecuting(int executionPeriod) {
        executor = Executors.newSingleThreadScheduledExecutor();
        executor.scheduleWithFixedDelay(this::executeProviders, SHEDULER_INITIAL_DELAY, executionPeriod, TimeUnit.SECONDS);
        LOGGER.debug(COMPONENT_ACTIVATE_LOG_MESSAGE);
    }

    private void stopExecuting() {
        if (Objects.nonNull(executor) && !executor.isShutdown()) {
            executor.shutdownNow();
        }
    }

    private void executeProviders() {
        for (MessageProvider provider : messageProviders) {
            LOGGER.info(RECEIVED_MESSAGE_LOG_MESSAGE, provider.getClass().getSimpleName(), provider.getMessage());
        }
    }

    @ObjectClassDefinition (
            name = "My Messenger Configuration",
            description = "Configuration for My Messenger."
    )
    @interface Configuration {

        @AttributeDefinition (
                name = "Execution Period",
                description = "Period between message fetches in seconds."
        )
        int executionPeriod() default DEFAULT_EXECUTION_PERIOD;
    }
}
