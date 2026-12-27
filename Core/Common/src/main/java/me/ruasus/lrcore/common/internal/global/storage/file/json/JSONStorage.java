package me.ruasus.lrcore.common.internal.global.storage.file.json;

import java.util.concurrent.locks.ReentrantLock;

import me.ruasus.lrcore.common.external.model.manager.MapManager;
import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.external.storage.Repository;
import me.ruasus.lrcore.common.external.storage.Schema;
import me.ruasus.lrcore.common.external.storage.Storage;
import me.ruasus.lrcore.common.internal.global.storage.SchemaValidator;

public final class JSONStorage extends MapManager<String, Schema<?, ?>> implements Storage {
  private final LRPlugin plugin;
  private final ReentrantLock lock = new ReentrantLock();
  private JSONFile file;

  public JSONStorage(final LRPlugin plugin) {
    this.plugin = plugin;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public synchronized <K, V> Repository<K, V> register(final Schema<K, V> schema) {
    SchemaValidator.validate(schema);
    if (file == null)
      file = new JSONFile(plugin);
    final Schema<?, ?> registered = get(schema.name());
    if (registered == null)
      put(schema.name(), schema);
    else if (registered != schema)
      throw new IllegalArgumentException("A different schema is already registered: " + schema.name());
    return new JSONRepository<>(file, lock, schema);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void close() {}
}
