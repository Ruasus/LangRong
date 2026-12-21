package me.ruasus.lrcore.bungee.internal.model;

import java.util.UUID;

import net.md_5.bungee.api.connection.ProxiedPlayer;

import me.ruasus.lrcore.bungee.internal.plugin.CoreBungee;
import me.ruasus.lrcore.common.internal.proxy.model.AbsPlayer;

public final class BungeePlayer extends AbsPlayer<CoreBungee, ProxiedPlayer> {
  public BungeePlayer(CoreBungee plugin, ProxiedPlayer player) {
    super(plugin, player);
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
  public final long getPing() {
    return getSession().getPing();
  }
}