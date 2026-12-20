package me.ruasus.lrcore.common.external.storage.file;

/**
 * Provides typed access to configuration values.
 */
@FunctionalInterface
public interface ConfigSource {
  /**
   * Gets a configuration value.
   *
   * @param path the configuration path
   * @param type the expected value type
   * @param fallback the value to return if the path is missing or has a different type
   * @param <V> the value type
   * @return the configuration value, or the fallback
   */
  <V> V get(String path, Class<V> type, V fallback);

  /**
   * Gets a required configuration value.
   *
   * @param path the configuration path
   * @param type the expected value type
   * @param <V> the value type
   * @return the configuration value
   * @throws IllegalStateException if the value is missing or has a different type
   */
  default <V> V get(final String path, final Class<V> type) {
    final V value = get(path, type, null);
    if (value == null)
      throw new IllegalStateException("Missing or invalid configuration value: " + path);
    return value;
  }

  /**
   * Gets a boolean configuration value.
   *
   * @param path the configuration path
   * @param fallback the value to return if the path is missing or has a different type
   * @return the configuration value, or the fallback
   */
  default boolean getBoolean(final String path, final boolean fallback) {
    return get(path, Boolean.class, fallback);
  }

  /**
   * Gets a double configuration value.
   *
   * @param path the configuration path
   * @param fallback the value to return if the path is missing or has a different type
   * @return the configuration value converted to a {@code double}, or the fallback
   */
  default double getDouble(final String path, final double fallback) {
    return get(path, Number.class, fallback).doubleValue();
  }

  /**
   * Gets an integer configuration value.
   *
   * @param path the configuration path
   * @param fallback the value to return if the path is missing or has a different type
   * @return the configuration value converted to an {@code int}, or the fallback
   */
  default int getInt(final String path, final int fallback) {
    return get(path, Number.class, fallback).intValue();
  }

  /**
   * Gets a long configuration value.
   *
   * @param path the configuration path
   * @param fallback the value to return if the path is missing or has a different type
   * @return the configuration value converted to a {@code long}, or the fallback
   */
  default long getLong(final String path, final long fallback) {
    return get(path, Number.class, fallback).longValue();
  }

  /**
   * Gets a string configuration value.
   *
   * @param path the configuration path
   * @param fallback the value to return if the path is missing or has a different type
   * @return the configuration value, or the fallback
   */
  default String getString(final String path, final String fallback) {
    return get(path, String.class, fallback);
  }
}