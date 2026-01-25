package org.example.collection;

public class Entry<K, V> {
    final K key;
    V value;
    final int hash;
    Entry<K, V> next;

    public Entry(int hash, K key, V value, Entry<K, V> next) {
        this.hash = hash;
        this.key = key;
        this.value = value;
        this.next = next;
    }

    public K getKey() {
        return key;
    }
    public V getValue() {
        return value;
    }
    public Entry<K, V> getNext() {
        return next;
    }
}
