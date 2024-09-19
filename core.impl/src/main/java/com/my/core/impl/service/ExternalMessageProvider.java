package com.my.core.impl.service;

import com.my.core.service.MessageProvider;
import org.apache.http.HttpStatus;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.osgi.services.HttpClientBuilderFactory;
import org.apache.http.util.EntityUtils;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.ConfigurationPolicy;
import org.osgi.service.component.annotations.Modified;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.Designate;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

@Component (
        service = MessageProvider.class,
        immediate = true,
        configurationPolicy = ConfigurationPolicy.REQUIRE,
        configurationPid = "com.my.core.impl.service.ExternalMessageProvider.factory.config"
)
@Designate (
        ocd = ExternalMessageProvider.Configuration.class,
        factory = true
)
public class ExternalMessageProvider implements MessageProvider {

    private static final Logger LOGGER = LoggerFactory.getLogger(ExternalMessageProvider.class);

    private static final String DEFAULT_MESSAGE_USED_WARN_LOG_MSG = "Default message used.";
    private static final String BAD_RESPONSE_ERR_LOG_MSG =
            "An unexpected (bad) response (error) was received from the external service {} (it may currently be inaccessible).";
    private static final String ERROR_WHILE_SEND_REQUEST_ERR_LOG_MSG =
            "Something went wrong while trying to send a request to an external service {}.";

    @Reference
    private HttpClientBuilderFactory httpClientBuilderFactory;

    private String serviceName;
    private String endpointUrl;
    private String defaultValue;

    @Activate
    @Modified
    protected void activate(Configuration configuration) {
        this.serviceName = configuration.serviceName();
        this.endpointUrl = configuration.endpointUrl();
        this.defaultValue = configuration.defaultValue();
    }

    @Override
    public String getMessage() {
        HttpGet getRequest = new HttpGet(endpointUrl);
        try (CloseableHttpClient httpClient = httpClientBuilderFactory.newBuilder().build();
             CloseableHttpResponse response = httpClient.execute(getRequest)) {
            if (HttpStatus.SC_OK == response.getStatusLine().getStatusCode()) {
                return EntityUtils.toString(response.getEntity());
            } else {
                LOGGER.error(BAD_RESPONSE_ERR_LOG_MSG, serviceName);
                LOGGER.info(DEFAULT_MESSAGE_USED_WARN_LOG_MSG);
                return defaultValue;
            }
        } catch (IOException exception) {
            LOGGER.error(ERROR_WHILE_SEND_REQUEST_ERR_LOG_MSG, serviceName);
            LOGGER.info(DEFAULT_MESSAGE_USED_WARN_LOG_MSG);
            return defaultValue;
        }
    }

    @ObjectClassDefinition (
            name = "External Message Provider Configuration",
            description = "Configuration for External Message Provider."
    )
    public @interface Configuration {

        @AttributeDefinition (
                name = "Service Name",
                description = "External service name (title)."
        )
        String serviceName() default "GitHub Zen";

        @AttributeDefinition (
                name = "Endpoint URL",
                description = "URL to fetch the message from."
        )
        String endpointUrl() default "https://api.github.com/zen";

        @AttributeDefinition (
                name = "Default Value",
                description = "Default return value if the external service is inaccessible (is not accessible or returns an error)."
        )
        String defaultValue() default "Some default message for external service (GitHub Zen).";
    }
}
