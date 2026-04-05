package com.example.cache;

import java.util.List;

public interface DistributionStrategy {
    /**
     * Determines which cache node should store a given key.
     * @param nodes the list of available physically running nodes
     * @param key the key being queried or stored
     * @return the selected CacheNode
     */
    CacheNode getNode(List<CacheNode> nodes, String key);
}
