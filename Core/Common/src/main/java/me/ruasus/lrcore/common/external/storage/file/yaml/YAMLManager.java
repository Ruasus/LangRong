package me.ruasus.lrcore.common.external.storage.file.yaml;

import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.external.storage.file.PureFileManager;
import org.yaml.snakeyaml.nodes.MappingNode;

public final class YAMLManager extends PureFileManager<MappingNode> {
  protected YAMLManager(LRPlugin plugin) {
    super(plugin);
  }

  /** {@inheritDoc} */
  @Override
  public String getExtension() {
    return ".yml";
  }

  /** {@inheritDoc} */
  @Override
  protected String[] provideDefaultResources() {
    return new String[]{"message"};
  }
}
