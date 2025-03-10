package com.my.core.service.search;

public interface SearchServiceFactory<T> {

    T getSearchService();

    enum SearchStrategy {
        QUERY_BUILDER,
        QUERY_MANAGER
    }
}
