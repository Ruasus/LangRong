package me.ruasus.lrvanish.paper.internal.plugin;

import com.google.auto.service.AutoService;

import me.ruasus.lrcore.common.external.plugin.LRPluginFactory;
import me.ruasus.lrcore.paper.external.plugin.bootstrap.PaperBootstrap;

@AutoService(LRPluginFactory.class)
public final class VanishPaperFactory implements LRPluginFactory<PaperBootstrap> {
  @Override
  public VanishPaper create(PaperBootstrap bootstrap) {
    return new VanishPaper(bootstrap);
  }
}
