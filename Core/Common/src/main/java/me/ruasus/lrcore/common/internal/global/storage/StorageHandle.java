package me.ruasus.lrcore.common.internal.global.storage;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

import me.ruasus.lrcore.common.external.model.manager.MapManager;
import me.ruasus.lrcore.common.external.storage.Repository;
import me.ruasus.lrcore.common.external.storage.Schema;
import me.ruasus.lrcore.common.external.storage.Storage;

public final class StorageHandle extends MapManager<String, Repository<?, ?>> implements Storage {
  private final ReadWriteLock lock = new ReentrantReadWriteLock();
  private Storage storage;

  public StorageHandle(final Storage storage) {
    this.storage = Objects.requireNonNull(storage, "Storage cannot be null.");
  }

  /**
   * Replaces the active storage.
   */
  public void replace(final Storage storage) {
    Objects.requireNonNull(storage, "Storage cannot be null.");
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
        forEach((name, repository) -> repositories.put(name,
          Objects.requireNonNull(storage.register(((RepositoryAdapter<?, ?>) repository).getSchema()), "Storage provider returned a null repository.")));
      } catch (final RuntimeException | Error exception) {
        try {
          storage.close();
        } catch (final RuntimeException | Error closeException) {
          exception.addSuppressed(closeException);
        }
        throw exception;
      }

      final Storage previous = this.storage;
      this.storage = storage;
      forEach((name, repository) -> ((RepositoryAdapter<?, ?>) repository).replace(repositories.get(name)));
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
    SchemaValidator.validate(schema);
    lock.writeLock().lock();
    try {
      if (storage == null)
        throw new IllegalStateException("Storage is closed.");

      final Repository<?, ?> registered = get(schema.name());
      if (registered != null) {
        final RepositoryAdapter<K, V> adapter = (RepositoryAdapter<K, V>) registered;
        if (adapter.getSchema() != schema)
          throw new IllegalArgumentException("A different schema is already registered: " + schema.name());
        return adapter;
      }

      final Repository<K, V> delegate = Objects.requireNonNull(storage.register(schema), "Storage provider returned a null repository.");
      final RepositoryAdapter<K, V> repository = new RepositoryAdapter<>(lock.readLock(), schema, delegate);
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
        forEach((name, repository) -> ((RepositoryAdapter<?, ?>) repository).close());
        removeIf(name -> true);
        previous.close();
      }
    } finally {
      lock.writeLock().unlock();
    }
  }
}