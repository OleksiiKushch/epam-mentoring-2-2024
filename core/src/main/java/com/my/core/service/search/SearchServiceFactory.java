package com.my.core.service.search;

public interface SearchServiceFactory<T> {

    T getSearchService();
    SearchStrategy getSearchStrategy();
}
