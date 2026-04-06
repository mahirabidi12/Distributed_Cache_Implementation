package com.cache.observer;

import com.cache.model.CacheKey;

public interface EvictionListener {
    void onEviction(CacheKey key);
}
