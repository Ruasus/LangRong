package me.ruasus.lrcore.bungee.internal.listener;

import net.md_5.bungee.api.plugin.Listener;

import me.ruasus.lrcore.common.external.listener.PureListener;
import me.ruasus.lrcore.common.external.plugin.LRPlugin;

public class BungeeListener extends PureListener implements Listener {
  public BungeeListener(LRPlugin plugin) {
    super(plugin);
  }
}
