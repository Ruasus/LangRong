package me.ruasus.lrcore.common.external.utils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Provides common string formatting and case-conversion utilities.
 */
public final class Strings {
  private Strings() {
    throw new UnsupportedOperationException("This class cannot be instantiated.");
  }

  /**
   * Formats a ping value with a color tag based on its magnitude.
   *
   * @param ping the ping value in milliseconds
   * @return the formatted ping with a color tag and the {@code ms} suffix
   */
  public static String formatPing(final long ping) {
    return "<" + (ping < 100 ? "green" : ping < 200 ? "yellow" : "red") + ">" + ping + "ms";
  }

  /**
   * Combines an existing string list with additional values.
   *
   * @param values the existing values
   * @param additions the values to append
   * @return the combined list
   */
  public static List<String> concat(final List<String> values, final String... additions) {
    final List<String> result = new ArrayList<>(values);
    result.addAll(List.of(additions));
    return result;
  }

  /**
   * Converts a string to lowercase using the root locale.
   *
   * @param value the string to convert
   * @return the lowercase string
   */
  public static String lower(final String value) {
    return value.toLowerCase(Locale.ROOT);
  }

  /**
   * Converts a string to uppercase using the root locale.
   *
   * @param value the string to convert
   * @return the uppercase string
   */
  public static String upper(final String value) {
    return value.toUpperCase(Locale.ROOT);
  }
}