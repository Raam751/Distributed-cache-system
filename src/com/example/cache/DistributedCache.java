package com.example.cache;

import java.util.ArrayList;
import java.util.List;

public class DistributedCache {
    private final List<CacheNode> nodes;
    private DistributionStrategy distributionStrategy;
    private final Database db;

    public DistributedCache(int numberOfNodes, int nodeCapacity, Database db) {
        this.nodes = new ArrayList<>();
        this.db = db;
        
        // Default initialized with Modulo strategy, fulfilling the Prompt
        this.distributionStrategy = new ModuloDistribution();

        // Spin up physical nodes with decoupled LRU eviction strategy
        for (int i = 0; i < numberOfNodes; i++) {
            nodes.add(new CacheNode("Node-" + i, nodeCapacity, new LRUEviction<>()));
        }
    }

    /**
     * Optional hot-swapping for future extensibility (e.g. Consistent Hashing)
     */
    public void setDistributionStrategy(DistributionStrategy strategy) {
        this.distributionStrategy = strategy;
    }

    /**
     * Determines proper node, executes Put, and concurrently updates the database safely.
     */
    public void put(String key, String value) {
        System.out.println("\n[Action] PUT -> " + key);
        CacheNode targetNode = distributionStrategy.getNode(nodes, key);
        
        targetNode.put(key, value);
        db.write(key, value); // Fallback assumption guaranteed in prompt
    }

    /**
     * Tries cache first. On Miss, explicitly hits DB, orchestrates node Put, and returns.
     */
    public String get(String key) {
        System.out.println("\n[Action] GET -> " + key);
        CacheNode targetNode = distributionStrategy.getNode(nodes, key);

        String value = targetNode.get(key);

        if (value != null) {
            return value; // Served freshly from memory
        }

        // Cache Miss - Handle Database Fallback
        value = db.read(key);

        if (value != null) {
            targetNode.put(key, value); // Rehydrate Cache natively on miss
        } else {
            System.out.println("   [System] ⚠️ Key not found in Memory or Database.");
        }

        return value;
    }
}
