package me.ruasus.lrcore.bungee.internal.model;

import java.util.UUID;

import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.connection.Server;

import me.ruasus.lrcore.api.LRProvider;
import me.ruasus.lrcore.api.model.LRServer;
import me.ruasus.lrcore.common.internal.proxy.model.AbsPlayer;

public final class BungeePlayer extends AbsPlayer<ProxiedPlayer> {
  public BungeePlayer(ProxiedPlayer player) {
    super(player);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final UUID getUUID() {
    return getSession().getUniqueId();
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final String getName() {
    return getSession().getName();
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final String getAvatar() {
    // TODO Skipped for now (not supported).
    throw new UnsupportedOperationException("Skipped for now (not supported).");
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final LRServer getCurrentServer() {
    final Server server = getSession().getServer();
    if (server == null)
      return null;
    return LRProvider.get().getServerManager().getServer(server.getInfo().getName());
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final long getPing() {
    return getSession().getPing();
  }
}
