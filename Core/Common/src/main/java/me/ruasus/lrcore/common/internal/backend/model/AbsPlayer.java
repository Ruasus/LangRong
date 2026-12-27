package me.ruasus.lrcore.common.internal.backend.model;

import me.ruasus.lrcore.api.model.LRServer;
import me.ruasus.lrcore.common.external.plugin.config.yaml.YAMLConfigManager;
import me.ruasus.lrcore.common.internal.global.model.PurePlayer;
import me.ruasus.lrcore.common.internal.global.plugin.PureCore;

public abstract class AbsPlayer<P extends PureCore<?>, S> extends PurePlayer<P, S> {
  public AbsPlayer(P plugin, S session) {
    super(plugin, session);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final LRServer getCurrentServer() {
    final YAMLConfigManager config = getPlugin().getConfigDispatcher().getManager(YAMLConfigManager.class);
    final String id = config != null ? config.getString("config", "id", null) : null;
    return id != null ? getPlugin().getServerManager().getServer(id) : null;
  }
}
