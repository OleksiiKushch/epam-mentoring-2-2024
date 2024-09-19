package com.my.core.impl.service;

import com.my.core.service.MessageProvider;
import org.apache.commons.lang3.ArrayUtils;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.ConfigurationPolicy;
import org.osgi.service.component.annotations.Modified;
import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.Designate;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Random;

@Component (
        service = MessageProvider.class,
        immediate = true,
        configurationPolicy = ConfigurationPolicy.REQUIRE,
        configurationPid = "com.my.core.impl.service.InternalMessageProvider.config~epam-mentoring-2-2024.internal"
)
@Designate (ocd = InternalMessageProvider.Configuration.class)
public class InternalMessageProvider implements MessageProvider {

    private static final Logger LOGGER = LoggerFactory.getLogger(InternalMessageProvider.class);

    private static final String DEFAULT_MESSAGE_USED_WARN_LOG_MSG = "Default message used.";
    private static final String NO_MESSAGES_CONFIGURED_ERR_LOG_MSG = "No messages configured.";

    private static final String DEFAULT_MESSAGE = "Some default message for the Internal Message Provider.";

    private String[] messages;
    private Random random;

    @Activate
    @Modified
    protected void activate(Configuration configuration) {
        this.messages = configuration.phrases();
        this.random = new Random(configuration.randomSeed());
    }

    @Override
    public String getMessage() {
        if (ArrayUtils.isEmpty(messages)) {
            LOGGER.error(NO_MESSAGES_CONFIGURED_ERR_LOG_MSG);
            LOGGER.warn(DEFAULT_MESSAGE_USED_WARN_LOG_MSG);
            return DEFAULT_MESSAGE;
        }
        return messages[random.nextInt(messages.length)];
    }

    @ObjectClassDefinition (
            name = "Internal Message Provider Configuration",
            description = "Configuration for Internal Message Provider."
    )
    @interface Configuration {

        @AttributeDefinition (
                name = "Phrases",
                description = "Possible phrases to return."
        )
        String[] phrases() default {
            "Hello, World!",
            "How are you?"
        };

        @AttributeDefinition (
                name = "Random Seed",
                description = "Seed number for randomizer."
        )
        long randomSeed() default 42L;
    }
}
