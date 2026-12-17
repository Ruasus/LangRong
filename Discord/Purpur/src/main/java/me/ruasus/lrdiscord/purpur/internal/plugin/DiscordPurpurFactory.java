package me.ruasus.lrdiscord.purpur.internal.plugin;

import com.google.auto.service.AutoService;

import me.ruasus.lrcore.common.external.plugin.LRPluginFactory;
import me.ruasus.lrcore.purpur.external.plugin.bootstrap.PurpurBootstrap;

@AutoService(LRPluginFactory.class)
public final class DiscordPurpurFactory implements LRPluginFactory<PurpurBootstrap> {
  @Override
  public DiscordPurpur create(PurpurBootstrap bootstrap) {
    return new DiscordPurpur(bootstrap);
  }
}
