package me.ruasus.lrcore.common.external.plugin.config.json;

import java.nio.file.Path;
import java.util.List;

import com.google.auto.service.AutoService;

import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.external.plugin.config.PureConfigManagerFactory;

@AutoService(PureConfigManagerFactory.class)
public final class JSONConfigManagerFactory extends PureConfigManagerFactory {
  /**
   * {@inheritDoc}
   */
  @Override
  protected JSONConfigManager createManager(final LRPlugin plugin, final List<Path> files) {
    return new JSONConfigManager(plugin, files);
  }
}
