package me.ruasus.lrdiscord.paper.internal.plugin;

import com.google.auto.service.AutoService;

import me.ruasus.lrcore.common.external.plugin.LRPluginFactory;
import me.ruasus.lrcore.paper.external.plugin.bootstrap.PaperBootstrap;

@AutoService(LRPluginFactory.class)
public final class DiscordPaperFactory implements LRPluginFactory<PaperBootstrap> {
  @Override
  public DiscordPaper create(PaperBootstrap bootstrap) {
    return new DiscordPaper(bootstrap);
  }
}
