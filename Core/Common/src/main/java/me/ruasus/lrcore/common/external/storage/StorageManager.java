package me.ruasus.lrcore.common.external.storage;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.function.Function;

import me.ruasus.lrcore.common.external.storage.file.ConfigSource;
import me.ruasus.lrcore.common.external.storage.sql.Dialect;
import me.ruasus.lrcore.common.external.storage.sql.SQLManager;
import me.ruasus.lrcore.common.external.storage.sql.embedded.H2;
import me.ruasus.lrcore.common.external.storage.sql.embedded.SQLite;
import me.ruasus.lrcore.common.external.utils.Strings;

public final class StorageManager {
  private final Map<String, Schema<?, ?>> schemas = new HashMap<>();
  private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();
  private final ConfigSource config;
  private final Path directory;
  private volatile Active active;
  private volatile Settings settings;

  public StorageManager(final ConfigSource config, final Path directory) {
    this.config = config;
    this.directory = directory;
    makeIfChanged();
  }

  public synchronized boolean makeIfChanged() {
    final Settings next = read();
    if (next.equals(settings))
      return false;
    final Storage storage = create(next);
    final Active replacement = new Active(storage);
    try {
      for (final Schema<?, ?> schema : schemas.values())
        replacement.repositories().put(schema.name(), storage.repository(schema));
    } catch (RuntimeException e) {
      storage.close();
      throw e;
    }
    final Active previous;
    lock.writeLock().lock();
    try {
      previous = active;
      active = replacement;
    } finally {
      lock.writeLock().unlock();
    }
    settings = next;
    if (previous != null)
      previous.storage().close();
    return true;
  }

  public synchronized <K, V> Repository<K, V> repository(final Schema<K, V> schema) {
    schemas.put(schema.name(), schema);
    active.repositories().computeIfAbsent(schema.name(), name -> active.storage().repository(schema));
    return new Handle<>(schema.name());
  }

  private static Dialect provideDialect(final Method.Type type) {
    return switch (type) {
      case H2 -> new H2();
      case SQLITE -> new SQLite();
      default -> throw new IllegalArgumentException(type + " is not a SQL storage type.");
    };
  }

  private Storage create(final Settings settings) {
    return switch (settings) {
      case Settings.Embedded embedded -> {
        final Dialect dialect = provideDialect(embedded.type());
        yield new SQLManager(dialect, new SQLManager.Config(dialect.url(embedded, directory), "", "", embedded.prefix(), 10, 2, 5000, 600000, 1800000));
      }
      default -> throw new UnsupportedOperationException("Undeveloped operation.");
    };
  }

  private Settings read() {
    final String method = Strings.upper(config.getString("storage.method", "H2"));
    final Method.Type type;
    try {
      type = Method.Type.valueOf(method);
    } catch (IllegalArgumentException e) {
      throw new IllegalArgumentException("Unknown storage.method: " + method, e);
    }
    return switch (type.getCategory()) {
      case DOCUMENT -> new Settings.Document(type, config.getString("storage.data.address", "localhost"), config.getString("storage.data.username", ""), config.getString("storage.data.password", ""), config.getString("storage.data.database", "minecraft"), config.getString("storage.data.table_prefix", "lr_"), config.getString("storage.data.params", ""));
      case EMBEDDED -> new Settings.Embedded(type, config.getString("storage.data.table_prefix", "lr_"), config.getString("storage.data.params", ""));
      case FILE -> new Settings.Local(type);
      case RELATIONAL -> new Settings.Relational(type, config.getString("storage.data.address", "localhost"), config.getString("storage.data.username", ""), config.getString("storage.data.password", ""), config.getString("storage.data.database", "minecraft"), config.getString("storage.data.table_prefix", "lr_"), config.getString("storage.data.params", ""), config.getInt("storage.data.pool.maximum_pool_size", 10), config.getInt("storage.data.pool.minimum_idle", 2), config.getLong("storage.data.pool.connection_timeout", 5000), config.getLong("storage.data.pool.idle_timeout", 600000), config.getLong("storage.data.pool.max_lifetime", 1800000));
    };
  }

  private record Active(Storage storage, Map<String, Repository<?, ?>> repositories) {
    private Active(final Storage storage) {
      this(storage, new ConcurrentHashMap<>());
    }
  }

  private final class Handle<K, V> implements Repository<K, V> {
    private final String name;

    private Handle(final String name) {
      this.name = name;
    }

    @Override
    public boolean delete(final K key) {
      return call(repository -> repository.delete(key));
    }

    @Override
    public Optional<V> find(final K key) {
      return call(repository -> repository.find(key));
    }

    @Override
    public Map<K, V> findAll() {
      return call(Repository::findAll);
    }

    @Override
    public void save(final K key, final V value) {
      call(repository -> {
        repository.save(key, value);
        return null;
      });
    }

    @Override
    public boolean saveIfAbsent(final K key, final V value) {
      return call(repository -> repository.saveIfAbsent(key, value));
    }

    @SuppressWarnings("unchecked")
    private <R> R call(final Function<Repository<K, V>, R> operation) {
      lock.readLock().lock();
      try {
        return operation.apply((Repository<K, V>) active.repositories().get(name));
      } finally {
        lock.readLock().unlock();
      }
    }
  }
}
