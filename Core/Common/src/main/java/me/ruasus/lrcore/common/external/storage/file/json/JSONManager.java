package me.ruasus.lrcore.common.external.storage.file.json;

import com.google.gson.JsonObject;

import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.external.storage.file.PureFileManager;

public final class JSONManager extends PureFileManager<JsonObject> {
  protected JSONManager(LRPlugin plugin) {
    super(plugin);
  }

  /** {@inheritDoc} */
  @Override
  public String getExtension() {
    return ".json";
  }
}
