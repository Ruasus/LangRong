package me.ruasus.lrcore.common.external.storage.file.yaml;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.io.StringWriter;
import java.io.Writer;
import java.util.Iterator;

import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.emitter.Emitter;
import org.yaml.snakeyaml.events.AliasEvent;
import org.yaml.snakeyaml.events.Event;
import org.yaml.snakeyaml.events.NodeEvent;
import org.yaml.snakeyaml.error.YAMLException;
import org.yaml.snakeyaml.nodes.MappingNode;
import org.yaml.snakeyaml.nodes.Node;
import org.yaml.snakeyaml.resolver.Resolver;
import org.yaml.snakeyaml.serializer.Serializer;

import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.external.storage.file.PureFileManager;

public final class YAMLManager extends PureFileManager<MappingNode> {
  protected YAMLManager(LRPlugin plugin) {
    super(plugin);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public String getExtension() {
    return ".yml";
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public String[] provideDefaultResources() {
    return new String[]{"message"};
  }

  /**
   * {@inheritDoc}
   */
  @Override
  protected MappingNode parse(final Reader reader) throws IOException {
    final StringWriter content = new StringWriter();
    reader.transferTo(content);
    final String source = content.toString();
    final LoaderOptions options = new LoaderOptions();
    options.setProcessComments(true);
    final Yaml yaml = new Yaml(options);
    try {
      for (final Event event : yaml.parse(new StringReader(source))) {
        if (event instanceof AliasEvent)
          return null;
        if (event instanceof NodeEvent node && node.getAnchor() != null)
          return null;
      }
      final Iterator<Node> documents = yaml.composeAll(new StringReader(source)).iterator();
      if (!documents.hasNext())
        return null;
      final Node root = documents.next();
      return !documents.hasNext() && root instanceof MappingNode mapping ? mapping : null;
    } catch (YAMLException | IllegalArgumentException e) {
      return null;
    }
  }

  /**
   * {@inheritDoc}
   */
  @Override
  protected void write(final Writer writer, final MappingNode root) throws IOException {
    final DumperOptions options = new DumperOptions();
    options.setProcessComments(true);
    final Serializer serializer = new Serializer(new Emitter(writer, options), new Resolver(), options, null);
    serializer.open();
    serializer.serialize(root);
    serializer.close();
  }
}