package me.ruasus.lrcore.common.external.storage.file.json;

import java.util.Map;
import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.external.storage.file.PureFileManager;

public final class JSONManager extends PureFileManager<Map<String, Object>> {
  protected JSONManager(LRPlugin plugin) {
    super(plugin);
  }

  /** {@inheritDoc} */
  @Override
  public String getExtension() {
    return ".json";
  }
}
