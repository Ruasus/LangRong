package me.ruasus.lrcore.common.external.storage.file;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

import me.ruasus.lrcore.common.external.model.manager.MapManager;
import me.ruasus.lrcore.common.external.plugin.LRPlugin;

public abstract class PureFileManager<T> extends MapManager<String, T> implements FileManager {
  private final LRPlugin plugin;

  protected PureFileManager(final LRPlugin plugin) {
    this.plugin = plugin;
  }

  protected abstract T parse(Reader reader) throws IOException;

  protected abstract void write(Writer writer, T root) throws IOException;

  protected abstract SyncResult sync(T template, T user, Set<String> dynamic) throws IOException;

  private T read(final Path file) throws IOException {
    try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
      return parse(reader);
    }
  }
}