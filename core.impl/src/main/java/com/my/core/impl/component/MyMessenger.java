package com.my.core.impl.component;

import com.my.core.service.MessageProvider;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.Designate;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

import java.util.List;

@Component
@Designate (ocd = MyMessenger.Config.class)
public class MyMessenger {

    @Reference
    private List<MessageProvider> messageProviders;

    @ObjectClassDefinition (
            name = "My Messenger Configuration",
            description = "Configuration for My Messenger."
    )
    @interface Config {

        @AttributeDefinition (
                name = "Execution Period",
                description = "Period between message fetches in seconds."
        )
        int executionPeriod() default 30;
    }
}
