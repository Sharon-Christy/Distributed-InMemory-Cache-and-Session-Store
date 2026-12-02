package com.sharon.distributedcache;

public interface CacheIndex {

    boolean add(String key);

    boolean contains(String key);

    boolean remove(String key);
}