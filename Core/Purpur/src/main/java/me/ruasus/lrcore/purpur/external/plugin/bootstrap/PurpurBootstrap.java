package me.ruasus.lrcore.purpur.external.plugin.bootstrap;

import me.ruasus.lrcore.api.platform.Platform;
import me.ruasus.lrcore.paper.external.plugin.bootstrap.PaperBootstrap;

public final class PurpurBootstrap extends PaperBootstrap {
  @Override
  public Platform.Type getType() {
    return Platform.Type.PURPUR;
  }
}