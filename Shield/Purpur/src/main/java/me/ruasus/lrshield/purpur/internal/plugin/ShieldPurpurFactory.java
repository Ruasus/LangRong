package me.ruasus.lrshield.purpur.internal.plugin;

import com.google.auto.service.AutoService;

import me.ruasus.lrcore.common.external.plugin.LRPluginFactory;
import me.ruasus.lrcore.purpur.external.plugin.bootstrap.PurpurBootstrap;

@AutoService(LRPluginFactory.class)
public final class ShieldPurpurFactory implements LRPluginFactory<PurpurBootstrap> {
  @Override
  public ShieldPurpur create(PurpurBootstrap bootstrap) {
    return new ShieldPurpur(bootstrap);
  }
}
