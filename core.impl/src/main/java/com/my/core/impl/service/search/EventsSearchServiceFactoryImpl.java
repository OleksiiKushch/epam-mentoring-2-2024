package com.my.core.impl.service.search;

import com.my.core.service.search.EventsSearchService;
import com.my.core.service.search.SearchServiceFactory;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Modified;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.Designate;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

import javax.annotation.PostConstruct;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Component (service = SearchServiceFactory.class, immediate = true)
@Designate (ocd = EventsSearchServiceFactoryImpl.Configuration.class)
public class EventsSearchServiceFactoryImpl implements SearchServiceFactory<EventsSearchService> {

    private static final String ERROR_MSG = "Invalid search strategy: '%s'";

    private final Map<SearchStrategy, EventsSearchService> eventsSearchServices;

    // TODO: Use sling service factory.
    @Reference (target = "(component.name=com.my.core.impl.service.search.EventsSearchServiceQueryBuilder)")
    private EventsSearchService queryBuilderEventsSearchService;
    @Reference (target = "(component.name=com.my.core.impl.service.search.EventsSearchServiceQueryManagerSQL2)")
    private EventsSearchService queryManagerSQL2EventsSearchService;
    @Reference (target = "(component.name=com.my.core.impl.service.search.EventsSearchServiceQueryManagerXPath)")
    private EventsSearchService queryManagerXPathEventsSearchService;

    private SearchStrategy searchStrategy;

    public EventsSearchServiceFactoryImpl() {
        eventsSearchServices = new HashMap<>();
    }

    @Activate
    public void activate(Configuration configuration) {
        searchStrategy = configuration.searchStrategy();
        eventsSearchServices.put(SearchStrategy.QUERY_BUILDER, queryBuilderEventsSearchService);
        eventsSearchServices.put(SearchStrategy.QUERY_MANAGER_SQL2, queryManagerSQL2EventsSearchService);
        eventsSearchServices.put(SearchStrategy.QUERY_MANAGER_XPATH, queryManagerXPathEventsSearchService);
    }

    @Modified
    public void modified(Configuration configuration) {
        searchStrategy = configuration.searchStrategy();
    }

    @Override
    public EventsSearchService getSearchService() {
        return Optional.ofNullable(getEventsSearchServices().get(searchStrategy))
                .orElseThrow(() -> new IllegalArgumentException(formErrorMessage(searchStrategy)));
    }

    @Override
    public SearchStrategy getSearchStrategy() {
        return searchStrategy;
    }

    private String formErrorMessage(Object... messageArguments) {
        return String.format(ERROR_MSG, messageArguments);
    }

    public Map<SearchStrategy, EventsSearchService> getEventsSearchServices() {
        return eventsSearchServices;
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
