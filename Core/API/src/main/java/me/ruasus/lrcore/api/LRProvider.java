package me.ruasus.lrcore.api;

/**
 * Provides static access to the currently loaded {@link LRCore} instance.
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
   * @param instance the core instance to register
   */
  static void register(LRCore instance) {
    LRProvider.instance = instance;
  }

  /**
   * Unregisters the current core instance.
   */
  static void unregister() {
    LRProvider.instance = null;
  }
}