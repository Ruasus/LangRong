package me.ruasus.lrcore.common.external.storage;

import me.ruasus.lrcore.common.external.storage.file.ConfigSource;
import me.ruasus.lrcore.common.external.utils.Strings;

public final class StorageManager {
  private final ConfigSource config;
  private volatile Storage storage;

  public StorageManager(final ConfigSource config) {
    this.config = config;
    makeIfChanged();
  }

  public boolean makeIfChanged() {
    final String method = config.get("storage.method", String.class);
    final Method.Type type;
    try {
      type = Method.Type.valueOf(Strings.upper(method));
    } catch (IllegalArgumentException e) {
      throw new IllegalArgumentException("Unknown storage.method: " + method, e);
    }
    return storage == null || storage.getType() != type;
  }
}
