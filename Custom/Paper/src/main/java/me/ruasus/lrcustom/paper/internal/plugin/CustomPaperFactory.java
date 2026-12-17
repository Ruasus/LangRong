package me.ruasus.lrcustom.paper.internal.plugin;

import com.google.auto.service.AutoService;

import me.ruasus.lrcore.common.external.plugin.LRPluginFactory;
import me.ruasus.lrcore.paper.external.plugin.bootstrap.PaperBootstrap;

@AutoService(LRPluginFactory.class)
public final class CustomPaperFactory implements LRPluginFactory<PaperBootstrap> {
  @Override
  public CustomPaper create(PaperBootstrap bootstrap) {
    return new CustomPaper(bootstrap);
  }
}
