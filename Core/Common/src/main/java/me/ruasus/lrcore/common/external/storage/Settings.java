package me.ruasus.lrcore.common.external.storage;

/**
 * Contains resolved settings for a storage backend.
 */
public sealed interface Settings {
  /**
   * Gets the storage method type.
   *
   * @return the storage method type
   */
  Method.Type type();

  /**
   * Settings for an embedded database.
   *
   * @param type the embedded database type
   * @param prefix the table name prefix
   * @param params additional connection parameters
   */
  record Embedded(Method.Type type, String prefix, String params) implements Settings {}

  /**
   * Settings for a local file storage.
   *
   * @param type the file format type
   */
  record Local(Method.Type type) implements Settings {}

  /**
   * Settings for a relational database.
   *
   * @param type the relational database type
   * @param address the database address
   * @param username the database username
   * @param password the database password
   * @param database the database name
   * @param prefix the table name prefix
   * @param params additional connection parameters
   * @param maxPoolSize the maximum connection pool size
   * @param minIdle the minimum number of idle connections
   * @param connectionTimeout the connection timeout in milliseconds
   * @param idleTimeout the idle connection timeout in milliseconds
   * @param maxLifetime the maximum connection lifetime in milliseconds
   */
  record Relational(Method.Type type, String address, String username, String password, String database, String prefix, String params, int maxPoolSize, int minIdle, long connectionTimeout, long idleTimeout, long maxLifetime) implements Settings {}
}
