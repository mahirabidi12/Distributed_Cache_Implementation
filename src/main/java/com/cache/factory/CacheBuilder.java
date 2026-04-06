package com.cache.factory;

import com.cache.core.DistributedCache;
import com.cache.core.RequestRouter;
import com.cache.database.DataStore;
import com.cache.strategy.distribution.ModuloRoutingStrategy;
import com.cache.strategy.distribution.RoutingStrategy;

public class CacheBuilder {

    public static DistributedCache build(String distributionType, DataStore dataStore) {
        RoutingStrategy strategy = resolveRoutingStrategy(distributionType);
        RequestRouter router = new RequestRouter(strategy);
        return new DistributedCache(router, dataStore);
    }

    private static RoutingStrategy resolveRoutingStrategy(String type) {
        switch (type.toLowerCase()) {
            case "modulo":
                return new ModuloRoutingStrategy();
            default:
                throw new IllegalArgumentException("Unknown distribution strategy: " + type);
        }
    }
}
