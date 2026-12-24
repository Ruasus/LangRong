package me.ruasus.lrcore.common.external.plugin.config;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import com.google.auto.service.AutoService;

import me.ruasus.lrcore.common.external.plugin.LRPlugin;

@AutoService(PureConfigManagerFactory.class)
public final class JSONConfigManagerFactory implements PureConfigManagerFactory {
  /**
   * {@inheritDoc}
   */
  @Override
  public Optional<PureConfigManager<?>> create(final LRPlugin plugin, final List<Path> files) {
    if (files.stream().noneMatch(file -> Files.isRegularFile(file) && file.toString().endsWith(JSONConfigManager.EXTENSION)))
      return Optional.empty();
    return Optional.of(new JSONConfigManager(plugin, files));
  }
}
