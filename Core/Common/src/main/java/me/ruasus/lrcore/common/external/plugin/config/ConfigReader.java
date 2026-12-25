package me.ruasus.lrcore.common.external.plugin.config;

public interface ConfigReader {
  <V> V get(String file, String path, Class<V> type, V fallback);

  boolean getBoolean(String file, String path, boolean fallback);

  double getDouble(String file, String path, double fallback);

  int getInt(String file, String path, int fallback);

  long getLong(String file, String path, long fallback);

  String getString(String file, String path, String fallback);
}
