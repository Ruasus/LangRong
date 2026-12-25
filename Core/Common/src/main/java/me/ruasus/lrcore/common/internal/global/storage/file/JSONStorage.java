package me.ruasus.lrcore.common.internal.global.storage.file;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.external.storage.Repository;
import me.ruasus.lrcore.common.external.storage.Schema;
import me.ruasus.lrcore.common.external.storage.Storage;

public final class JSONStorage implements Storage {
  private final Map<LRPlugin, JSONFile> files = new ConcurrentHashMap<>();

  /**
   * {@inheritDoc}
   */
  @Override
  public <K, V> Repository<K, V> register(final LRPlugin plugin, final Schema<K, V> schema) {
    Objects.requireNonNull(plugin);
    Objects.requireNonNull(schema);
    return files.computeIfAbsent(plugin, JSONFile::new).register(schema);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void unregister(final LRPlugin plugin) {
    files.remove(plugin);
  }
}
