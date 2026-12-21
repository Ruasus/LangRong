package me.ruasus.lrdiscord.paper.internal.plugin;

import me.ruasus.lrdiscord.common.internal.backend.plugin.AbsDiscord;
import me.ruasus.lrcore.paper.external.plugin.bootstrap.PaperBootstrap;

public final class DiscordPaper extends AbsDiscord<PaperBootstrap> {
  public DiscordPaper(final PaperBootstrap bootstrap) {
    super(bootstrap);
  }
}
