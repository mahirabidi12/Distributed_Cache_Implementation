package com.cache.factory;

import java.util.ArrayList;
import java.util.List;

import com.cache.core.CacheShard;
import com.cache.strategy.eviction.EvictionStrategy;
import com.cache.strategy.eviction.LRUEvictionStrategy;

public class ShardFactory {

    private final String evictionType;
    private final int shardCapacity;

    public ShardFactory(String evictionType, int shardCapacity) {
        this.evictionType = evictionType;
        this.shardCapacity = shardCapacity;
    }

    public List<CacheShard> createShards(int count) {
        List<CacheShard> shards = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            EvictionStrategy strategy = resolveEvictionStrategy(evictionType);
            CacheShard shard = new CacheShard(strategy, shardCapacity);
            strategy.addListener(shard);
            shards.add(shard);
        }
        return shards;
    }

    private EvictionStrategy resolveEvictionStrategy(String type) {
        switch (type.toLowerCase()) {
            case "lru":
                return new LRUEvictionStrategy();
            default:
                throw new IllegalArgumentException("Unknown eviction strategy: " + type);
        }
    }
}
