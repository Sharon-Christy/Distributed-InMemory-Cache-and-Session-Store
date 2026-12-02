package com.sharon.distributedcache;

public class LockFreeSetIndex implements CacheIndex {

    private final LockFreeHashSet hashSet;

    public LockFreeSetIndex() {
        hashSet = new LockFreeHashSet();
    }

    @Override
    public boolean add(String key) {
        return hashSet.add(key);
    }

    @Override
    public boolean contains(String key) {
        return hashSet.contains(key);
    }

    @Override
    public boolean remove(String key) {
        return hashSet.remove(key);
    }
}