package me.ruasus.lrcore.bukkit.internal.listener;

import org.bukkit.event.Listener;

import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.internal.global.listener.PureListener;

public class BukkitListener extends PureListener implements Listener {
  public BukkitListener(LRPlugin plugin) {
    super(plugin);
  }
}
