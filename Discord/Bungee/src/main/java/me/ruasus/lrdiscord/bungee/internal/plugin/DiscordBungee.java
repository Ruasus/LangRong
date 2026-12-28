package me.ruasus.lrdiscord.bungee.internal.plugin;

import java.util.ArrayList;

import me.ruasus.lrdiscord.common.internal.proxy.plugin.AbsDiscord;
import me.ruasus.lrcore.bungee.external.plugin.bootstrap.BungeeBootstrap;
import me.ruasus.lrcore.common.external.format.StringFormat;

public final class DiscordBungee extends AbsDiscord<BungeeBootstrap> {
  public DiscordBungee(final BungeeBootstrap bootstrap) {
    super(bootstrap);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public ArrayList<String> provideResources() {
    return StringFormat.concat(super.provideResources(), "config.yml");
  }
}
