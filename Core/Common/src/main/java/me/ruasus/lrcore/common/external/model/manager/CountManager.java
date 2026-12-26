package me.ruasus.lrcore.common.external.model.manager;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Manages an atomic count.
 */
public class CountManager {
  private final AtomicInteger count = new AtomicInteger();

  /**
   * Increments the count.
   *
   * @return the updated count
   */
  public int increment() {
    return count.incrementAndGet();
  }

  /**
   * Decrements the count.
   *
   * @return true if the count reaches zero
   */
  public boolean decrement() {
    return count.decrementAndGet() == 0;
  }
}
