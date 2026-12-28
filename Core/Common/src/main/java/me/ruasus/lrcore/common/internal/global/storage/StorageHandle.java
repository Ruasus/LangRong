package me.ruasus.lrcore.common.internal.global.storage;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

import me.ruasus.lrcore.common.external.model.manager.MapManager;
import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.external.plugin.config.ConfigDispatcher;
import me.ruasus.lrcore.common.external.storage.Repository;
import me.ruasus.lrcore.common.external.storage.Schema;
import me.ruasus.lrcore.common.external.storage.Storage;

public final class StorageHandle extends MapManager<String, Repository<?, ?>> implements Storage {
  private final LRPlugin plugin;
  private final ConfigDispatcher dispatcher;
  private final ConfigDispatcher coreDispatcher;
  private final PureStorageManager storageManager;
  private final ReadWriteLock lock = new ReentrantReadWriteLock();
  private final Runnable reloadListener = this::reload;
  private Storage storage;
  private volatile boolean closed;

  public StorageHandle(final LRPlugin plugin, final ConfigDispatcher dispatcher, final ConfigDispatcher coreDispatcher,
      final PureStorageManager storageManager, final Storage storage) {
    this.plugin = plugin;
    this.dispatcher = dispatcher;
    this.coreDispatcher = coreDispatcher;
    this.storageManager = storageManager;
    this.storage = storage;
    dispatcher.addReloadListener(reloadListener);
    if (dispatcher != coreDispatcher)
      coreDispatcher.addReloadListener(reloadListener);
  }

  private void reload() {
    plugin.getBootstrap().getScheduler().executeAsync(() -> {
      synchronized (plugin) {
        if (!closed) {
          final Storage replacement = storageManager.createBackend(plugin).orElse(null);
          replace(replacement);
        }
      }
    });
  }

  private void replace(final Storage storage) {
    lock.writeLock().lock();
    try {
      if (closed) {
        if (storage != null)
          storage.close();
        return;
      }
      if (this.storage == storage)
        return;

      final Map<String, Repository<?, ?>> repositories = new HashMap<>();
      try {
        if (storage != null)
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
      if (previous != null)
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
      if (closed || storage == null)
        throw new IllegalStateException("Storage is not available.");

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
    closed = true;
    dispatcher.removeReloadListener(reloadListener);
    if (dispatcher != coreDispatcher)
      coreDispatcher.removeReloadListener(reloadListener);
    lock.writeLock().lock();
    try {
      forEach((name, repository) -> ((RepositoryAdapter<?, ?>) repository).close());
      removeIf(name -> true);
      final Storage previous = storage;
      storage = null;
      if (previous != null)
        previous.close();
    } finally {
      lock.writeLock().unlock();
    }
  }
}
