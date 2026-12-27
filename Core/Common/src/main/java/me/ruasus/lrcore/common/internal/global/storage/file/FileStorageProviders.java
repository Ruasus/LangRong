package me.ruasus.lrcore.common.internal.global.storage.file;

import me.ruasus.lrcore.common.external.storage.Method;
import me.ruasus.lrcore.common.external.storage.StorageFactory;
import me.ruasus.lrcore.common.internal.global.storage.file.json.JSONStorage;
import me.ruasus.lrcore.common.internal.global.storage.file.yaml.YAMLStorage;

public final class FileStorageProviders {
  private FileStorageProviders() {
    throw new UnsupportedOperationException("This class cannot be instantiated.");
  }

  public static void register(final StorageFactory factory) {
    factory.register(Method.Type.JSON, (plugin, config) -> new JSONStorage(plugin));
    factory.register(Method.Type.YAML, (plugin, config) -> new YAMLStorage(plugin));
  }
}
