package me.ruasus.lrcore.common.internal.global.event.player;

import me.ruasus.lrcore.api.event.player.LRPlayerSwitchEvent;
import me.ruasus.lrcore.api.model.LRPlayer;

public final class ImplLRPlayerSwitchEvent implements LRPlayerSwitchEvent {
  private final LRPlayer player;

  public ImplLRPlayerSwitchEvent(final LRPlayer player) {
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
