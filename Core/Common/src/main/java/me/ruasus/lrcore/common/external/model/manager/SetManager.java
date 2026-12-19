package me.ruasus.lrcore.common.external.model.manager;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/**
 * Manages a collection of unique items using a concurrent set.
 *
 * @param <I> the item type
 */
public class SetManager<I> {
  private volatile Set<I> objects = ConcurrentHashMap.newKeySet();

  /**
   * Replaces all items with items supplied by the builder.
   *
   * @param builder the consumer that populates the replacement set
   */
  public synchronized void replaceAll(final Consumer<Set<I>> builder) {
    final Set<I> next = ConcurrentHashMap.newKeySet();
    builder.accept(next);
    this.objects = next;
  }

  /**
   * Adds an item to the set.
   *
   * @param item the item to add
   * @return true if the set did not already contain the item
   */
  public boolean add(final I item) {
    return objects.add(item);
  }

  /**
   * Removes an item from the set.
   *
   * @param item the item to remove
   * @return true if the set contained the item
   */
  public boolean remove(final I item) {
    return objects.remove(item);
  }

  /**
   * Checks whether the set contains an item.
   *
   * @param item the item to check
   * @return true if the item is present
   */
  public boolean contains(final I item) {
    return objects.contains(item);
  }

  /**
   * Gets the number of items in the set.
   *
   * @return the number of items
   */
  public int size() {
    return objects.size();
  }

  /**
   * Checks whether the set contains no items.
   *
   * @return true if the set is empty
   */
  public boolean isEmpty() {
    return objects.isEmpty();
  }

  /**
   * Gets an immutable snapshot of all current items.
   *
   * @return an immutable copy of the managed items
   */
  public Set<I> getAll() {
    return Set.copyOf(objects);
  }
}