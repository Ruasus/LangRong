package me.ruasus.lrcore.common.external.plugin.config;

import java.nio.file.Path;
import java.util.List;

import com.google.auto.service.AutoService;

import me.ruasus.lrcore.common.external.plugin.LRPlugin;

@AutoService(PureConfigManager.Factory.class)
public final class JSONConfigManagerFactory implements PureConfigManager.Factory {
  /**
   * {@inheritDoc}
   */
  @Override
  public String extension() {
    return JSONConfigManager.EXTENSION;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public Class<? extends PureConfigManager<?>> type() {
    return JSONConfigManager.class;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public PureConfigManager<?> create(final LRPlugin plugin, final List<Path> files) {
    return new JSONConfigManager(plugin, files);
  }
}
