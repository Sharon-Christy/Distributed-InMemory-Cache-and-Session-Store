package com.sharon.distributedcache;

public class ChainedSetIndex implements CacheIndex {

    private final ConcurrentChainedHashSet hashSet;

    public ChainedSetIndex() {
        hashSet = new ConcurrentChainedHashSet();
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

    public int size() {
        return hashSet.size();
    }
}