package mp.jprime.utils;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Кеширование значение на указанное заранее время
 * @param <K>
 * @param <V>
 */
public final class JpTimedCache<K, V> {
  private final long ttlMillis;
  private final ConcurrentHashMap<K, CacheEntry<V>> map = new ConcurrentHashMap<>();

  private JpTimedCache(long ttlMillis) {
    this.ttlMillis = ttlMillis;
  }

  public static <K, V> JpTimedCache<K, V> of(long ttlMillis) {
    return new JpTimedCache<>(ttlMillis);
  }

  // Внутренний контейнер для хранения значения и времени создания
  private static class CacheEntry<V> {
    private final V value;
    private final long createdAt;

    private CacheEntry(V value) {
      this.value = value;
      this.createdAt = System.currentTimeMillis();
    }
  }

  public void put(K key, V value) {
    map.put(key, new CacheEntry<>(value));
  }

  public V get(K key) {
    CacheEntry<V> entry = map.get(key);
    if (entry == null) {
      return null;
    }
    if (System.currentTimeMillis() - entry.createdAt > ttlMillis) {
      map.remove(key);
      return null;
    }

    return entry.value;
  }

  public void clear() {
    map.clear();
  }
}
