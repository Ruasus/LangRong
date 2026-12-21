package me.ruasus.lrcore.common.internal.proxy.api;

import me.ruasus.lrcore.common.internal.global.api.ImplPlatform;
import me.ruasus.lrcore.common.internal.global.api.PureAPIProvider;
import me.ruasus.lrcore.common.internal.proxy.plugin.AbsCore;

public final class ImplAPIProvider extends PureAPIProvider<AbsCore<?>> {
  public ImplAPIProvider(final AbsCore<?> plugin) {
    super(plugin, plugin.getEventBus(), new ImplPlatform(plugin));
  }
}