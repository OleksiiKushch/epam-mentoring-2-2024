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

import java.io.IOException;

@Component (
        service = MessageProvider.class,
        immediate = true,
        configurationPolicy = ConfigurationPolicy.REQUIRE
)
@Designate (
        ocd = ExternalMessageProvider.Config.class,
        factory = true
)
public class ExternalMessageProvider implements MessageProvider {

    // TODO: add logger

    @Reference
    private HttpClientBuilderFactory httpClientBuilderFactory;

    private String endpointUrl;
    private String defaultValue;

    @Activate
    @Modified
    protected void activate(Config config) {
        this.endpointUrl = config.endpointUrl();
        this.defaultValue = config.defaultValue();
    }

    @Override
    public String getMessage() {
        HttpGet getRequest = new HttpGet(endpointUrl);
        try (CloseableHttpClient httpClient = httpClientBuilderFactory.newBuilder().build();
             CloseableHttpResponse response = httpClient.execute(getRequest)) {
            if (HttpStatus.SC_OK == response.getStatusLine().getStatusCode()) {
                return EntityUtils.toString(response.getEntity());
            } else {
                return defaultValue;
            }
        } catch (IOException exception) {
            // TODO: log it
            return defaultValue;
        }
    }

    @ObjectClassDefinition (
            name = "External Message Provider Configuration",
            description = "Configuration for External Message Provider."
    )
    @interface Config {

        @AttributeDefinition (
                name = "Endpoint URL",
                description = "URL to fetch the message from."
        )
        String endpointUrl() default "https://api.github.com/zen";

        @AttributeDefinition (
                name = "Default Value",
                description = "Default return value if the external service is inaccessible (is not accessible or returns an error)."
        )
        String defaultValue() default "Some default message for external service (github zen).";
    }
}
