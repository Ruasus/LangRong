package me.ruasus.lrcore.bukkit.internal.model;

import org.bukkit.Bukkit;

import me.ruasus.lrcore.common.internal.backend.model.AbsServer;

public final class BukkitServer extends AbsServer {
  public BukkitServer(final String id) {
    super(id);
  }

  @Override
  public int getMaxPlayers() {
    return Bukkit.getMaxPlayers();
  }
}