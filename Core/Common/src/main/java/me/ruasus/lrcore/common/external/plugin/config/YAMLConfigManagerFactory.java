package me.ruasus.lrcore.common.external.plugin.config;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import com.google.auto.service.AutoService;

import me.ruasus.lrcore.common.external.plugin.LRPlugin;

@AutoService(PureConfigManagerFactory.class)
public final class YAMLConfigManagerFactory implements PureConfigManagerFactory {
  /**
   * {@inheritDoc}
   */
  @Override
  public PureConfigManager<?> create(final LRPlugin plugin, final List<Path> files) {
    if (files.stream().noneMatch(file -> Files.isRegularFile(file) && file.toString().endsWith(YAMLConfigManager.EXTENSION)))
      return null;
    return new YAMLConfigManager(plugin, files);
  }
}
