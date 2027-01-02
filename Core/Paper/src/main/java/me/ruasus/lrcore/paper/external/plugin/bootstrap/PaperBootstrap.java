package me.ruasus.lrcore.paper.external.plugin.bootstrap;

import org.bukkit.Bukkit;

import me.ruasus.lrcore.api.model.LRConsole;
import me.ruasus.lrcore.api.platform.Platform;
import me.ruasus.lrcore.bukkit.external.plugin.bootstrap.BukkitBootstrap;
import me.ruasus.lrcore.paper.internal.console.PaperConsole;

public class PaperBootstrap extends BukkitBootstrap {
  /**
   * {@inheritDoc}
   */
  @Override
  public Platform getType() {
    return Platform.PAPER;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public LRConsole getConsole() {
    return new PaperConsole(Bukkit.getConsoleSender());
  }
}
