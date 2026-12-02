package mp.jprime.metamaps.services;

import mp.jprime.application.JPApplicationMetaBootListener;
import mp.jprime.meta.JPClass;
import mp.jprime.metamaps.JPClassMap;
import mp.jprime.metamaps.JPMapsDynamicMultiLoader;
import mp.jprime.metamaps.JPMapsLoader;
import mp.jprime.repositories.JPStorage;
import mp.jprime.repositories.RepositoryGlobalStorage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Описания привязки метаинформации к хранилищу
 */
@Service
public final class JPMapsMemoryStorage implements JPMapsStorage, JPApplicationMetaBootListener {

  private final AtomicReference<Cache> cacheRef = new AtomicReference<>() {{
    set(new Cache());
  }};

  private final RepositoryGlobalStorage repoStorage;

  private JPMapsMemoryStorage(@Autowired RepositoryGlobalStorage repoStorage) {
    this.repoStorage = repoStorage;
  }

  @Service
  private static final class Links {
    private static Collection<JPMapsLoader> LOADERS;
    private static Collection<JPMapsDynamicMultiLoader> DYNAMIC_LOADERS;

    private Links(@Autowired Collection<JPMapsLoader> loaders,
                  @Autowired(required = false) Collection<JPMapsDynamicMultiLoader> dynamicLoaders) {
      LOADERS = loaders;
      DYNAMIC_LOADERS = dynamicLoaders == null ? Collections.emptyList() : dynamicLoaders;
    }
  }

  private Collection<JPMapsLoader> getLoaders() {
    return Links.LOADERS;
  }

  private Collection<JPMapsDynamicMultiLoader> getDynamicLoaders() {
    return Links.DYNAMIC_LOADERS;
  }

  @Override
  public JPClassMap get(JPClass jpClass) {
    return cacheRef.get().maps.get(jpClass.getCode());
  }

  @Override
  public void applicationBoot() {
    getLoaders().forEach(x -> applyJPClassMaps(x.load()));

    AtomicInteger i = new AtomicInteger(1);
    getDynamicLoaders().forEach(x -> x.load().forEach(loader -> {
      int sourceNum = i.getAndIncrement();
      loader.subscribe(list -> applyDynamicJPClassMaps(sourceNum, list));
    }));
  }

  /**
   * Загружает список maps
   *
   * @param list Список maps
   */
  private void applyJPClassMaps(Collection<JPClassMap> list) {
    if (list == null || list.isEmpty()) {
      return;
    }

    while (true) {
      Cache oldCache = cacheRef.get();

      Cache newCache = new Cache(oldCache, Cache.IMMUTABLE_SOURCE_CODE, list);
      // Подменяем кеш после инициализации
      if (cacheRef.compareAndSet(oldCache, newCache)) {
        break;
      }
    }
  }

  /**
   * Сохраняет указанный список maps
   *
   * @param list Список maps
   */
  private void applyDynamicJPClassMaps(Integer sourceNum, Collection<JPClassMap> list) {
    if (list == null || list.isEmpty()) {
      return;
    }
    while (true) {
      Cache oldCache = cacheRef.get();

      Cache newCache = new Cache(oldCache, sourceNum, list);
      // Подменяем кеш после инициализации
      if (cacheRef.compareAndSet(oldCache, newCache)) {
        break;
      }
    }
  }

  private class Cache {
    private static final Integer IMMUTABLE_SOURCE_CODE = 0;

    private final UUID uuid = UUID.randomUUID();
    // Описания привязки метаинформации к хранилищу
    private final Map<String, JPClassMap> maps = new ConcurrentHashMap<>();
    // Список по источникам
    private final Map<Integer, Collection<JPClassMap>> sourceMaps = new ConcurrentHashMap<>();

    private Cache() {

    }

    private Cache(Cache oldCache, Integer sourceNum, Collection<JPClassMap> list) {
      // Добавляем постоянные настройки
      Collection<JPClassMap> immutableMaps = oldCache.sourceMaps.get(IMMUTABLE_SOURCE_CODE);
      if (immutableMaps != null) {
        for (JPClassMap map : immutableMaps) {
          if (map.isImmutable()) {
            add(IMMUTABLE_SOURCE_CODE, map);
          }
        }
      }
      // Добавляем динамические настройки
      for (Map.Entry<Integer, Collection<JPClassMap>> entry : oldCache.sourceMaps.entrySet()) {
        Integer key = entry.getKey();
        Collection<JPClassMap> value = entry.getValue();
        if (IMMUTABLE_SOURCE_CODE.equals(key) || value == null || value.isEmpty()) {
          continue;
        }
        // Сначала добавляем всю мету другого источника
        if (!key.equals(sourceNum)) {
          value.forEach(x -> add(key, x));
        }
      }
      // Потом мету текущего источника
      if (list != null) {
        list.forEach(x -> add(sourceNum, x));
      }
    }

    private void add(Integer sourceCode, JPClassMap map) {
      JPStorage storage = map != null ? repoStorage.getStorage(map.getStorage()) : null;
      if (storage == null) {
        return;
      }
      maps.put(map.getCode(), map);
      sourceMaps.computeIfAbsent(sourceCode, x -> ConcurrentHashMap.newKeySet()).add(map);
    }

    @Override
    public boolean equals(Object o) {
      if (this == o) return true;
      if (o == null || getClass() != o.getClass()) return false;
      Cache cache = (Cache) o;
      return Objects.equals(uuid, cache.uuid);
    }

    @Override
    public int hashCode() {
      return Objects.hash(uuid);
    }
  }
}