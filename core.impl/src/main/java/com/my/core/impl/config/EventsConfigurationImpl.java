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
import java.util.Hashtable;
import java.util.Map;
import java.util.Objects;

/**
 * <p>
 * This configuration was previously created to allow changing the events root path property through the OSGi configuration web console (admin) at runtime.
 * Since this property depends on settings from other configurations, changing it requires updating the related properties in those configurations as well.
 * This implementation automates that process.
 * </p>
 * <p>
 * This approach is not a best practice because modifying OSGi configurations at runtime is not recommended.
 * For example, in the cloud environment (AEMaaCS), it is generally not possible.
 * </p>
 * <p>
 * A generally better approach is to create (or use an existing) configuration file in the project (`apps/<site>/osgiconfig`) for each dependent configuration
 * and manage it manually. For example, if you need to change the events root path, you must update the related properties in each dependent configuration.
 * </p>
 * <p>
 * <b>Important:</b> The following classes (see also) cannot be updated via a configuration file because their configurations are always overridden.
 * If you need to set additional properties for these configurations, you must add them in this class using the corresponding methods.
 * For example, the method `updateEnsureServiceUser` updates the configuration for `EnsureServiceUser`.
 * Besides updating the target property (`aces`), it also updates another property, `principalName`, which is used in another function.
 * In this example, `principalName` is required for the function, but this is not always the case. Sometimes, it may only be needed for a separate functionality.
 * </p>
 * @see     com.my.core.impl.filter.RedirectionAfterCreationEventFilter
 * @see     com.my.core.impl.filter.SyncEventsAfterUpdateFilter
 * @see     <a href="https://github.com/Adobe-Consulting-Services/acs-aem-commons/blob/master/bundle/src/main/java/com/adobe/acs/commons/users/impl/EnsureServiceUser.java">EnsureServiceUser</a>.
 */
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
        //   If the specified path does not exist during the creation of a new event, for example,
        //   using the general implementation via the Sling Default POST Servlet, it attempts to create the path.
        //   However, if there are insufficient permissions to create a responsive segment in the path
        //   (e.g., in the `/content` directory where specific permissions are required), an error is thrown.
        //   Interestingly, if the path can be created without requiring any special permissions (e.g., in the `/var` directory),
        //   it successfully creates the path, and the event creation proceeds as expected.
        //   However, redirection via the `RedirectionAfterCreationEventFilter` does not work in this case,
        //   and the reason for this behavior needs to be investigated.
        //   All subsequent requests will work as expected, including redirection, since the path will already exist.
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
                config.update(properties);
            } else {
                config.update(new Hashtable<>(Map.of(EngineConstants.SLING_FILTER_PATTERN,
                                                     configuration.rootPath())));
            }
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
                config.update(properties);
            } else {
                config.update(new Hashtable<>(Map.of(EngineConstants.SLING_FILTER_PATTERN,
                                                     configuration.rootPath() + GeneralConstants.WILDCARD_ANY_SEGMENT)));
            }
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
                properties.put(GeneralConstants.PRINCIPAL_NAME_ACS_ENSURE_SERVICE_USER_CONFIG_ATTR,
                               EventsConstants.EVENTS_SERVICE_USER_PRINCIPAL_NAME);
                config.update(properties);
            } else {
                config.update(new Hashtable<>(Map.of(GeneralConstants.ACES_ACS_ENSURE_SERVICE_USER_CONFIG_ATTR,
                                                     GeneralConstants.ALLOW_READ_ACES_TEMPLATE + configuration.rootPath(),
                                                     GeneralConstants.PRINCIPAL_NAME_ACS_ENSURE_SERVICE_USER_CONFIG_ATTR,
                                                     EventsConstants.EVENTS_SERVICE_USER_PRINCIPAL_NAME)));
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
