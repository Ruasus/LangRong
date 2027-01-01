package me.ruasus.lrcore.velocity.internal.model;

import java.util.UUID;

import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.util.GameProfile;

import me.ruasus.lrcore.api.LRProvider;
import me.ruasus.lrcore.api.model.LRServer;
import me.ruasus.lrcore.common.external.utils.Avatars;
import me.ruasus.lrcore.common.internal.global.plugin.PureCore;
import me.ruasus.lrcore.common.internal.proxy.model.AbsPlayer;

public final class VelocityPlayer extends AbsPlayer<Player> {
  public VelocityPlayer(Player player) {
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
    return getSession().getCurrentServer().map(connection -> ((PureCore<?>) LRProvider.get()).getServerManager().getServer(connection.getServerInfo().getName())).orElse(null);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final long getPing() {
    return getSession().getPing();
  }
}
