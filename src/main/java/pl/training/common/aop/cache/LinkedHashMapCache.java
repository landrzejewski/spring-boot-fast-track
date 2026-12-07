package pl.training.common.aop.cache;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public class LinkedHashMapCache<K, V> implements Cache<K, V> {

    private final Map<K, V> cache;

    public LinkedHashMapCache(final int capacity) {
        cache = new LinkedHashMap<>(capacity, 1, true) {

            @Override
            protected boolean removeEldestEntry(final Map.Entry<K, V> eldest) {
                return size() > capacity;
            }

        };
    }

    @Override
    public synchronized void put(final K key, final V value) {
        cache.put(key, value);
    }

    @Override
    public synchronized Optional<V> get(final K key) {
        return Optional.ofNullable(cache.get(key));
    }

}
