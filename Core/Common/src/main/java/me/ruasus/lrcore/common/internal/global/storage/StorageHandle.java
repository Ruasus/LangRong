package me.ruasus.lrcore.common.internal.global.storage;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

import me.ruasus.lrcore.common.external.model.manager.MapManager;
import me.ruasus.lrcore.common.external.storage.Repository;
import me.ruasus.lrcore.common.external.storage.Schema;
import me.ruasus.lrcore.common.external.storage.Storage;

public final class StorageHandle extends MapManager<String, RepositoryAdapter<?, ?>> implements Storage {
  private final ReadWriteLock lock = new ReentrantReadWriteLock();
  private Storage storage;

  public StorageHandle(final Storage storage) {
    this.storage = storage;
  }

  /**
   * Replaces the active storage.
   */
  public void replace(final Storage storage) {
    lock.writeLock().lock();
    try {
      if (this.storage == null) {
        storage.close();
        throw new IllegalStateException("Storage is closed.");
      }
      if (this.storage == storage)
        return;

      final Map<String, Repository<?, ?>> repositories = new HashMap<>();
      try {
        forEach((name, repository) -> repositories.put(name, storage.register(repository.getSchema())));
      } catch (final RuntimeException | Error exception) {
        storage.close();
        throw exception;
      }

      final Storage previous = this.storage;
      this.storage = storage;
      forEach((name, repository) -> repository.replace(repositories.get(name)));
      previous.close();
    } finally {
      lock.writeLock().unlock();
    }
  }

  /**
   * {@inheritDoc}
   */
  @Override
  @SuppressWarnings("unchecked")
  public <K, V> Repository<K, V> register(final Schema<K, V> schema) {
    lock.writeLock().lock();
    try {
      if (storage == null)
        throw new IllegalStateException("Storage is closed.");

      final RepositoryAdapter<K, V> registered = (RepositoryAdapter<K, V>) get(schema.name());
      if (registered != null) {
        if (registered.getSchema() != schema)
          throw new IllegalArgumentException("A different schema is already registered: " + schema.name());
        return registered;
      }

      final RepositoryAdapter<K, V> repository = new RepositoryAdapter<>(lock.readLock(), schema, storage.register(schema));
      put(schema.name(), repository);
      return repository;
    } finally {
      lock.writeLock().unlock();
    }
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void close() {
    lock.writeLock().lock();
    try {
      final Storage previous = storage;
      if (previous != null) {
        storage = null;
        forEach((name, repository) -> repository.close());
        previous.close();
      }
    } finally {
      lock.writeLock().unlock();
    }
  }
}