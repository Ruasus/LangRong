package me.ruasus.lrcore.bungee.internal.model;

import net.md_5.bungee.api.config.ServerInfo;

import me.ruasus.lrcore.common.internal.proxy.model.AbsServer;

public final class BungeeServer extends AbsServer {
  public BungeeServer(final ServerInfo server) {
    super(server.getName());
  }
}