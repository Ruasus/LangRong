package me.ruasus.lrcore.common.internal.global.storage.sql;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

import com.zaxxer.hikari.HikariConfig;

import me.ruasus.lrcore.common.external.storage.Method;

public record ConnectionKey(Method.Type method, String driver, String url, String username, String passwordIdentity) {
  public ConnectionKey(final Method.Type method, final HikariConfig config) {
    this(method, config.getDriverClassName(), config.getJdbcUrl(), config.getUsername(), fingerprint(config.getPassword()));
  }

  private static String fingerprint(final String password) {
    try {
      return Base64.getEncoder().encodeToString(MessageDigest.getInstance("SHA-256").digest(password.getBytes(StandardCharsets.UTF_8)));
    } catch (final NoSuchAlgorithmException exception) {
      throw new IllegalStateException(exception);
    }
  }
}
