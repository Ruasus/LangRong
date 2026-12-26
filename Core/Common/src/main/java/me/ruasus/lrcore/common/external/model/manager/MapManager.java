package me.ruasus.lrcore.common.external.model.manager;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Manages key-value pairs using a concurrent map.
 *
 * @param <K> the key type
 * @param <V> the value type
 */
public class MapManager<K, V> {
  private final Map<K, V> objects = new ConcurrentHashMap<>();

  /**
   * Associates the specified value with the specified key.
   *
   * @param key the key to associate
   * @param value the value to associate with the key
   * @return the previous value associated with the key, or null if there was no mapping
   */
  public V put(final K key, final V value) {
    return objects.put(key, value);
  }

  /**
   * Associates all specified mappings with this map.
   *
   * @param values the mappings to add
   */
  public void putAll(final Map<? extends K, ? extends V> values) {
    objects.putAll(values);
  }

  /**
   * Removes the mapping for the specified key.
   *
   * @param key the key whose mapping is to be removed
   * @return the value previously associated with the key, or null if there was no mapping
   */
  public V remove(final K key) {
    return objects.remove(key);
  }

  /**
   * Removes all mappings whose keys match the specified predicate.
   *
   * @param filter the predicate used to identify keys to remove
   */
  public void removeIf(final Predicate<? super K> filter) {
    objects.keySet().removeIf(filter);
  }

  /**
   * Gets the value associated with the specified key.
   *
   * @param key the key whose value is to be retrieved
   * @return the associated value, or null if no mapping exists
   */
  public V get(final K key) {
    return objects.get(key);
  }

  /**
   * Gets the value associated with the specified key, creating it if absent.
   *
   * @param key the key whose value is to be retrieved or created
   * @param factory the function used to create the value
   * @return the existing or newly created value
   */
  public V getOrMake(final K key, final Function<K, V> factory) {
    return objects.computeIfAbsent(key, factory);
  }

  /**
   * Checks whether the specified key is present.
   *
   * @param key the key to check
   * @return true if the key is present
   */
  public boolean contains(final K key) {
    return objects.containsKey(key);
  }

  /**
   * Gets the number of mappings.
   *
   * @return the number of mappings
   */
  public int size() {
    return objects.size();
  }

  /**
   * Checks whether the map contains no mappings.
   *
   * @return true if the map is empty
   */
  public boolean isEmpty() {
    return objects.isEmpty();
  }

  /**
   * Performs the specified action for each key-value mapping.
   *
   * @param action the action to perform with each key and value
   */
  public void forEach(final BiConsumer<? super K, ? super V> action) {
    objects.forEach(action);
  }

  /**
   * Gets an immutable snapshot of all current mappings.
   *
   * @return an immutable copy of the managed mappings
   */
  public Map<K, V> getAll() {
    return Map.copyOf(objects);
  }
}