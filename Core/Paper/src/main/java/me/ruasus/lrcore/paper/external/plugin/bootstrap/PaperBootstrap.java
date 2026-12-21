package me.ruasus.lrcore.paper.external.plugin.bootstrap;

import me.ruasus.lrcore.api.platform.Platform;
import me.ruasus.lrcore.bukkit.external.plugin.bootstrap.BukkitBootstrap;

public class PaperBootstrap extends BukkitBootstrap {
  @Override
  public Platform.Type getType() {
    return Platform.Type.PAPER;
  }
}