package com.my.core.impl.service.search;

import com.my.core.service.search.EventsSearchService;
import com.my.core.service.search.SearchServiceProvider;
import com.my.core.service.search.SearchStrategy;
import org.apache.sling.commons.osgi.Order;
import org.apache.sling.commons.osgi.RankedServices;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Modified;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.component.annotations.ReferenceCardinality;
import org.osgi.service.component.annotations.ReferencePolicy;
import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.Designate;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

import java.util.Map;

@Component (service = SearchServiceProvider.class, immediate = true)
@Designate (ocd = EventsSearchServiceProviderImpl.Configuration.class)
public class EventsSearchServiceProviderImpl implements SearchServiceProvider<EventsSearchService> {

    private static final String ERROR_MSG = "Invalid search strategy: '%s'";

    private SearchStrategy searchStrategy;
    private EventsSearchService eventsSearchService;

    private final RankedServices<EventsSearchService> eventsSearchServices = new RankedServices<>(Order.ASCENDING);

    @Activate
    @Modified
    public void activate(Configuration configuration) {
        searchStrategy = configuration.searchStrategy();
        eventsSearchService = eventsSearchServices.getList().stream()
                .filter(service -> service.getSearchStrategy().equals(searchStrategy))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(formErrorMessage(searchStrategy)));
    }

    @Reference(cardinality = ReferenceCardinality.MULTIPLE, policy = ReferencePolicy.DYNAMIC)
    protected void bindEventsSearchServices(EventsSearchService eventsSearchService, Map<String, Object> properties) {
        this.eventsSearchServices.bind(eventsSearchService, properties);
    }

    protected void unbindEventsSearchServices(EventsSearchService eventsSearchService, Map<String, Object> properties) {
        this.eventsSearchServices.unbind(eventsSearchService, properties);
    }

    @Override
    public EventsSearchService getSearchService() {
        return eventsSearchService;
    }

    @Override
    public SearchStrategy getSearchStrategy() {
        return searchStrategy;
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
