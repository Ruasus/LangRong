package me.ruasus.lrcore.velocity.internal.model;

import java.util.UUID;

import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.util.GameProfile;

import me.ruasus.lrcore.api.model.LRServer;
import me.ruasus.lrcore.common.external.utils.Avatars;
import me.ruasus.lrcore.common.internal.proxy.model.AbsPlayer;
import me.ruasus.lrcore.velocity.internal.plugin.CoreVelocity;

public final class VelocityPlayer extends AbsPlayer<CoreVelocity, Player> {
  public VelocityPlayer(CoreVelocity plugin, Player player) {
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
    return getSession().getUsername();
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final String getAvatar() {
    final Player player = getSession();
    return Avatars.get(getUUID(), player != null ? player.getGameProfile().getProperties().stream().filter(property -> property.getName().equals("textures")).map(GameProfile.Property::getValue).findFirst().orElse(null) : null);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final LRServer getCurrentServer() {
    final Player player = getSession();
    return player != null ? player.getCurrentServer().map(connection -> getPlugin().getServerManager().getServer(connection.getServerInfo().getName())).orElse(null) : null;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final long getPing() {
    return getSession().getPing();
  }
}
