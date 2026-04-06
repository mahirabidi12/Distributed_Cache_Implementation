package com.cache.core;

import java.util.List;

import com.cache.database.DataStore;
import com.cache.model.CacheKey;
import com.cache.model.CacheValue;

public class DistributedCache {

    private final RequestRouter router;
    private final DataStore dataStore;

    public DistributedCache(RequestRouter router, DataStore dataStore) {
        this.router = router;
        this.dataStore = dataStore;
    }

    public CacheValue get(CacheKey key) {
        CacheValue value = router.get(key);

        if (value == null) {
            value = dataStore.get(key);
            if (value != null) {
                router.put(key, value);
            }
        }

        return value;
    }

    public void put(CacheKey key, CacheValue value) {
        router.put(key, value);
    }

    public void delete(CacheKey key) {
        router.delete(key);
    }

    public void addShards(List<CacheShard> shards) {
        router.addShards(shards);
    }
}
