package me.ruasus.lrcore.common.internal.global.api;

import java.lang.reflect.Method;

import me.ruasus.lrcore.api.LRProvider;
import me.ruasus.lrcore.common.external.api.LRCore;

public final class ApiRegistrationUtil {
  private static final Method API_REGISTER;
  private static final Method API_UNREGISTER;
  private static final Method INTER_REGISTER;
  private static final Method INTER_UNREGISTER;

  static {
    try {
      API_REGISTER = LRProvider.class.getDeclaredMethod("register", LRCore.class.getInterfaces()[0]);
      API_REGISTER.setAccessible(true);
      API_UNREGISTER = LRProvider.class.getDeclaredMethod("unregister");
      API_UNREGISTER.setAccessible(true);
      final Class<?> interProvider = ApiRegistrationUtil.class.getClassLoader()
          .loadClass("me.ruasus.lrcore.common.external.api.LRProvider");
      INTER_REGISTER = interProvider.getDeclaredMethod("register", LRCore.class);
      INTER_REGISTER.setAccessible(true);
      INTER_UNREGISTER = interProvider.getDeclaredMethod("unregister");
      INTER_UNREGISTER.setAccessible(true);
    } catch (ReflectiveOperationException e) {
      throw new ExceptionInInitializerError(e);
    }
  }

  private ApiRegistrationUtil() {
    throw new UnsupportedOperationException("This class cannot be instantiated.");
  }

  public static void register(final LRCore api) {
    invoke(API_REGISTER, api);
    invoke(INTER_REGISTER, api);
  }

  public static void unregister() {
    invoke(API_UNREGISTER);
    invoke(INTER_UNREGISTER);
  }

  private static void invoke(final Method method, final Object... args) {
    try {
      method.invoke(null, args);
    } catch (ReflectiveOperationException e) {
      throw new IllegalStateException("Failed to invoke LRProvider#" + method.getName(), e);
    }
  }
}
