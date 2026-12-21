package me.ruasus.lrcore.common.internal.global.event.player;

import me.ruasus.lrcore.api.event.player.LRPlayerGetPrefixEvent;
import me.ruasus.lrcore.api.model.LRPlayer;

public final class ImplLRPlayerGetPrefixEvent implements LRPlayerGetPrefixEvent {
  private final LRPlayer player;
  private volatile String value = "";

  public ImplLRPlayerGetPrefixEvent(final LRPlayer player) {
    this.player = player;
  }

  @Override
  public LRPlayer getPlayer() {
    return player;
  }

  @Override
  public String value() {
    return value;
  }

  @Override
  public void value(final String value) {
    this.value = value;
  }
}
