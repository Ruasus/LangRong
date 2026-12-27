package me.ruasus.lrcore.api.event.player;

import me.ruasus.lrcore.api.event.LREvent;
import me.ruasus.lrcore.api.model.LRPlayer;

public interface LRPlayerQuitEvent extends LREvent {
  LRPlayer getPlayer();
}
