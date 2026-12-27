package me.ruasus.lrcore.common.internal.global.event.player;

import me.ruasus.lrcore.api.event.player.LRPlayerQuitEvent;
import me.ruasus.lrcore.api.model.LRPlayer;

public final class ImplLRPlayerQuitEvent implements LRPlayerQuitEvent {
  private final LRPlayer player;

  public ImplLRPlayerQuitEvent(final LRPlayer player) {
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
