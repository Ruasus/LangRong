package me.ruasus.lrdiscord.bukkit.internal.plugin;

import me.ruasus.lrdiscord.common.internal.backend.plugin.AbsDiscord;
import me.ruasus.lrcore.bukkit.external.plugin.bootstrap.BukkitBootstrap;

public final class DiscordBukkit extends AbsDiscord<BukkitBootstrap> {
  public DiscordBukkit(final BukkitBootstrap bootstrap) {
    super(bootstrap);
  }
}
