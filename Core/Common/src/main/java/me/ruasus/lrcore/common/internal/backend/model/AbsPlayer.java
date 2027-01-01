package me.ruasus.lrcore.common.internal.backend.model;

import me.ruasus.lrcore.common.external.api.LRProvider;
import me.ruasus.lrcore.api.model.LRServer;
import me.ruasus.lrcore.common.external.plugin.config.yaml.YAMLConfigManager;
import me.ruasus.lrcore.common.internal.global.model.PurePlayer;
import me.ruasus.lrcore.common.internal.global.plugin.PureCore;

public abstract class AbsPlayer<S> extends PurePlayer<S> {
  public AbsPlayer(S session) {
    super(session);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final LRServer getCurrentServer() {
    final PureCore<?> core = (PureCore<?>) LRProvider.get();
    return core.getServerManager().getServer(core.getConfigDispatcher().getManager(YAMLConfigManager.class).getString("config", "id", "bukkit"));
  }
}
