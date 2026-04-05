package com.example.cache;

public interface Database {
    String read(String key);
    void write(String key, String value);
}
