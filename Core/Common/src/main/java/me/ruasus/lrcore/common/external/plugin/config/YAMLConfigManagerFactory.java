package me.ruasus.lrcore.common.external.plugin.config;

import java.nio.file.Path;
import java.util.List;

import com.google.auto.service.AutoService;

import me.ruasus.lrcore.common.external.plugin.LRPlugin;

@AutoService(PureConfigManager.Factory.class)
public final class YAMLConfigManagerFactory implements PureConfigManager.Factory {
  /**
   * {@inheritDoc}
   */
  @Override
  public String extension() {
    return YAMLConfigManager.EXTENSION;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public Class<? extends PureConfigManager<?>> type() {
    return YAMLConfigManager.class;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public PureConfigManager<?> create(final LRPlugin plugin, final List<Path> files) {
    return new YAMLConfigManager(plugin, files);
  }
}
