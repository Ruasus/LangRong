package me.ruasus.lrdiscord.bukkit.internal.plugin.DiscordBukkit;

import java.util.List;

import me.ruasus.lrdiscord.common.internal.backend.plugin.AbsDiscord;
import me.ruasus.lrcore.bukkit.external.plugin.bootstrap.BukkitBootstrap;
import me.ruasus.lrcore.common.external.format.StringFormat;

public final class DiscordBukkit extends AbsDiscord<BukkitBootstrap> {
  public DiscordBukkit(final BukkitBootstrap bootstrap) {
    super(bootstrap);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public List<String> provideResources() {
    return StringFormat.concat(super.provideResources(), "config.yml", "discord.json");
  }
}
