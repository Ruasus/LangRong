package me.ruasus.lrdiscord.velocity.internal.plugin.DiscordVelocity;

import java.util.List;

import me.ruasus.lrdiscord.common.internal.proxy.plugin.AbsDiscord;
import me.ruasus.lrcore.velocity.external.plugin.bootstrap.VelocityBootstrap;
import me.ruasus.lrcore.common.external.format.StringFormat;

public final class DiscordVelocity extends AbsDiscord<VelocityBootstrap> {
  public DiscordVelocity(final VelocityBootstrap bootstrap) {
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
