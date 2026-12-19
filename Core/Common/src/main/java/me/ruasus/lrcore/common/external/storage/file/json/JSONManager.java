package me.ruasus.lrcore.common.external.storage.file.json;

import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.external.storage.file.PureFileManager;

public final class JSONManager extends PureFileManager {
  protected JSONManager(LRPlugin plugin) {
    super(plugin);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  protected String getExtension() {
    return ".json";
  }
}
