package me.ruasus.lrcore.paper.external.plugin.bootstrap;

import org.bukkit.Bukkit;

import me.ruasus.lrcore.api.platform.Platform;
import me.ruasus.lrcore.bukkit.external.plugin.bootstrap.BukkitBootstrap;
import me.ruasus.lrcore.common.external.command.Sender;
import me.ruasus.lrcore.paper.internal.command.PaperSender;

public class PaperBootstrap extends BukkitBootstrap {
  @Override
  public Platform.Type getType() {
    return Platform.Type.PAPER;
  }

  @Override
  public Sender getConsole() {
    return new PaperSender(Bukkit.getConsoleSender(), plugin);
  }
}
