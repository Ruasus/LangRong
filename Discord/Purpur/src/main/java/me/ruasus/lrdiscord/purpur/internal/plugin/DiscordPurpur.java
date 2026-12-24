package me.ruasus.lrdiscord.purpur.internal.plugin.DiscordPurpur;

import java.util.List;

import me.ruasus.lrdiscord.common.internal.backend.plugin.AbsDiscord;
import me.ruasus.lrcore.purpur.external.plugin.bootstrap.PurpurBootstrap;
import me.ruasus.lrcore.common.external.format.StringFormat;

public final class DiscordPurpur extends AbsDiscord<PurpurBootstrap> {
  public DiscordPurpur(final PurpurBootstrap bootstrap) {
    super(bootstrap);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public List<String> provideResources() {
    return StringFormat.concat(super.provideResources(), "config.yml");
  }
}
