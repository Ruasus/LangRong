package me.ruasus.lrcore.common.internal.global.plugin;

import me.ruasus.lrcore.api.LRCore;
import me.ruasus.lrcore.api.model.manager.player.LRPlayerManager;
import me.ruasus.lrcore.api.model.manager.server.LRServerManager;
import me.ruasus.lrcore.common.external.event.EventPublisher;
import me.ruasus.lrcore.common.external.event.PureEventBus;
import me.ruasus.lrcore.common.external.plugin.PureLRPlugin;
import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginBootstrap;
import me.ruasus.lrcore.common.internal.global.api.ApiRegistrationUtil;
import me.ruasus.lrcore.common.internal.global.api.PureAPIProvider;
import me.ruasus.lrcore.common.internal.global.model.manager.player.ImplLRPlayerManager;
import me.ruasus.lrcore.common.internal.global.model.manager.server.ImplLRServerManager;

public abstract class PureCore<B extends LRPluginBootstrap> extends PureLRPlugin<B> {
  private final LRPlayerManager playerManager = new ImplLRPlayerManager();
  private final LRServerManager serverManager = new ImplLRServerManager();
  private PureAPIProvider<?> apiProvider;
  private PureEventBus<?, B> eventBus;

  protected PureCore(final B bootstrap) {
    super(bootstrap);
  }

  @Override
  public final String getPluginName() {
    return "LRCore";
  }

  @Override
  public void onPreEnable() {
    eventBus = provideEventBus();
    apiProvider = provideApiProvider();
    ApiRegistrationUtil.register(apiProvider);
  }

  @Override
  public void onPreDisable() {
    ApiRegistrationUtil.unregister();
    eventBus.close();
  }

  public final LRPlayerManager getPlayerManager() {
    return playerManager;
  }

  public final LRServerManager getServerManager() {
    return serverManager;
  }

  public final LRCore getApiProvider() {
    return apiProvider;
  }

  public final EventPublisher getEventBus() {
    return eventBus;
  }

  protected abstract PureEventBus<?, B> provideEventBus();

  protected abstract PureAPIProvider<?> provideApiProvider();
}