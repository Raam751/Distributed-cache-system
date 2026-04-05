package com.example.cache;

import java.util.HashMap;
import java.util.Map;

public class MockDatabase implements Database {
    private final Map<String, String> dataStore = new HashMap<>();

    public MockDatabase() {
        // Pre-populating some data representing the slow backend database layer
        dataStore.put("user_1", "Alice");
        dataStore.put("user_2", "Bob");
        dataStore.put("user_3", "Charlie");
    }

    @Override
    public String read(String key) {
        System.out.println("   [DB] ⏳ Querying database for key: " + key + "...");
        try {
            Thread.sleep(200); // Simulate network/DB latency
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return dataStore.get(key);
    }

    @Override
    public void write(String key, String value) {
        System.out.println("   [DB] 💾 Writing to database: " + key + " = " + value);
        dataStore.put(key, value);
    }
}
