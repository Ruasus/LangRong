package me.ruasus.lrcore.common.internal.global.hook;

/**
 * Represents an optional integration with an external plugin or service.
 *
 * <p>A hook is responsible for managing its own integration lifecycle.
 */
public interface Hook {

  /**
   * Gets the unique identifier of this hook.
   *
   * @return the hook identifier
   */
  String getId();

  /**
   * Checks whether the dependency required by this hook is available.
   *
   * @return {@code true} if the dependency is available
   */
  boolean isAvailable();

  /**
   * Enables this hook.
   */
  void enable();

  /**
   * Disables this hook and releases its resources.
   */
  void disable();
}