package me.ruasus.lrvanish.purpur.internal.plugin;

import com.google.auto.service.AutoService;

import me.ruasus.lrcore.common.external.plugin.LRPluginFactory;
import me.ruasus.lrcore.purpur.external.plugin.bootstrap.PurpurBootstrap;

@AutoService(LRPluginFactory.class)
public final class VanishPurpurFactory implements LRPluginFactory<PurpurBootstrap> {
  @Override
  public VanishPurpur create(PurpurBootstrap bootstrap) {
    return new VanishPurpur(bootstrap);
  }
}
