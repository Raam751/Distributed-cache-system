package com.example.cache;

import java.util.List;

public class ModuloDistribution implements DistributionStrategy {
    @Override
    public CacheNode getNode(List<CacheNode> nodes, String key) {
        if (nodes == null || nodes.isEmpty()) {
            throw new IllegalStateException("No cache nodes available.");
        }
        // Utilizing Math.abs to prevent negative modulos from Java's hashCode
        int index = Math.abs(key.hashCode()) % nodes.size();
        return nodes.get(index);
    }
}
