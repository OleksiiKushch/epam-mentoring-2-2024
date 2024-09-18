package com.my.core.impl.service;

import com.my.core.service.MessageProvider;
import org.apache.commons.lang3.ArrayUtils;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.ConfigurationPolicy;
import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.Designate;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

import java.util.Random;

@Component (
        service = MessageProvider.class,
        immediate = true,
        configurationPolicy = ConfigurationPolicy.REQUIRE
)
@Designate (ocd = InternalMessageProvider.Config.class)
public class InternalMessageProvider implements MessageProvider {

    private String[] messages;
    private Random random;

    @Activate
    protected void activate(Config config) {
        this.messages = config.phrases();
        this.random = new Random(config.randomSeed());
    }

    @Override
    public String getMessage() {
        if (ArrayUtils.isNotEmpty(messages)) {
            return messages[random.nextInt(messages.length)];
        }
        return "No messages configured.";
    }

    @ObjectClassDefinition (
            name = "Internal Message Provider Configuration",
            description = "Configuration for Internal Message Provider."
    )
    @interface Config {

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
