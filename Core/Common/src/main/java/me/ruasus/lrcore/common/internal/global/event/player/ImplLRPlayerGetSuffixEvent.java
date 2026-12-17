package me.ruasus.lrcore.common.internal.global.event.player;

import me.ruasus.lrcore.api.event.player.LRPlayerGetSuffixEvent;
import me.ruasus.lrcore.api.model.LRPlayer;

public final class ImplLRPlayerGetSuffixEvent implements LRPlayerGetSuffixEvent {
  private final LRPlayer player;
  private volatile String value = "";

  public ImplLRPlayerGetSuffixEvent(final LRPlayer player) {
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
