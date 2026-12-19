package me.ruasus.lrcore.common.external.storage.file.yaml;

import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.external.storage.file.PureFileManager;

public final class YAMLManager extends PureFileManager {
  protected YAMLManager(LRPlugin plugin) {
    super(plugin);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  protected String getExtension() {
    return ".yml";
  }

  /**
   * {@inheritDoc}
   */
  @Override
  protected String[] provideDefaultResources() {
    return new String[]{"message"};
  }
}
