package me.ruasus.lrcore.bungee.internal.model;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.UUID;

import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.connection.Server;

import me.ruasus.lrcore.api.model.LRServer;
import me.ruasus.lrcore.bungee.internal.plugin.CoreBungee;
import me.ruasus.lrcore.common.external.utils.Avatars;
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
  public final String getAvatar() {
    final ProxiedPlayer player = getSession();
    if (player == null)
      return Avatars.get(getUUID());
    try {
      final Object pendingConnection = player.getPendingConnection();
      final Field profileField = pendingConnection.getClass().getDeclaredField("loginProfile");
      profileField.setAccessible(true);
      final Object profile = profileField.get(pendingConnection);
      if (profile == null)
        return Avatars.get(getUUID());
      return Avatars.get(getUUID(), Arrays.stream((Object[]) profile.getClass().getMethod("getProperties").invoke(profile)).filter(property -> {
        try {
          return property.getClass().getMethod("getName").invoke(property).equals("textures");
        } catch (ReflectiveOperationException e) {
          throw new IllegalStateException(e);
        }
      }).map(property -> {
        try {
          return (String) property.getClass().getMethod("getValue").invoke(property);
        } catch (ReflectiveOperationException e) {
          throw new IllegalStateException(e);
        }
      }).findFirst().orElse(null));
    } catch (ReflectiveOperationException e) {
      throw new IllegalStateException("Failed to retrieve player textures.", e);
    }
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final LRServer getCurrentServer() {
    final ProxiedPlayer player = getSession();
    if (player == null)
      return null;
    final Server server = player.getServer();
    return server != null ? getPlugin().getServerManager().getServer(server.getInfo().getName()) : null;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final long getPing() {
    return getSession().getPing();
  }
}
