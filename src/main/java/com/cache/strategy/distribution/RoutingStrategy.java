package com.cache.strategy.distribution;

import java.util.List;

import com.cache.model.CacheKey;
import com.cache.model.ShardId;

public interface RoutingStrategy {
    void updateShards(List<ShardId> activeShards);
    ShardId getTargetShard(CacheKey key);
}
