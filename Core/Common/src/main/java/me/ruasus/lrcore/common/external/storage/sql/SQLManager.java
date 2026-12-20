package me.ruasus.lrcore.common.external.storage.sql;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

public final class SQLManager {
  private final Dialect dialect;
  private final HikariDataSource source;

  public SQLManager(final Dialect dialect, final Config config) {
    this.dialect = dialect;
    final HikariConfig hc = new HikariConfig();
    hc.setJdbcUrl(dialect.url(config.host(), config.port(), config.database(), config.params()));
    hc.setUsername(config.username());
    hc.setPassword(config.password());
    hc.setMaximumPoolSize(config.maximumPoolSize());
    hc.setMinimumIdle(config.minimumIdle());
    hc.setConnectionTimeout(config.connectionTimeout());
    hc.setIdleTimeout(config.idleTimeout());
    hc.setMaxLifetime(config.maxLifetime());
    source = new HikariDataSource(hc);
  }

  public Dialect getDialect() {
    return dialect;
  }

  public Connection connection() throws SQLException {
    return source.getConnection();
  }

  public void close() {
    source.close();
  }

  public void table(final String name, final Map<String, String> columns, final Set<String> primaryKeys) {
    try (
      Connection c = connection();
      Statement s = c.createStatement()
    ) {
      DatabaseMetaData meta = c.getMetaData();
      String catalog = c.getCatalog();
      String esc = meta.getSearchStringEscape();
      String pattern = name.replace(esc, esc + esc).replace("_", esc + "_").replace("%", esc + "%");
      String quotedName = dialect.quote(name);
      String keys = primaryKeys.stream().map(dialect::quote).collect(Collectors.joining(", "));
      boolean exists;
      try (ResultSet rs = meta.getTables(catalog, null, pattern, null)) {
        exists = rs.next();
      }
      if (!exists) {
        StringBuilder sb = new StringBuilder("CREATE TABLE IF NOT EXISTS ").append(quotedName).append(" (");
        for (var col : columns.entrySet())
          sb.append(dialect.quote(col.getKey())).append(" ").append(col.getValue()).append(", ");
        if (!primaryKeys.isEmpty())
          sb.append("PRIMARY KEY (").append(keys).append(")");
        else
          sb.setLength(sb.length() - 2);
        sb.append(") ").append(dialect.tableOptions());
        s.execute(sb.toString());
        return;
      }
      Set<String> existing = new HashSet<>();
      try (ResultSet rs = meta.getColumns(catalog, null, pattern, null)) {
        while (rs.next())
          existing.add(rs.getString("COLUMN_NAME"));
      }
      for (var col : columns.entrySet())
        if (!existing.contains(col.getKey()))
          s.execute("ALTER TABLE " + quotedName + " ADD COLUMN " + dialect.quote(col.getKey()) + " " + col.getValue());
      if (!primaryKeys.isEmpty()) {
        Set<String> existingPKs = new HashSet<>();
        try (ResultSet rs = meta.getPrimaryKeys(catalog, null, name)) {
          while (rs.next())
            existingPKs.add(rs.getString("COLUMN_NAME"));
        }
        if (!existingPKs.equals(primaryKeys))
          s.execute("ALTER TABLE " + quotedName + (existingPKs.isEmpty() ? "" : " " + dialect.dropPrimaryKey(name) + ",") + " ADD PRIMARY KEY (" + keys + ")");
      }
    } catch (SQLException e) {
      throw new RuntimeException("Table update failed: " + e.getMessage(), e);
    }
  }

  public <T> T query(final String query, final ResultMapper<T> mapper, final Object... params) {
    try (
      Connection c = connection();
      PreparedStatement ps = c.prepareStatement(query)
    ) {
      bind(ps, params);
      try (ResultSet rs = ps.executeQuery()) {
        return mapper.map(rs);
      }
    } catch (SQLException e) {
      throw new RuntimeException("Query failed: " + e.getMessage(), e);
    }
  }

  public int update(final String query, final Object... params) {
    try (
      Connection c = connection();
      PreparedStatement ps = c.prepareStatement(query)
    ) {
      bind(ps, params);
      return ps.executeUpdate();
    } catch (SQLException e) {
      throw new RuntimeException("Update failed: " + e.getMessage(), e);
    }
  }

  private static void bind(final PreparedStatement ps, final Object... params) throws SQLException {
    int idx = 1;
    for (final Object p : params) {
      switch (p) {
        case null -> ps.setNull(idx++, Types.NULL);
        case Boolean b -> ps.setBoolean(idx++, b);
        case Long l -> ps.setLong(idx++, l);
        case Integer n -> ps.setInt(idx++, n);
        case String s -> ps.setString(idx++, s);
        case UUID uuid -> {
          ps.setLong(idx++, uuid.getMostSignificantBits());
          ps.setLong(idx++, uuid.getLeastSignificantBits());
        }
        default -> throw new IllegalArgumentException("Invalid type: " + p.getClass());
      }
    }
  }

  @FunctionalInterface
  public interface ResultMapper<T> {
    T map(ResultSet rs) throws SQLException;
  }

  public record Config(String host, int port, String username, String password, String database, String params, int maximumPoolSize, int minimumIdle, long connectionTimeout, long idleTimeout, long maxLifetime) {
  }
}
