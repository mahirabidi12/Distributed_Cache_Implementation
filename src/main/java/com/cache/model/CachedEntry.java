package com.cache.model;

public class CachedEntry {

    private final CacheValue value;
    private final long insertedAt;
    private long lastUsedAt;

    public CachedEntry(CacheValue value) {
        this.value = value;
        this.insertedAt = System.currentTimeMillis();
        this.lastUsedAt = this.insertedAt;
    }

    public void touchAccess() {
        this.lastUsedAt = System.currentTimeMillis();
    }

    public CacheValue getValue() {
        return value;
    }

    public long getInsertedAt() {
        return insertedAt;
    }

    public long getLastUsedAt() {
        return lastUsedAt;
    }
}
