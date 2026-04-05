package com.example.cache;

import java.util.HashMap;
import java.util.Map;

public class CacheNode {
    private final String nodeId;
    private final int capacity;
    private final Map<String, String> storage;
    private final EvictionPolicy<String> evictionPolicy;

    public CacheNode(String nodeId, int capacity, EvictionPolicy<String> evictionPolicy) {
        this.nodeId = nodeId;
        this.capacity = capacity;
        this.storage = new HashMap<>();
        this.evictionPolicy = evictionPolicy;
    }

    public String getNodeId() {
        return nodeId;
    }

    public synchronized void put(String key, String value) {
        if (!storage.containsKey(key)) {
            // Check capacity for eviction
            if (storage.size() >= capacity) {
                String evictedKey = evictionPolicy.evictKey();
                if (evictedKey != null) {
                    storage.remove(evictedKey);
                    System.out.println("   [" + nodeId + "] ♻️ Evicted key: " + evictedKey + " to free capacity.");
                }
            }
        }
        
        storage.put(key, value);
        evictionPolicy.keyAccessed(key);
        System.out.println("   [" + nodeId + "] 💾 Stored [" + key + " = " + value + "]");
    }

    public synchronized String get(String key) {
        if (storage.containsKey(key)) {
            evictionPolicy.keyAccessed(key);
            System.out.println("   [" + nodeId + "] ⚡ Cache HIT for key: " + key);
            return storage.get(key);
        }
        System.out.println("   [" + nodeId + "] ❌ Cache MISS for key: " + key);
        return null; // Cache miss
    }
}
