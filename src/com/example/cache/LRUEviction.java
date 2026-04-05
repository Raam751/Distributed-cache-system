package com.example.cache;

import java.util.HashMap;
import java.util.Map;

public class LRUEviction<K> implements EvictionPolicy<K> {

    // Doubly Linked List node for O(1) eviction modeling 
    private class Node {
        K key;
        Node prev;
        Node next;

        Node(K key) {
            this.key = key;
        }
    }

    private final Map<K, Node> nodeMap;
    private final Node head; // Tracks Most Recently Used
    private final Node tail; // Tracks Least Recently Used

    public LRUEviction() {
        this.nodeMap = new HashMap<>();
        this.head = new Node(null);
        this.tail = new Node(null);
        head.next = tail;
        tail.prev = head;
    }

    @Override
    public synchronized void keyAccessed(K key) {
        if (nodeMap.containsKey(key)) {
            Node node = nodeMap.get(key);
            removeNode(node);
            addToFront(node);
        } else {
            Node newNode = new Node(key);
            nodeMap.put(key, newNode);
            addToFront(newNode);
        }
    }

    @Override
    public synchronized K evictKey() {
        if (nodeMap.isEmpty()) {
            return null;
        }
        Node lruNode = tail.prev;
        removeNode(lruNode);
        nodeMap.remove(lruNode.key);
        return lruNode.key;
    }

    private void removeNode(Node node) {
        node.prev.next = node.next;
        node.next.prev = node.prev;
    }

    private void addToFront(Node node) {
        node.next = head.next;
        node.prev = head;
        node.next.prev = node;
        head.next = node;
    }
}
