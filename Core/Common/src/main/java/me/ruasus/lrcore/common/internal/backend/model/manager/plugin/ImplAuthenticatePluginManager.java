package me.ruasus.lrcore.common.internal.backend.model.manager.plugin;

import me.ruasus.lrcore.api.model.manager.plugin.AuthenticatePluginManager;
import me.ruasus.lrcore.common.external.model.manager.CountManager;

public final class ImplAuthenticatePluginManager extends CountManager implements AuthenticatePluginManager {
  /**
   * {@inheritDoc}
   */
  @Override
  public void register(final String name) {
    increment();
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void unregister(final String name) {
    decrement();
  }
}