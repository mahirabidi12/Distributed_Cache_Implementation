package com.cache.core;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.cache.model.CacheKey;
import com.cache.model.CacheValue;
import com.cache.model.CachedEntry;
import com.cache.observer.EvictionListener;
import com.cache.strategy.eviction.EvictionStrategy;

public class CacheShard implements EvictionListener {

    private final Map<CacheKey, CachedEntry> entries;
    private final EvictionStrategy evictionStrategy;
    private final int maxCapacity;

    public CacheShard(EvictionStrategy evictionStrategy, int maxCapacity) {
        this.entries = new ConcurrentHashMap<>();
        this.evictionStrategy = evictionStrategy;
        this.maxCapacity = maxCapacity > 0 ? maxCapacity : 10;
    }

    public CacheValue get(CacheKey key) {
        CachedEntry entry = entries.get(key);
        if (entry == null) return null;
        evictionStrategy.keyAccessed(key);
        return entry.getValue();
    }

    public void put(CacheKey key, CacheValue value) {
        synchronized (this) {
            if (!entries.containsKey(key) && entries.size() >= maxCapacity) {
                evictionStrategy.evict();
            }
            entries.put(key, new CachedEntry(value));
            evictionStrategy.keyAccessed(key);
        }
    }

    public void remove(CacheKey key) {
        entries.remove(key);
        evictionStrategy.removeKey(key);
    }

    @Override
    public void onEviction(CacheKey key) {
        remove(key);
    }
}
