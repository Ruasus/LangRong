package me.ruasus.lrcore.common.external.storage;

import java.util.Map;
import java.util.Optional;

public interface Repository<K, V> {
  boolean delete(K key);

  Optional<V> find(K key);

  Map<K, V> findAll();

  void save(K key, V value);

  boolean saveIfAbsent(K key, V value);
}
