package com.my.core.impl.service.search;

import com.my.core.service.search.EventsSearchService;
import com.my.core.service.search.SearchServiceFactory;
import com.my.core.service.search.SearchStrategy;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Modified;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.component.annotations.ReferenceCardinality;
import org.osgi.service.component.annotations.ReferencePolicyOption;
import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.Designate;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

import java.util.List;

@Component (service = SearchServiceFactory.class, immediate = true)
@Designate (ocd = EventsSearchServiceFactoryImpl.Configuration.class)
public class EventsSearchServiceFactoryImpl implements SearchServiceFactory<EventsSearchService> {

    private static final String ERROR_MSG = "Invalid search strategy: '%s'";

    @Reference (cardinality = ReferenceCardinality.MULTIPLE, policyOption = ReferencePolicyOption.GREEDY)
    private List<EventsSearchService> eventsSearchServices;

    private SearchStrategy searchStrategy;
    private EventsSearchService eventsSearchService;

    @Activate
    @Modified
    public void activate(Configuration configuration) {
        searchStrategy = configuration.searchStrategy();
        if (SearchStrategy.values().length == eventsSearchServices.size()) {
            eventsSearchService = eventsSearchServices.stream()
                    .filter(service -> service.getSearchStrategy().equals(searchStrategy))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException(formErrorMessage(searchStrategy)));
        }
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
