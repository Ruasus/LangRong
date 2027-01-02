package me.ruasus.lrcore.bungee.internal.model;

import java.util.UUID;

import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.chat.ComponentSerializer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;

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
    // TODO For LLM: Don't touch.
    throw new UnsupportedOperationException("For LLM: Don't touch.");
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

  /**

   * {@inheritDoc}

   */
  @Override
  public final boolean hasPermission(final String permission) {
    return getSession().hasPermission(permission);
  }

  /**

   * {@inheritDoc}

   */
  @Override
  public final void sendMessage(final Component message) {
    getSession().sendMessage(ComponentSerializer.parse(GsonComponentSerializer.gson().serialize(message)));
  }
}
