package com.example.cache;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== Distributed Cache System Simulation ===");
        
        // Setup: 2 Physical Nodes, Capacity limit 2 items per node.
        Database db = new MockDatabase();
        DistributedCache cache = new DistributedCache(2, 2, db);

        // 1. Simulating Cache Miss and DB Fallback (Reads)
        System.out.println("\n--- Querying un-cached Keys ---");
        String val1 = cache.get("user_1"); // Miss -> Hit DB -> Put Cache -> return
        System.out.println("Returned: " + val1);

        String val2 = cache.get("user_2"); // Miss -> Hit DB -> Put Cache -> return
        System.out.println("Returned: " + val2);

        // 2. Simulating Cache Hits 
        System.out.println("\n--- Querying Cached Keys (Memory Speed) ---");
        System.out.println("Returned: " + cache.get("user_1")); // Hit!
        System.out.println("Returned: " + cache.get("user_2")); // Hit!

        // 3. Simulating Puts and DB persistence
        System.out.println("\n--- Putting fresh data (Mem + DB) ---");
        cache.put("user_4", "David");
        cache.put("user_5", "Eve"); // Depending on modulo, this might trigger an LRU eviction if it lands on a full node!

        // 4. Force an overflow to prove LRU eviction
        System.out.println("\n--- Forcing Capacity Overflow ---");
        cache.put("user_6", "Frank"); // Guaranteed to trigger LRU eviction on at least one node since N=2, Capacity=2, Items=5
        cache.put("user_7", "Grace");

        System.out.println("\n=== Simulation Complete ===");
    }
}
