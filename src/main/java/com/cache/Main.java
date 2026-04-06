package com.cache;

import com.cache.core.DistributedCache;
import com.cache.database.DataStore;
import com.cache.factory.CacheBuilder;
import com.cache.factory.ShardFactory;
import com.cache.model.IntegerKey;
import com.cache.model.StringValue;

public class Main {

    public static void main(String[] args) {
        System.out.println("=== Distributed Cache System ===\n");

        DataStore dataStore = new DataStore();
        DistributedCache cache = CacheBuilder.build("modulo", dataStore);

        ShardFactory shardFactory = new ShardFactory("lru", 50);
        cache.addShards(shardFactory.createShards(3));

        System.out.println("--- First fetch (all cache misses, ~1s each from DB) ---");
        for (int i = 1; i <= 10; i++) {
            long start = System.currentTimeMillis();
            System.out.println("get(" + i + ") = " + cache.get(new IntegerKey(i))
                    + "  [" + (System.currentTimeMillis() - start) + "ms]");
        }

        System.out.println("\n--- Second fetch (all cache hits, instant) ---");
        for (int i = 1; i <= 10; i++) {
            long start = System.currentTimeMillis();
            System.out.println("get(" + i + ") = " + cache.get(new IntegerKey(i))
                    + "  [" + (System.currentTimeMillis() - start) + "ms]");
        }

        System.out.println("\n--- Explicit put() ---");
        cache.put(new IntegerKey(200), new StringValue("custom_value"));
        long start = System.currentTimeMillis();
        System.out.println("get(200) = " + cache.get(new IntegerKey(200))
                + "  [" + (System.currentTimeMillis() - start) + "ms]");

        System.out.println("\n--- Delete and re-fetch (cache miss again) ---");
        cache.delete(new IntegerKey(1));
        start = System.currentTimeMillis();
        System.out.println("get(1) = " + cache.get(new IntegerKey(1))
                + "  [" + (System.currentTimeMillis() - start) + "ms]");

        System.out.println("\nDone.");
    }
}
