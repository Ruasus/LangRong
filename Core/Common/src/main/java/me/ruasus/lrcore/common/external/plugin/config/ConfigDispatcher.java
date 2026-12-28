package me.ruasus.lrcore.common.external.plugin.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.ServiceLoader;
import java.util.stream.Stream;

import me.ruasus.lrcore.common.external.file.FileAccessException;
import me.ruasus.lrcore.common.external.model.manager.MapManager;
import me.ruasus.lrcore.common.external.plugin.LRPlugin;

public final class ConfigDispatcher extends MapManager<PureConfigManagerFactory, PureConfigManager<?>> {
  private final LRPlugin plugin;
  private final List<PureConfigManagerFactory> factories;
  private final List<Runnable> reloadListeners = new ArrayList<>();

  public ConfigDispatcher(final LRPlugin plugin) throws FileAccessException {
    this.plugin = plugin;
    factories = ServiceLoader.load(PureConfigManagerFactory.class, plugin.getClass().getClassLoader()).stream().map(ServiceLoader.Provider::get).toList();
    reload(null);
  }

  public synchronized void reload(final List<String> names) throws FileAccessException {
    final Path directory = plugin.getBootstrap().getDataDirectory();
    final List<Path> files = prepare(names);
    final List<Path> requested = names == null ? files : files.stream().filter(file -> names.contains(directory.relativize(file).toString()
        .replace(file.getFileSystem().getSeparator(), "/"))).toList();
    for (final PureConfigManagerFactory factory : factories) {
      final PureConfigManager<?> manager = get(factory);
      if (manager == null)
        factory.create(plugin, files).ifPresent(created -> put(factory, created));
      else if (!manager.update(files, requested, directory))
        remove(factory);
    }
    if (names == null || names.contains("config.yml"))
      List.copyOf(reloadListeners).forEach(Runnable::run);
  }

  public synchronized void addReloadListener(final Runnable listener) {
    reloadListeners.add(listener);
  }

  public synchronized void removeReloadListener(final Runnable listener) {
    reloadListeners.remove(listener);
  }

  public <T extends PureConfigManager<?>> T getManager(final Class<T> type) {
    return getAll().values().stream().filter(type::isInstance).map(type::cast).findFirst().orElse(null);
  }

  private List<Path> prepare(final List<String> names) throws FileAccessException {
    final Path directory = plugin.getBootstrap().getDataDirectory();
    try {
      for (final String resource : plugin.provideResources()) {
        if (names != null && !names.contains(resource))
          continue;
        final Path target = directory.resolve(resource);
        if (Files.isRegularFile(target))
          continue;
        try (InputStream stream = plugin.getBootstrap().getResourceStream(resource)) {
          if (stream != null) {
            Files.createDirectories(target.getParent());
            Files.copy(stream, target);
          }
        }
      }
      if (!Files.isDirectory(directory))
        return List.of();
      try (Stream<Path> stream = Files.walk(directory)) {
        return stream.filter(Files::isRegularFile).toList();
      }
    } catch (final IOException exception) {
      throw new FileAccessException("Failed to copy or discover resources", exception);
    }
  }

}