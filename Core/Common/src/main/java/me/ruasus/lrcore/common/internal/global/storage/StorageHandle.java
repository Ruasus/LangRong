package me.ruasus.lrcore.common.internal.global.storage;

import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.function.Function;

import me.ruasus.lrcore.common.external.model.manager.MapManager;
import me.ruasus.lrcore.common.external.storage.Repository;
import me.ruasus.lrcore.common.external.storage.Schema;
import me.ruasus.lrcore.common.external.storage.Storage;

public final class StorageHandle extends MapManager<String, Schema<?, ?>> implements Storage {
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
      try {
        forEach((name, schema) -> storage.register(schema));
      } catch (final RuntimeException | Error exception) {
        storage.close();
        throw exception;
      }
      final Storage previous = this.storage;
      this.storage = storage;
      previous.close();
    } finally {
      lock.writeLock().unlock();
    }
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public <K, V> Repository<K, V> register(final Schema<K, V> schema) {
    lock.writeLock().lock();
    try {
      storage.register(schema);
      put(schema.name(), schema);
    } finally {
      lock.writeLock().unlock();
    }
    return new RepositoryAdapter<>() {
      /**
       * {@inheritDoc}
       */
      @Override
      protected <T> T use(final Function<Repository<K, V>, T> action) {
        return StorageHandle.this.use(schema, action);
      }
    };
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
        previous.close();
      }
    } finally {
      lock.writeLock().unlock();
    }
  }

  private <K, V, T> T use(final Schema<K, V> schema, final Function<Repository<K, V>, T> action) {
    lock.readLock().lock();
    try {
      return action.apply(storage.register(schema));
    } finally {
      lock.readLock().unlock();
    }
  }
}