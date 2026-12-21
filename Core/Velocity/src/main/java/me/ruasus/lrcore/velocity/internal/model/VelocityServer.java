package me.ruasus.lrcore.velocity.internal.model;

import com.velocitypowered.api.proxy.server.RegisteredServer;

import me.ruasus.lrcore.common.internal.proxy.model.AbsServer;

public final class VelocityServer extends AbsServer {
  public VelocityServer(final RegisteredServer server) {
    super(server.getServerInfo().getName());
  }
}