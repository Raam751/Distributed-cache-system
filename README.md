# Distributed Cache Architecture

This system represents a strictly de-coupled Distributed Cache layer designed for ultimate extensibility. It utilizes **Strategy Patterns** to separate memory tracking from eviction policies and server mapping allocations.

---

## Class Diagram

```mermaid
classDiagram
    direction TB

    class Database {
        <<interface>>
        +read(String key) String
        +write(String key, String value) void
    }

    class EvictionPolicy~K~ {
        <<interface>>
        +keyAccessed(K key) void
        +evictKey() K
    }

    class DistributionStrategy {
        <<interface>>
        +getNode(List~CacheNode~ nodes, String key) CacheNode
    }

    class CacheNode {
        -int capacity
        -Map~String, String~ storage
        -EvictionPolicy~String~ evictionPolicy
        +put(String key, String value) void
        +get(String key) String
    }

    class ModuloDistribution {
        +getNode(List~CacheNode~ nodes, String key) CacheNode
    }

    class LRUEviction~K~ {
        -Map~K, Node~ map
        +keyAccessed(K key) void
        +evictKey() K
    }

    class DistributedCache {
        -List~CacheNode~ nodes
        -DistributionStrategy router
        -Database db
        +get(String key) String
        +put(String key, String value) void
    }

    LRUEviction ..|> EvictionPolicy : implements
    ModuloDistribution ..|> DistributionStrategy : implements
    CacheNode *-- EvictionPolicy : controls capacity
    DistributedCache *-- DistributionStrategy : routes keys
    DistributedCache --> Database : fetches on miss
    DistributedCache *-- CacheNode : manages
```

---

1. **How Date is Distributed Across Nodes:**
   - I built the `DistributionStrategy` interface. The `DistributedCache` class hands this strategy the pool of available servers and the requested key.
   - For this implementation, I created the `ModuloDistribution` class. It takes a mathematical hash of the key, enforces an absolute positive conversion, and mods it against the total server count (`hash % N`). This flawlessly redirects the cache query to the same consistent machine every single time.
   - *Extensibility Factor:* If tomorrow we decide to move to Consistent Hashing to avoid re-balancing shocks, no Cache logic gets modified. We simply write a `ConsistentHashDistribution` class and inject it into the Cache Constructor!

2. **How a Cache-Miss is Handled:**
   - Standard APIs assume if the Cache returns `null`, the developer manually writes a query to the database layer. My `DistributedCache` facade shields the caller completely.
   - When `get(key)` is called, the Cache checks the Modulo Server. If the Server returns `null` (a cache-miss), the `DistributedCache` catches it, automatically queries the embedded `Database` instance, stores the fresh data directly back onto the CacheNode memory map, and *then* serves the data to the user.

3. **How Eviction Works:**
   - Memory on the physical `CacheNode` relies heavily on standard HashMaps. However, a map can't tell you *what* item is the oldest. To solve this, the Node binds tightly to an `EvictionPolicy<K>`. 
   - I implemented `LRUEviction` utilizing a robust Doubly Linked List. Whenever the `CacheNode` accesses data, it triggers `evictionPolicy.keyAccessed()` firing an O(1) swap moving the key to the Head of the list.
   - When the `CacheNode` capacity is exceeded, it blindly demands `evictionPolicy.evictKey()`. The policy lops off the Tail element and returns the key so the `CacheNode` can delete the heavy data from the Map entirely.
   - *Extensibility Factor:* Again, to change this to LFU or MRU, we only need to write the mathematical interface. The `CacheNode` storage never has to change its `HashMap` logic.

This rigid adherence to the Open-Closed Principle creates an enterprise-ready cache that is infinitely testable and completely protected from internal regressions when business constraints change
