package me.ruasus.lrcore.common.external.storage.file.yaml;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Path;
import java.util.Map;

import me.ruasus.lrcore.common.external.storage.file.PureFileManager;

public final class YAMLManager extends PureFileManager {
  @Override
  protected String getExtension() {
    return "yml";
  }

  @Override
  protected String[] provideDefaultResources() {
    return new String[]{"message.yml"};
  }
}
