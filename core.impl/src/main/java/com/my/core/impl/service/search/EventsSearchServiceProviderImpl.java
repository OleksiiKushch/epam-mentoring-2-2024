package com.my.core.impl.service.search;

import com.my.core.service.search.EventsSearchService;
import com.my.core.service.search.SearchServiceProvider;
import com.my.core.service.search.SearchStrategy;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Modified;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.component.annotations.ReferenceCardinality;
import org.osgi.service.component.annotations.ReferencePolicy;
import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.Designate;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Component (service = SearchServiceProvider.class, immediate = true)
@Designate (ocd = EventsSearchServiceProviderImpl.Configuration.class)
public class EventsSearchServiceProviderImpl implements SearchServiceProvider<EventsSearchService> {

    private static final String ERROR_MSG = "Invalid search strategy: '%s'";

    private SearchStrategy searchStrategy;
    private EventsSearchService eventsSearchService;

    private final Map<SearchStrategy, EventsSearchService> eventsSearchServices = new HashMap<>();

    @Reference(cardinality = ReferenceCardinality.MULTIPLE, policy = ReferencePolicy.DYNAMIC)
    protected void bindEventsSearchServices(EventsSearchService eventsSearchService) {
        eventsSearchServices.put(eventsSearchService.getSearchStrategy(), eventsSearchService);
    }

    protected void unbindEventsSearchServices(EventsSearchService eventsSearchService) {
        eventsSearchServices.remove(eventsSearchService.getSearchStrategy());
    }

    @Activate
    @Modified
    public void activate(Configuration configuration) {
        searchStrategy = configuration.searchStrategy();
        eventsSearchService = Optional.ofNullable(eventsSearchServices.get(searchStrategy))
                // For some reason, the `activate` method is called before the `bind` method.
                // So if the `activate` method throws an exception, AEM tries to create the OSGi service again and calls `activate` a few more times.
                // At some point, the `bind` method finally gets called, which fills the `eventsSearchServices` field.
                // After that, the `activate` method runs successfully, and the corresponding service is created without issues.
                .orElseThrow(() -> new IllegalArgumentException(formErrorMessage(searchStrategy)));
    }

    @Override
    public SearchStrategy getSearchStrategy() {
        return searchStrategy;
    }

    @Override
    public EventsSearchService getSearchService() {
        return eventsSearchService;
    }

    private String formErrorMessage(Object... messageArguments) {
        return String.format(ERROR_MSG, messageArguments);
    }

    @ObjectClassDefinition (
            name = "Events Search Service Factory Configuration",
            description = "Configuration for Events Search Service Factory."
    )
    @interface Configuration {

        @AttributeDefinition (
                name = "Search Strategy",
                description = "The search strategy (approach) used to select and return the appropriate implementation " +
                        "by the Events Search Service Factory. Default: Query Builder."
        )
        SearchStrategy searchStrategy() default SearchStrategy.QUERY_BUILDER;
    }
}
