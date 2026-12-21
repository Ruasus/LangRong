package me.ruasus.lrcore.common.external.plugin;

import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginBootstrap;

/**
 * Creates an LRPlugin implementation for a specific platform bootstrap.
 *
 * @param <B> the bootstrap type supported by this factory
 */
public interface LRPluginFactory<B extends LRPluginBootstrap> {
  /**
   * Creates a plugin using the supplied platform bootstrap.
   *
   * @param bootstrap the platform bootstrap
   * @return the created plugin
   */
  PureLRPlugin<B> create(B bootstrap);
}