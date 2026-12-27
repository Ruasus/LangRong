package me.ruasus.lrcore.bukkit.internal.model;

import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import me.ruasus.lrcore.bukkit.internal.plugin.CoreBukkit;
import me.ruasus.lrcore.common.external.utils.Avatars;
import me.ruasus.lrcore.common.internal.backend.model.AbsPlayer;

public final class BukkitPlayer extends AbsPlayer<CoreBukkit, Player> {
  public BukkitPlayer(CoreBukkit plugin, Player player) {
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
    return Avatars.get(getUUID(), getOfflinePlayer().getPlayerProfile().getTextures().getSkin());
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final String getWorld() {
    return getSession().getWorld().getName();
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final long getPing() {
    return getSession().getPing();
  }

  private OfflinePlayer getOfflinePlayer() {
    return Bukkit.getOfflinePlayer(getUUID());
  }
}
