package me.ruasus.lrdiscord.velocity.internal.plugin;

import me.ruasus.lrdiscord.common.internal.proxy.plugin.AbsDiscord;
import me.ruasus.lrcore.velocity.external.plugin.bootstrap.VelocityBootstrap;

public final class DiscordVelocity extends AbsDiscord<VelocityBootstrap> {
  public DiscordVelocity(final VelocityBootstrap bootstrap) {
    super(bootstrap);
  }
}
