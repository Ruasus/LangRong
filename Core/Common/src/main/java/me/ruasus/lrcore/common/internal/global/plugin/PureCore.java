package me.ruasus.lrcore.common.internal.global.plugin;

import java.util.Arrays;

import me.ruasus.lrcore.api.LRCore;
import me.ruasus.lrcore.api.model.manager.player.LRPlayerManager;
import me.ruasus.lrcore.api.model.manager.server.LRServerManager;
import me.ruasus.lrcore.common.external.event.EventPublisher;
import me.ruasus.lrcore.common.external.event.PureEventBus;
import me.ruasus.lrcore.common.external.hook.HookManager;
import me.ruasus.lrcore.common.external.plugin.PureLRPlugin;
import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginBootstrap;
import me.ruasus.lrcore.common.internal.global.api.ApiRegistrationUtil;
import me.ruasus.lrcore.common.internal.global.api.PureAPIProvider;
import me.ruasus.lrcore.common.internal.global.hook.luckperms.LuckPermsHook;
import me.ruasus.lrcore.common.internal.global.model.manager.player.ImplLRPlayerManager;
import me.ruasus.lrcore.common.internal.global.model.manager.server.ImplLRServerManager;

public abstract class PureCore<B extends LRPluginBootstrap> extends PureLRPlugin<B> {
  private final LRPlayerManager playerManager = new ImplLRPlayerManager();
  private final LRServerManager serverManager = new ImplLRServerManager();
  private final HookManager hookManager;
  private PureAPIProvider<?> apiProvider;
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
  public String[] provideResources() {
    final String[] resources = super.provideResources();
    final String[] result = Arrays.copyOf(resources, resources.length + 1);
    result[resources.length] = "config.yml";
    return result;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void onPreEnable() {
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
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void onPreDisable() {
    hookManager.disable();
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

  protected abstract PureEventBus<?> provideEventBus();

  protected abstract PureAPIProvider<?> provideApiProvider();
}