package me.ruasus.lrcore.common.external.plugin.logging;

/**
 * Provides logging capabilities for a plugin.
 */
public interface PluginLogger {

  /**
   * Logs an informational message.
   *
   * @param message the message to log
   */
  void info(String message);

  /**
   * Logs a warning message.
   *
   * @param message the message to log
   */
  void warn(String message);

  /**
   * Logs a warning message with an associated exception.
   *
   * @param message the message to log
   * @param throwable the associated exception
   */
  void warn(String message, Throwable throwable);

  /**
   * Logs a severe error message.
   *
   * @param message the message to log
   */
  void severe(String message);

  /**
   * Logs a severe error message with an associated exception.
   *
   * @param message the message to log
   * @param throwable the associated exception
   */
  void severe(String message, Throwable throwable);
}