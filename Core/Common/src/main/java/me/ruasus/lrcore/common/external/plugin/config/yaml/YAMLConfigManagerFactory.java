package me.ruasus.lrcore.common.external.plugin.config.yaml;

import java.nio.file.Path;
import java.util.List;

import com.google.auto.service.AutoService;

import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.external.plugin.config.PureConfigManagerFactory;

@AutoService(PureConfigManagerFactory.class)
public final class YAMLConfigManagerFactory extends PureConfigManagerFactory {
  /**
   * {@inheritDoc}
   */
  @Override
  protected YAMLConfigManager createManager(final LRPlugin plugin, final List<Path> files) {
    return new YAMLConfigManager(plugin, files);
  }
}
