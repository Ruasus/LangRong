package me.ruasus.lrdiscord.paper.internal.plugin;

import java.util.ArrayList;

import me.ruasus.lrdiscord.common.internal.backend.plugin.AbsDiscord;
import me.ruasus.lrcore.paper.external.plugin.bootstrap.PaperBootstrap;
import me.ruasus.lrcore.common.external.format.StringFormat;

public final class DiscordPaper extends AbsDiscord<PaperBootstrap> {
  public DiscordPaper(final PaperBootstrap bootstrap) {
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
