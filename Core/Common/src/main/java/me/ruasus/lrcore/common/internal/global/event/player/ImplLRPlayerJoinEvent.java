package me.ruasus.lrcore.common.internal.global.event.player;

import me.ruasus.lrcore.api.event.player.LRPlayerJoinEvent;
import me.ruasus.lrcore.api.model.LRPlayer;

public final class ImplLRPlayerJoinEvent implements LRPlayerJoinEvent {
  private final LRPlayer player;

  public ImplLRPlayerJoinEvent(final LRPlayer player) {
    this.player = player;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public LRPlayer getPlayer() {
    return player;
  }
}
