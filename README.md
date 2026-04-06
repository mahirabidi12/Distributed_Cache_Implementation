# Distributed Cache

A simulated distributed in-memory caching system built in Java. Demonstrates horizontal data distribution across multiple cache shards with pluggable strategies for key routing and eviction.

## Class Diagram

![UML Class Diagram](uml.svg)

## How Data Is Distributed Across Nodes

The `RequestRouter` uses a pluggable `RoutingStrategy` to decide which `CacheShard` handles a given key.

The current implementation uses **modulo-based distribution**:

```
targetShard = shards[ |hash(key)| % numberOfShards ]
```

When `get(key)` or `put(key, value)` is called, the router computes the target shard using this formula and delegates the operation to that shard. The routing strategy is injected via the `RoutingStrategy` interface, so it can be swapped with consistent hashing or any other scheme without modifying the router.

## How Cache Miss Is Handled

When `DistributedCache.get(key)` is called:

1. The router asks the target shard for the value.
2. If the shard returns `null` (cache miss), the cache fetches the value from the `DataStore` (simulated DB with 1-second latency).
3. The fetched value is stored in the appropriate shard via `router.put(key, value)`.
4. The value is returned to the caller.

On subsequent calls with the same key, the shard returns the value directly (cache hit) with no DB call.

## How Eviction Works

Each `CacheShard` has a fixed `maxCapacity`. When a `put()` would exceed that capacity:

1. The shard calls `evictionStrategy.evict()`.
2. The `LRUEvictionStrategy` maintains a **doubly-linked list** backed by a **HashMap** for O(1) access.
   - Every `keyAccessed()` call moves the key to the **tail** (most recently used).
   - `evict()` removes the key at the **head** (least recently used).
3. The eviction strategy notifies all registered `EvictionListener` instances.
4. `CacheShard` implements `EvictionListener`, so it receives the `onEviction(key)` callback and removes the entry from its internal map.

## How the Design Supports Extensibility

**Pluggable Distribution Strategy:**
The `RoutingStrategy` interface defines `updateShards()` and `getTargetShard()`. The current `ModuloRoutingStrategy` can be replaced with consistent hashing, range-based routing, or any custom scheme by implementing this interface and passing it to the `CacheBuilder`.

**Pluggable Eviction Policy:**
The `EvictionStrategy` interface defines `keyAccessed()`, `evict()`, `removeKey()`, and `addListener()`. The current `LRUEvictionStrategy` can be swapped with MRU, LFU, or FIFO by implementing this interface and configuring the `ShardFactory`.

**Factory Pattern:**
`CacheBuilder` and `ShardFactory` centralize object creation. Adding a new strategy only requires a new implementation class and a new case in the factory's switch — no changes to core logic.

**Observer Pattern:**
The `EvictionListener` interface decouples the eviction strategy from the shard's data storage. The eviction strategy doesn't need to know how data is stored; it just signals which key to remove.

## Assumptions

- Keys are unique.
- The database interface (`DataStore`) is pre-populated and available.
- No real network communication; this is an in-memory LLD simulation.
- The `DataStore` is also updated externally as needed (write-through to DB is out of scope).

## Build and Run

```bash
javac -d out --source-path src/main/java src/main/java/com/cache/Main.java
java -cp out com.cache.Main
```
