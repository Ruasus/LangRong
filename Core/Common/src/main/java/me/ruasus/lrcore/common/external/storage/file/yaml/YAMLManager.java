package me.ruasus.lrcore.common.external.storage.file.yaml;

import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.external.storage.file.PureFileManager;
import org.yaml.snakeyaml.nodes.MappingNode;

public final class YAMLManager extends PureFileManager<MappingNode> {
  protected YAMLManager(LRPlugin plugin) {
    super(plugin);
  }

  @Override
  protected String getExtension() {
    return ".yml";
  }

  @Override
  protected String[] provideDefaultResources() {
    return new String[]{"message"};
  }
}
