package com.sharon.distributedcache;

public class ResizableSetIndex implements CacheIndex {

    private final ResizableConcurrentHashSet hashSet;

    public ResizableSetIndex() {
        hashSet = new ResizableConcurrentHashSet();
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

    public int getCapacity() {
        return hashSet.getCapacity();
    }
}