package me.ruasus.lrcore.api.event.player;

import me.ruasus.lrcore.api.event.LREvent;
import me.ruasus.lrcore.api.model.LRPlayer;

/**
 * Allows plugins to provide or modify a player's suffix.
 */
public interface LRPlayerGetSuffixEvent extends LREvent {
  LRPlayer getPlayer();

  String value();

  void value(String value);
}
