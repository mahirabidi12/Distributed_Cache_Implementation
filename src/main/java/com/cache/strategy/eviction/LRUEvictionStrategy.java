package com.cache.strategy.eviction;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.cache.model.CacheKey;
import com.cache.observer.EvictionListener;

public class LRUEvictionStrategy implements EvictionStrategy {

    private final LRUList lruList;
    private final List<EvictionListener> listeners;

    public LRUEvictionStrategy() {
        this.lruList = new LRUList();
        this.listeners = new ArrayList<>();
    }

    @Override
    public synchronized void keyAccessed(CacheKey key) {
        lruList.moveToTail(key);
    }

    @Override
    public synchronized CacheKey evict() {
        CacheKey victim = lruList.removeHead();
        if (victim != null) {
            for (EvictionListener listener : listeners) {
                listener.onEviction(victim);
            }
        }
        return victim;
    }

    @Override
    public synchronized void removeKey(CacheKey key) {
        lruList.remove(key);
    }

    @Override
    public void addListener(EvictionListener listener) {
        listeners.add(listener);
    }

    private static class Node {
        CacheKey key;
        Node prev;
        Node next;

        Node(CacheKey key) {
            this.key = key;
        }
    }

    private static class LRUList {
        private final Node head;
        private final Node tail;
        private final Map<CacheKey, Node> lookup;

        LRUList() {
            head = new Node(null);
            tail = new Node(null);
            head.next = tail;
            tail.prev = head;
            lookup = new HashMap<>();
        }

        void moveToTail(CacheKey key) {
            Node node = lookup.get(key);
            if (node != null) {
                detach(node);
            } else {
                node = new Node(key);
                lookup.put(key, node);
            }
            attachBeforeTail(node);
        }

        CacheKey removeHead() {
            if (head.next == tail) return null;
            Node oldest = head.next;
            detach(oldest);
            lookup.remove(oldest.key);
            return oldest.key;
        }

        void remove(CacheKey key) {
            Node node = lookup.remove(key);
            if (node != null) {
                detach(node);
            }
        }

        private void detach(Node node) {
            node.prev.next = node.next;
            node.next.prev = node.prev;
        }

        private void attachBeforeTail(Node node) {
            node.prev = tail.prev;
            node.next = tail;
            tail.prev.next = node;
            tail.prev = node;
        }
    }
}
