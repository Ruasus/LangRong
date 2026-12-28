package me.ruasus.lrcore.paper.internal.plugin;

import com.google.auto.service.AutoService;

import me.ruasus.lrcore.common.external.plugin.LRPluginFactory;
import me.ruasus.lrcore.paper.external.plugin.bootstrap.PaperBootstrap;

@AutoService(LRPluginFactory.class)
public final class CorePaperFactory implements LRPluginFactory<PaperBootstrap> {
  /**
   * {@inheritDoc}
   */
  @Override
  public CorePaper create(final PaperBootstrap bootstrap) {
    return new CorePaper(bootstrap);
  }
}
