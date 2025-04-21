package com.my.core.service.search;

public interface SearchServiceFactory<T> {

    T getSearchService();
    SearchStrategy getSearchStrategy();

    enum SearchStrategy {
        QUERY_BUILDER,
        QUERY_MANAGER_SQL2,
        QUERY_MANAGER_XPATH
    }
}
