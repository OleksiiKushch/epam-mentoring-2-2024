package com.my.core.service.search;

public interface SearchServiceProvider<T> {

    T getSearchService();
    SearchStrategy getSearchStrategy();
}
