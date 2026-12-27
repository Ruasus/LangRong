package me.ruasus.lrcore.folia.external.plugin.bootstrap;

import me.ruasus.lrcore.api.platform.Platform;
import me.ruasus.lrcore.paper.external.plugin.bootstrap.PaperBootstrap;

public final class FoliaBootstrap extends PaperBootstrap {
  /**
   * {@inheritDoc}
   */
  @Override
  public Platform.Type getType() {
    return Platform.Type.FOLIA;
  }
}
