package me.ruasus.lrcore.common.internal.global.api;

import me.ruasus.lrcore.api.event.EventBus;
import me.ruasus.lrcore.api.model.manager.player.LRPlayerManager;
import me.ruasus.lrcore.api.model.manager.server.LRServerManager;
import me.ruasus.lrcore.api.platform.Platform;
import me.ruasus.lrcore.common.external.api.LRCore;
import me.ruasus.lrcore.common.external.storage.PluginStorageManager;
import me.ruasus.lrcore.common.internal.global.plugin.PureCore;

public abstract class PureAPIProvider<P extends PureCore<?>> implements LRCore {
  protected final P plugin;
  private final EventBus eventBus;
  private final Platform platform;

  protected PureAPIProvider(final P plugin, final EventBus eventBus, final Platform platform) {
    this.plugin = plugin;
    this.eventBus = eventBus;
    this.platform = platform;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final PluginStorageManager getStorageManager() {
    return plugin.getStorageManager();
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final EventBus getEventBus() {
    return eventBus;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final Platform getPlatform() {
    return platform;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final LRPlayerManager getLRPlayerManager() {
    return plugin.getPlayerManager();
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final LRServerManager getLRServerManager() {
    return plugin.getServerManager();
  }
}
