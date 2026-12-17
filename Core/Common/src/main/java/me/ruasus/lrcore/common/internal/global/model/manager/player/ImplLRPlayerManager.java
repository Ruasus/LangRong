package me.ruasus.lrcore.common.internal.global.model.manager.player;

import java.util.UUID;

import me.ruasus.lrcore.api.model.LRPlayer;
import me.ruasus.lrcore.api.model.manager.player.LRPlayerManager;
import me.ruasus.lrcore.common.external.model.manager.MapManager;

public final class ImplLRPlayerManager extends MapManager<UUID, LRPlayer> implements LRPlayerManager {
  /**
   * {@inheritDoc}
   */
  @Override
  public final LRPlayer getPlayer(UUID uuid) {
    return get(uuid);
  }

  public final void putServer(UUID uuid, LRPlayer player) {
    put(uuid, player);
  }
}
