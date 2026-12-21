package me.ruasus.lrdiscord.bungee.internal.plugin;

import me.ruasus.lrdiscord.common.internal.proxy.plugin.AbsDiscord;
import me.ruasus.lrcore.bungee.external.plugin.bootstrap.BungeeBootstrap;

public final class DiscordBungee extends AbsDiscord<BungeeBootstrap> {
  public DiscordBungee(final BungeeBootstrap bootstrap) {
    super(bootstrap);
  }
}
