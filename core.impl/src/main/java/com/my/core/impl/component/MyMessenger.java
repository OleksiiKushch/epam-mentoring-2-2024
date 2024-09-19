package com.my.core.impl.component;

import com.my.core.service.MessageProvider;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Deactivate;
import org.osgi.service.component.annotations.Modified;
import org.osgi.service.component.annotations.Reference;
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

@Component (immediate = true)
@Designate (ocd = MyMessenger.Configuration.class)
public class MyMessenger {

    private static final Logger LOGGER = LoggerFactory.getLogger(MyMessenger.class);

    private static final String NO_MESSAGE_PROVIDER_ERR_LOG_MSG = "No Message Provider services are bound.";
    private static final String RECEIVED_MESSAGE_LOG_MSG = "Received message ({}): {}";

    private static final int SHEDULER_INITIAL_DELAY = 0;

    @Reference
    private List<MessageProvider> messageProviders;

    private ScheduledExecutorService executor;

    @Activate
    @Modified
    protected void activate(Configuration configuration) {
        if (messageProviders.isEmpty()) {
            LOGGER.error(NO_MESSAGE_PROVIDER_ERR_LOG_MSG);
            return;
        }
        startExecuting(configuration.executionPeriod());
    }

    @Deactivate
    protected void deactivate() {
        stopExecuting();
    }

    private void startExecuting(int executionPeriod) {
        executor = Executors.newSingleThreadScheduledExecutor();
        executor.scheduleWithFixedDelay(this::executeProviders, SHEDULER_INITIAL_DELAY, executionPeriod, TimeUnit.SECONDS);
    }

    private void stopExecuting() {
        if (Objects.nonNull(executor)) {
            executor.shutdownNow();
        }
    }

    private void executeProviders() {
        for (MessageProvider provider : messageProviders) {
            String message = provider.getMessage();
            LOGGER.info(RECEIVED_MESSAGE_LOG_MSG, provider.getClass().getSimpleName(), message);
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
        int executionPeriod() default 30;
    }
}
