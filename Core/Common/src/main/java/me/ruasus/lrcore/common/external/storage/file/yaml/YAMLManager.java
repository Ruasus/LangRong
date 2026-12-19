package me.ruasus.lrcore.common.external.storage.file.yaml;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Path;
import java.util.Map;

import me.ruasus.lrcore.common.external.storage.file.PureFileManager;

public final class YAMLManager extends PureFileManager {
  /**
   * {@inheritDoc}
   */
  @Override
  protected String getExtension() {
    return "yml";
  }

  /**
   * {@inheritDoc}
   */
  @Override
  protected String[] provideDefaultResources() {
    return new String[]{"message"};
  }
}
