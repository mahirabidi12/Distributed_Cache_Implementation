package com.cache.strategy.distribution;

import java.util.List;

import com.cache.model.CacheKey;
import com.cache.model.ShardId;

public class ModuloRoutingStrategy implements RoutingStrategy {

    private volatile List<ShardId> shards = List.of();

    @Override
    public void updateShards(List<ShardId> activeShards) {
        this.shards = List.copyOf(activeShards);
    }

    @Override
    public ShardId getTargetShard(CacheKey key) {
        List<ShardId> current = shards;
        if (current.isEmpty()) return null;
        int idx = Math.abs(key.hashCode()) % current.size();
        return current.get(idx);
    }
}
