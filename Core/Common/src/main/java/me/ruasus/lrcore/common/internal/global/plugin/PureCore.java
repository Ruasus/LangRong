package me.ruasus.lrcore.common.internal.global.plugin;

import java.util.List;
import java.util.Optional;

import me.ruasus.lrcore.api.LRCore;
import me.ruasus.lrcore.api.LRProvider;
import me.ruasus.lrcore.api.event.server.LRServersLoadedEvent;
import me.ruasus.lrcore.api.platform.Platform;
import me.ruasus.lrcore.common.external.event.EventPublisher;
import me.ruasus.lrcore.common.external.event.PureEventBus;
import me.ruasus.lrcore.common.external.format.StringFormat;
import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.external.plugin.PureLRPlugin;
import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginBootstrap;
import me.ruasus.lrcore.common.external.plugin.config.yaml.YAMLConfigManager;
import me.ruasus.lrcore.common.external.storage.PluginStorageManager;
import me.ruasus.lrcore.common.external.storage.Storage;
import me.ruasus.lrcore.common.external.storage.StorageFactory;
import me.ruasus.lrcore.common.internal.global.event.server.ImplLRServersLoadedEvent;
import me.ruasus.lrcore.common.internal.global.hook.HookManager;
import me.ruasus.lrcore.common.internal.global.hook.luckperms.LuckPermsHook;
import me.ruasus.lrcore.common.internal.global.model.manager.player.ImplLRPlayerManager;
import me.ruasus.lrcore.common.internal.global.model.manager.server.ImplLRServerManager;
import me.ruasus.lrcore.common.internal.global.storage.StorageDispatcher;

public abstract class PureCore<B extends LRPluginBootstrap> extends PureLRPlugin<B> implements LRCore, PluginStorageManager {
  private final ImplLRPlayerManager playerManager = new ImplLRPlayerManager();
  private final ImplLRServerManager serverManager = new ImplLRServerManager();
  private final HookManager hookManager;
  private final StorageDispatcher storageDispatcher = new StorageDispatcher();
  private PureEventBus<?> eventBus;

  protected PureCore(final B bootstrap) {
    super(bootstrap);
    hookManager = new HookManager(this);
    hookManager.register(new LuckPermsHook(this));
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final String getPluginName() {
    return "LRCore";
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public List<String> provideResources() {
    return StringFormat.concat(super.provideResources(), "config.yml");
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void onPreEnable() {
    storageDispatcher.registerProviders(getConfigDispatcher().getManager(YAMLConfigManager.class), this::registerStorageProviders);
    eventBus = provideEventBus();
    LRProvider.register(this);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void onPostEnable() {
    hookManager.enable();
    setupManagers();
    if (eventBus.shouldPost(LRServersLoadedEvent.class))
      eventBus.post(new ImplLRServersLoadedEvent(serverManager.getServers()));
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void onPreDisable() {
    try {
      hookManager.disable();
    } finally {
      eventBus.close();
    }
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public synchronized void disable() {
    try {
      super.disable();
    } finally {
      try {
        storageDispatcher.close();
      } finally {
        LRProvider.unregister(this);
      }
    }
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final Optional<Storage> reconcile(final LRPlugin plugin) {
    return storageDispatcher.reconcile(plugin);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final void release(final LRPlugin plugin) {
    storageDispatcher.release(plugin);
  }

  protected void registerStorageProviders(final StorageFactory factory) {}

  /**
   * {@inheritDoc}
   */
  @Override
  public final ImplLRPlayerManager getPlayerManager() {
    return playerManager;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final ImplLRServerManager getServerManager() {
    return serverManager;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final EventPublisher getEventBus() {
    return eventBus;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final Platform getPlatform() {
    return getBootstrap().getType();
  }

  protected abstract void setupManagers();

  protected abstract PureEventBus<?> provideEventBus();
}
