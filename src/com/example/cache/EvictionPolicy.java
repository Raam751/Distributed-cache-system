package com.example.cache;

public interface EvictionPolicy<K> {
    /**
     * Records that a key has been accessed (used for ranking eviction necessity).
     */
    void keyAccessed(K key);

    /**
     * Evicts the most suitable key based on the underlying algorithm.
     * @return the key that was evicted (so the actual storage map can delete it).
     */
    K evictKey();
}
