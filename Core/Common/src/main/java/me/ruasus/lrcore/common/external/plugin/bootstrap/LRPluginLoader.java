package me.ruasus.lrcore.common.external.plugin.bootstrap;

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
   * Loads an LRPlugin using the first factory registered through the service loader
   * visible to the bootstrap's class loader.
   *
   * @param <B> the bootstrap type
   * @param bootstrap the platform bootstrap passed to the plugin factory
   * @return the plugin created by the discovered factory
   * @throws IllegalStateException if no LRPluginFactory is registered
   */
  @SuppressWarnings("unchecked")
  public static <B extends LRPluginBootstrap> PureLRPlugin<B> load(B bootstrap) {
    return ServiceLoader.load(LRPluginFactory.class, bootstrap.getClass().getClassLoader()).findFirst().map(factory -> ((LRPluginFactory<B>) factory).create(bootstrap)).orElseThrow(() -> new IllegalStateException("No LRPluginFactory registered."));
  }
}