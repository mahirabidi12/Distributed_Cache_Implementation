package com.cache.database;

import java.util.HashMap;
import java.util.Map;

import com.cache.model.CacheKey;
import com.cache.model.CacheValue;
import com.cache.model.IntegerKey;
import com.cache.model.StringValue;

public class DataStore {

    private final Map<CacheKey, CacheValue> storage;

    public DataStore() {
        storage = new HashMap<>();
        for (int i = 0; i < 100; i++) {
            storage.put(new IntegerKey(i), new StringValue("data_" + i));
        }
    }

    public CacheValue get(CacheKey key) {
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return storage.get(key);
    }
}
