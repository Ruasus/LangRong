package me.ruasus.lrcore.common.internal.global.storage;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

import me.ruasus.lrcore.common.external.storage.Repository;
import me.ruasus.lrcore.common.external.storage.Schema;
import me.ruasus.lrcore.common.external.storage.Storage;

public final class StorageHandle implements Storage {
  private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();
  private final Map<String, Schema<?, ?>> schemas = new LinkedHashMap<>();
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
        for (final Schema<?, ?> schema : schemas.values()) {
          storage.register(schema);
        }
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
      final Repository<K, V> repository = storage.register(schema);
      schemas.put(schema.name(), schema);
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
      storage = null;
      previous.close();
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
