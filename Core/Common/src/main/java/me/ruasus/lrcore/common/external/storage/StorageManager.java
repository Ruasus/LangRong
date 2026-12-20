package me.ruasus.lrcore.common.external.storage;

import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.external.storage.file.yaml.YAMLManager;

public final class StorageManager {
  private final LRPlugin plugin;
  private volatile Storage storage;

  public StorageManager(final LRPlugin plugin) throws Exception {
    this.plugin = plugin;
    if (!makeIfChanged())
      throw new Exception("smth, change it later, including e type");
  }

  public boolean makeIfChanged() {
    YAMLManager manager = plugin.getFileDispatcher().getYAMLManager();
    if (manager == null)
      return false;
    getstring từ config
  }
}
