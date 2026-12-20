package me.ruasus.lrcore.common.external.storage.sql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.UUID;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

public final class SQLManager {
  private final Dialect dialect;
  private final HikariDataSource source;

  public SQLManager(final Dialect dialect, final Config config) {
    this.dialect = dialect;
    final String url = dialect.url(config.host(), config.port(), config.params());
    final int split = url.indexOf('?');
    final String base = split < 0 ? url : url.substring(0, split);
    final String query = split < 0 ? "" : url.substring(split);
    final HikariConfig hc = new HikariConfig();
    hc.setJdbcUrl(base + config.database() + query);
    hc.setUsername(config.username());
    hc.setPassword(config.password());
    hc.setMaximumPoolSize(config.maximumPoolSize());
    hc.setMinimumIdle(config.minimumIdle());
    hc.setConnectionTimeout(config.connectionTimeout());
    hc.setIdleTimeout(config.idleTimeout());
    hc.setMaxLifetime(config.maxLifetime());
    this.source = new HikariDataSource(hc);
  }

  public Dialect dialect() {
    return dialect;
  }

  public Connection connection() throws SQLException {
    return source.getConnection();
  }

  public void close() {
    source.close();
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
