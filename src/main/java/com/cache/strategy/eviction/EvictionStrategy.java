package com.cache.strategy.eviction;

import com.cache.model.CacheKey;
import com.cache.observer.EvictionListener;

public interface EvictionStrategy {
    void keyAccessed(CacheKey key);
    CacheKey evict();
    void removeKey(CacheKey key);
    void addListener(EvictionListener listener);
}
