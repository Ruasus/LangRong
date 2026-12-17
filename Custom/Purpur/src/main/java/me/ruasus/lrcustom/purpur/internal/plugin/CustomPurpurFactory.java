package me.ruasus.lrcustom.purpur.internal.plugin;

import com.google.auto.service.AutoService;

import me.ruasus.lrcore.common.external.plugin.LRPluginFactory;
import me.ruasus.lrcore.purpur.external.plugin.bootstrap.PurpurBootstrap;

@AutoService(LRPluginFactory.class)
public final class CustomPurpurFactory implements LRPluginFactory<PurpurBootstrap> {
  @Override
  public CustomPurpur create(PurpurBootstrap bootstrap) {
    return new CustomPurpur(bootstrap);
  }
}
