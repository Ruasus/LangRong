package me.ruasus.lrcore.common.external.plugin.bootstrap;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ServiceLoader;

import me.ruasus.lrcore.common.external.plugin.LRPluginFactory;
import me.ruasus.lrcore.common.external.plugin.PureLRPlugin;

/**
 * Discovers and creates the platform-specific LRPlugin implementation.
 */
public final class LRPluginLoader {
  private LRPluginLoader() {
    throw new UnsupportedOperationException("This class cannot be instantiated.");
  }

  /**
   * Loads an LRPlugin using the factory for the closest matching bootstrap type
   * visible to the bootstrap's class loader.
   *
   * @param <B> the bootstrap type
   * @param bootstrap the platform bootstrap passed to the plugin factory
   * @return the plugin created by the matching factory
   * @throws IllegalStateException if no LRPluginFactory is registered
   */
  @SuppressWarnings("unchecked")
  public static <B extends LRPluginBootstrap> PureLRPlugin<?> load(B bootstrap) {
    final var providers = ServiceLoader.load(LRPluginFactory.class, bootstrap.getClass().getClassLoader()).stream().toList();
    for (Class<?> type = bootstrap.getClass(); type != null; type = type.getSuperclass())
      for (final var provider : providers)
        for (final Type generic : provider.type().getGenericInterfaces())
          if (generic instanceof ParameterizedType factory && factory.getRawType() == LRPluginFactory.class && factory.getActualTypeArguments()[0] == type)
            return ((LRPluginFactory<B>) provider.get()).create(bootstrap);
    throw new IllegalStateException("No LRPluginFactory registered.");
  }
}
