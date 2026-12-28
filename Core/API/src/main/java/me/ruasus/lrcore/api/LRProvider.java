package me.ruasus.lrcore.api;

/**
 * Provides static access to the currently loaded core instance.
 */
public final class LRProvider {
  private static volatile LRCore instance;

  private LRProvider() {
    throw new UnsupportedOperationException("This class cannot be instantiated.");
  }

  /**
   * Gets the currently registered core instance.
   *
   * @return the loaded core instance
   * @throws IllegalStateException if the core has not been loaded
   */
  public static LRCore get() {
    LRCore current = instance;
    if (current != null)
      return current;
    throw new IllegalStateException("LRCore is not loaded.");
  }

  /**
   * Registers the core instance.
   *
   * @param core the core instance to register
   * @apiNote Reserved for the Core runtime lifecycle.
   */
  public static synchronized void register(final LRCore core) {
    if (instance != null && instance != core)
      throw new IllegalStateException("LRCore is already registered.");
    instance = core;
  }

  /**
   * Unregisters the specified core instance.
   *
   * @param core the core instance to unregister
   * @apiNote Reserved for the Core runtime lifecycle.
   */
  public static synchronized void unregister(final LRCore core) {
    if (instance == core)
      instance = null;
  }
}
