package me.ruasus.lrcore.common.internal.backend.model.manager.plugin;

import me.ruasus.lrcore.api.model.manager.plugin.AuthenticatePluginManager;
import me.ruasus.lrcore.common.external.model.manager.SetManager;
import me.ruasus.lrcore.common.external.utils.Strings;

public final class ImplAuthenticatePluginManager extends SetManager<String> implements AuthenticatePluginManager {
  @Override
  public final void register(final String name) {
    add(Strings.lower(name));
  }

  @Override
  public final void unregister(final String name) {
    remove(Strings.lower(name));
  }

  @Override
  public final boolean isEmpty() {
    return super.isEmpty();
  }
}
