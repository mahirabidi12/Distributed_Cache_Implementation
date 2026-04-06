package com.cache.core;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

import com.cache.model.CacheKey;
import com.cache.model.CacheValue;
import com.cache.model.ShardId;
import com.cache.strategy.distribution.RoutingStrategy;

public class RequestRouter {

    private final Map<ShardId, CacheShard> shardMap;
    private final List<ShardId> shardKeys;
    private final RoutingStrategy routingStrategy;
    private final ReadWriteLock lock;
    private int shardCounter;

    public RequestRouter(RoutingStrategy routingStrategy) {
        this.shardMap = new ConcurrentHashMap<>();
        this.shardKeys = new CopyOnWriteArrayList<>();
        this.routingStrategy = routingStrategy;
        this.lock = new ReentrantReadWriteLock();
        this.shardCounter = 0;
    }

    public CacheValue get(CacheKey key) {
        lock.readLock().lock();
        try {
            ShardId target = routingStrategy.getTargetShard(key);
            if (target == null) return null;
            CacheShard shard = shardMap.get(target);
            return shard != null ? shard.get(key) : null;
        } finally {
            lock.readLock().unlock();
        }
    }

    public void put(CacheKey key, CacheValue value) {
        lock.readLock().lock();
        try {
            ShardId target = routingStrategy.getTargetShard(key);
            if (target == null) return;
            CacheShard shard = shardMap.get(target);
            if (shard != null) {
                shard.put(key, value);
            }
        } finally {
            lock.readLock().unlock();
        }
    }

    public void delete(CacheKey key) {
        lock.readLock().lock();
        try {
            ShardId target = routingStrategy.getTargetShard(key);
            if (target == null) return;
            CacheShard shard = shardMap.get(target);
            if (shard != null) {
                shard.remove(key);
            }
        } finally {
            lock.readLock().unlock();
        }
    }

    public void addShards(List<CacheShard> newShards) {
        lock.writeLock().lock();
        try {
            for (CacheShard shard : newShards) {
                ShardId id = new ShardId("shard-" + shardCounter++);
                shardMap.put(id, shard);
                shardKeys.add(id);
            }
            routingStrategy.updateShards(List.copyOf(shardKeys));
        } finally {
            lock.writeLock().unlock();
        }
    }

    public void removeShard(ShardId shardId) {
        lock.writeLock().lock();
        try {
            shardMap.remove(shardId);
            shardKeys.remove(shardId);
            routingStrategy.updateShards(List.copyOf(shardKeys));
        } finally {
            lock.writeLock().unlock();
        }
    }

    public RoutingStrategy getRoutingStrategy() {
        return routingStrategy;
    }
}
