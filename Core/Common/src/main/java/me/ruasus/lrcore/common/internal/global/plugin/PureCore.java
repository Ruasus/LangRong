package me.ruasus.lrcore.common.internal.global.plugin;

import java.util.List;

import me.ruasus.lrcore.api.event.server.LRServersLoadedEvent;
import me.ruasus.lrcore.common.external.api.LRCore;
import me.ruasus.lrcore.common.external.event.EventPublisher;
import me.ruasus.lrcore.common.external.event.PureEventBus;
import me.ruasus.lrcore.common.external.format.StringFormat;
import me.ruasus.lrcore.common.external.plugin.PureLRPlugin;
import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginBootstrap;
import me.ruasus.lrcore.common.external.plugin.config.yaml.YAMLConfigManager;
import me.ruasus.lrcore.common.external.storage.PluginStorageManager;
import me.ruasus.lrcore.common.external.storage.StorageFactory;
import me.ruasus.lrcore.common.internal.global.api.ApiRegistrationUtil;
import me.ruasus.lrcore.common.internal.global.api.PureAPIProvider;
import me.ruasus.lrcore.common.internal.global.event.server.ImplLRServersLoadedEvent;
import me.ruasus.lrcore.common.internal.global.hook.HookManager;
import me.ruasus.lrcore.common.internal.global.hook.luckperms.LuckPermsHook;
import me.ruasus.lrcore.common.internal.global.model.manager.player.ImplLRPlayerManager;
import me.ruasus.lrcore.common.internal.global.model.manager.server.ImplLRServerManager;
import me.ruasus.lrcore.common.internal.global.storage.ImplStorageFactory;
import me.ruasus.lrcore.common.internal.global.storage.StorageManager;
import me.ruasus.lrcore.common.internal.global.storage.file.FileStorageProviders;
import me.ruasus.lrcore.common.internal.global.storage.sql.ConnectionPoolRegistry;
import me.ruasus.lrcore.common.internal.global.storage.sql.SQLStorageProviders;

public abstract class PureCore<B extends LRPluginBootstrap> extends PureLRPlugin<B> {
  private final ImplLRPlayerManager playerManager = new ImplLRPlayerManager();
  private final ImplLRServerManager serverManager = new ImplLRServerManager();
  private final HookManager hookManager;
  private final StorageFactory storageFactory = new ImplStorageFactory();
  private final ConnectionPoolRegistry connectionPools = new ConnectionPoolRegistry();
  private final StorageManager storageManager = new StorageManager(storageFactory, connectionPools);
  private LRCore apiProvider;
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
    SQLStorageProviders.register(storageFactory, connectionPools, getFileDispatcher().getManager(YAMLConfigManager.class));
    FileStorageProviders.register(storageFactory);
    registerStorageProviders(storageFactory);
    eventBus = provideEventBus();
    apiProvider = provideApiProvider();
    ApiRegistrationUtil.register(apiProvider);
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
        storageManager.close();
      } finally {
        ApiRegistrationUtil.unregister();
      }
    }
  }

  public final PluginStorageManager getStorageManager() {
    return storageManager;
  }

  protected void registerStorageProviders(final StorageFactory factory) {}

  public final ImplLRPlayerManager getPlayerManager() {
    return playerManager;
  }

  public final ImplLRServerManager getServerManager() {
    return serverManager;
  }

  public final LRCore getApiProvider() {
    return apiProvider;
  }

  public final EventPublisher getEventBus() {
    return eventBus;
  }

  protected abstract void setupManagers();

  protected abstract PureEventBus<?> provideEventBus();

  protected abstract PureAPIProvider<?> provideApiProvider();
}
