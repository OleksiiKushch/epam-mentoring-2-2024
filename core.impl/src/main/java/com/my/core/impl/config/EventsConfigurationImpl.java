package com.my.core.impl.config;

import com.my.core.config.EventsConfiguration;
import com.my.core.impl.constants.EventsConstants;
import com.my.core.impl.constants.GeneralConstants;
import com.my.core.impl.filter.RedirectionAfterCreationEventFilter;
import com.my.core.impl.filter.SyncEventsAfterUpdateFilter;
import org.apache.sling.engine.EngineConstants;
import org.osgi.service.cm.ConfigurationAdmin;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Modified;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.Designate;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

import java.io.IOException;
import java.util.Dictionary;
import java.util.Objects;

@Component (service = EventsConfiguration.class, immediate = true)
@Designate (ocd = EventsConfigurationImpl.Configuration.class)
public class EventsConfigurationImpl implements EventsConfiguration {

    private Configuration configuration;

    @Reference
    private ConfigurationAdmin configAdmin;

    @Modified
    @Activate
    protected void activate(Configuration configuration) throws IOException {
        // TODO: Validate configuration attributes, and use default values where possible if they are incorrect (invalid).
        //  `rootPath`
        //   The path should exist, or, if it does not exist, an attempt may be made to prepare (complete) the path
        //   by creating missing segments (recommended node type: `nt:unstructured` or `sling:Folder`).
        //   So, additional validation restrictions:
        //   - Must start with a slash (`/`);
        //   - Cannot end with a slash (`/`), for example, it’s incorrect: `/content/events/`;
        //   - Cannot be empty or blank;
        //   - Check for illegal characters in path;
        //   - Access should be restricted to some protected folders (such as `/libs` or `/apps`);
        //   - Should not be in the root path (`/`), so it should have at least one segment, e.g., `/var`.
        this.configuration = configuration;
        updateRedirectionAfterCreationFilterConfiguration();
        updateSyncEventsAfterUpdateFilterConfiguration();
        updateEnsureServiceUser();
    }

    private void updateRedirectionAfterCreationFilterConfiguration() throws IOException {
        org.osgi.service.cm.Configuration config = configAdmin.getConfiguration(RedirectionAfterCreationEventFilter.class.getName());
        // TODO: add logging
        if (Objects.nonNull(config)) {
            Dictionary<String, Object> properties = config.getProperties();
            if (Objects.nonNull(properties)) {
                properties.put(EngineConstants.SLING_FILTER_PATTERN, configuration.rootPath());
            }
            config.update(properties);
        }
    }

    // TODO: Refactor this to remove duplication (common) code.
    private void updateSyncEventsAfterUpdateFilterConfiguration() throws IOException {
        org.osgi.service.cm.Configuration config = configAdmin.getConfiguration(SyncEventsAfterUpdateFilter.class.getName());
        // TODO: add logging
        if (Objects.nonNull(config)) {
            Dictionary<String, Object> properties = config.getProperties();
            if (Objects.nonNull(properties)) {
                properties.put(EngineConstants.SLING_FILTER_PATTERN, configuration.rootPath() + GeneralConstants.WILDCARD_ANY_SEGMENT);
            }
            config.update(properties);
        }
    }

    private void updateEnsureServiceUser() throws IOException {
        // Without the third argument (String location), which is null, it does not update the configuration as a factory
        // but instead creates a separate configuration.
        org.osgi.service.cm.Configuration config = configAdmin.getFactoryConfiguration(
                GeneralConstants.ACS_ENSURE_SERVICE_USER_CLASS_NAME, EventsConstants.SERVICE_USER, null);
        // TODO: add logging
        if (Objects.nonNull(config)) {
            Dictionary<String, Object> properties = config.getProperties();
            if (Objects.nonNull(properties)) {
                properties.put(GeneralConstants.ACES_ACS_ENSURE_SERVICE_USER_CONFIG_ATTR,
                               GeneralConstants.ALLOW_READ_ACES_TEMPLATE + configuration.rootPath());
                config.update(properties);
            }
        }
    }

    @Override
    public String getRootPath() {
        return configuration.rootPath();
    }

    @ObjectClassDefinition (
            name = "Default Events Service Configuration",
            description = "Configuration for Default Events Service."
    )
    @interface Configuration {

        @AttributeDefinition (
                name = "rootPath",
                description = "Events root node path. " +
                        "Cannot be empty or blank. " +
                        "Path must exist, or create it (recommended node type for segments:`sling:Folder`). " +
                        "Must start with a slash and cannot end with a slash. " +
                        "Cannot be in the root path, it should have at least one segment. " +
                        "Example of valid path and input: `/content/events`"
        )
        String rootPath() default EventsConstants.DEFAULT_EVENTS_ROOT_NODE_PATH;
    }
}
