package me.ruasus.lrcore.bukkit.internal.model;

import java.util.UUID;

import net.md_5.bungee.chat.ComponentSerializer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;

import org.bukkit.entity.Player;

import me.ruasus.lrcore.common.external.utils.Avatars;
import me.ruasus.lrcore.common.internal.backend.model.AbsPlayer;

public final class BukkitPlayer extends AbsPlayer<Player> {
  public BukkitPlayer(Player player) {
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
    return Avatars.get(getUUID(), getSession().getPlayerProfile().getTextures().getSkin());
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
    getSession().spigot().sendMessage(ComponentSerializer.parse(GsonComponentSerializer.gson().serialize(message)));
  }
}
