package me.ruasus.lrcore.velocity.internal.model;

import java.util.UUID;

import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.util.GameProfile;

import net.kyori.adventure.text.Component;

import me.ruasus.lrcore.api.model.LRServer;
import me.ruasus.lrcore.common.external.utils.Avatars;
import me.ruasus.lrcore.common.internal.proxy.model.AbsPlayer;
import me.ruasus.lrcore.velocity.internal.plugin.CoreVelocity;

/**
 * Represents a Velocity player.
 */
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
    return Avatars.get(getUUID(), getSession().getGameProfile().getProperties().stream().filter(property -> property.getName().equals("textures")).map(GameProfile.Property::getValue).findFirst().orElse(null));
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final LRServer getCurrentServer() {
    return getSession().getCurrentServer().map(connection -> getPlugin().getServerManager().getServer(connection.getServerInfo().getName())).orElse(null);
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
    getSession().sendMessage(message);
  }
}
