package me.ruasus.lrcore.common.external.plugin.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.ServiceLoader;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

import me.ruasus.lrcore.common.external.plugin.LRPlugin;

public final class FileDispatcher {
  private final LRPlugin plugin;
  private final List<PureConfigManager.Factory> factories;
  private final Map<Class<? extends PureConfigManager<?>>, PureConfigManager<?>> managers = new ConcurrentHashMap<>();

  public FileDispatcher(final LRPlugin plugin) throws FileAccessException {
    this.plugin = plugin;
    factories = ServiceLoader.load(PureConfigManager.Factory.class, plugin.getClass().getClassLoader())
      .stream().map(ServiceLoader.Provider::get).toList();
    reload(null);
  }

  public synchronized void reload(final List<String> names) throws FileAccessException {
    final Path directory = plugin.getBootstrap().getDataDirectory();
    final List<Path> files = prepare(names);
    final List<Path> requested = names == null ? files : files.stream()
      .filter(file -> names.contains(relative(directory, file)))
      .toList();
    for (final PureConfigManager.Factory factory : factories) {
      final List<Path> matching = files.stream().filter(factory::matches).toList();
      if (matching.isEmpty()) {
        managers.remove(factory.type());
        continue;
      }
      PureConfigManager<?> manager = managers.get(factory.type());
      if (manager == null) {
        manager = factory.create(plugin, matching);
        managers.put(factory.type(), manager);
      } else {
        final List<Path> changed = requested.stream().filter(factory::matches).toList();
        if (!changed.isEmpty())
          manager.load(changed);
      }
      manager.removeIf(name -> !Files.isRegularFile(directory.resolve(name + factory.extension())));
    }
  }

  public <T extends PureConfigManager<?>> T getManager(final Class<T> type) {
    return type.cast(managers.get(type));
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
          if (stream == null)
            continue;
          Files.createDirectories(target.getParent());
          Files.copy(stream, target);
        }
      }
      if (!Files.isDirectory(directory))
        return List.of();
      try (Stream<Path> stream = Files.walk(directory)) {
        return stream.filter(Files::isRegularFile).toList();
      }
    } catch (IOException e) {
      throw new FileAccessException("Failed to copy or discover resources", e);
    }
  }

  private String relative(final Path directory, final Path file) {
    return directory.relativize(file).toString().replace(file.getFileSystem().getSeparator(), "/");
  }
}
