package me.ruasus.lrhub.paper.internal.plugin;

import java.util.ArrayList;

import me.ruasus.lrhub.common.internal.backend.plugin.AbsHub;
import me.ruasus.lrcore.paper.external.plugin.bootstrap.PaperBootstrap;
import me.ruasus.lrcore.common.external.format.StringFormat;

public final class HubPaper extends AbsHub<PaperBootstrap> {
  public HubPaper(final PaperBootstrap bootstrap) {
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
