package me.ruasus.lrcore.common.external.storage.file.json;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Path;
import java.util.Map;

import me.ruasus.lrcore.common.external.storage.file.PureFileManager;

public final class JSONManager extends PureFileManager {
  /**
   * {@inheritDoc}
   */
  @Override
  protected String getExtension() {
    return "json";
  }
}
