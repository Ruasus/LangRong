package me.ruasus.lrcore.common.external.plugin.config;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import me.ruasus.lrcore.common.external.plugin.LRPlugin;

/**
 * Creates a configuration manager for a specific file format.
 */
public abstract class PureConfigManagerFactory {
  public final Optional<PureConfigManager<?>> create(final LRPlugin plugin, final List<Path> files) {
    final PureConfigManager<?> manager = createManager(plugin, files);
    return files.stream().anyMatch(file -> Files.isRegularFile(file) && file.toString().endsWith(manager.getExtension()))
      ? Optional.of(manager)
      : Optional.empty();
  }

  protected abstract PureConfigManager<?> createManager(LRPlugin plugin, List<Path> files);
}
