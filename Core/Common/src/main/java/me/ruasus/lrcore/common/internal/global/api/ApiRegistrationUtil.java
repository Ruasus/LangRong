package me.ruasus.lrcore.common.internal.global.api;

import java.lang.reflect.Method;

import me.ruasus.lrcore.api.LRCore;
import me.ruasus.lrcore.api.LRProvider;

public final class ApiRegistrationUtil {
  private static final Method REGISTER;
  private static final Method UNREGISTER;

  static {
    try {
      REGISTER = LRProvider.class.getDeclaredMethod("register", LRCore.class);
      REGISTER.setAccessible(true);
      UNREGISTER = LRProvider.class.getDeclaredMethod("unregister");
      UNREGISTER.setAccessible(true);
    } catch (NoSuchMethodException e) {
      throw new ExceptionInInitializerError(e);
    }
  }

  private ApiRegistrationUtil() {
    throw new UnsupportedOperationException("This class cannot be instantiated.");
  }

  public static void register(final LRCore api) {
    invoke(REGISTER, api);
  }

  public static void unregister() {
    invoke(UNREGISTER);
  }

  private static void invoke(final Method method, final Object... args) {
    try {
      method.invoke(null, args);
    } catch (ReflectiveOperationException e) {
      throw new IllegalStateException("Failed to invoke LRProvider#" + method.getName(), e);
    }
  }
}