package me.ruasus.lrhub.purpur.internal.plugin;

import com.google.auto.service.AutoService;

import me.ruasus.lrcore.common.external.plugin.LRPluginFactory;
import me.ruasus.lrcore.purpur.external.plugin.bootstrap.PurpurBootstrap;

@AutoService(LRPluginFactory.class)
public final class HubPurpurFactory implements LRPluginFactory<PurpurBootstrap> {
  @Override
  public HubPurpur create(PurpurBootstrap bootstrap) {
    return new HubPurpur(bootstrap);
  }
}