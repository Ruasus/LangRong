package me.ruasus.lrcore.common.external.utils;

import java.util.function.Predicate;

public final class Perms {
  private Perms() {
    throw new UnsupportedOperationException("This class cannot be instantiated.");
  }

  public static boolean has(final Predicate<String> check, final String permission) {
    if (check.test(permission))
      return true;
    int index = permission.lastIndexOf('.');
    while (index > 0) {
      if (check.test(permission.substring(0, index) + ".*"))
        return true;
      index = permission.lastIndexOf('.', index - 1);
    }
    return false;
  }
}