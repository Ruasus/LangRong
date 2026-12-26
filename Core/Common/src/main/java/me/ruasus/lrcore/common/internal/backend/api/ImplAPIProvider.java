package me.ruasus.lrcore.common.internal.backend.api;

import me.ruasus.lrcore.api.model.manager.plugin.AuthenticatePluginManager;
import me.ruasus.lrcore.common.internal.backend.plugin.AbsCore;
import me.ruasus.lrcore.common.internal.global.api.ImplPlatform;
import me.ruasus.lrcore.common.internal.global.api.PureAPIProvider;

public final class ImplAPIProvider extends PureAPIProvider<AbsCore<?>> {
  public ImplAPIProvider(final AbsCore<?> plugin) {
    super(plugin, plugin.getEventBus(), new ImplPlatform(plugin));
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public AuthenticatePluginManager getAuthenticatePluginManager() {
    return plugin.getAuthenticatePluginManager();
  }
}