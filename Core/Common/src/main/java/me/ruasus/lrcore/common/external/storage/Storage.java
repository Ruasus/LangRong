package me.ruasus.lrcore.common.external.storage;

/**
 * Represents an open storage backend.
 */
public interface Storage {
  /**
   * Closes this backend and releases its resources.
   */
  void close();

  /**
   * Gets the repository for a schema, creating its table or section lazily if necessary.
   *
   * @param schema the domain schema
   * @return the repository for the schema
   * @param <K> the primary key type
   * @param <V> the domain object type
   */
  <K, V> Repository<K, V> repository(Schema<K, V> schema);
}
