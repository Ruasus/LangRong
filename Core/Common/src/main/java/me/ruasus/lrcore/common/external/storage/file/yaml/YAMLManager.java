package me.ruasus.lrcore.common.external.storage.file.yaml;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.io.StringWriter;
import java.io.Writer;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.emitter.Emitter;
import org.yaml.snakeyaml.events.AliasEvent;
import org.yaml.snakeyaml.events.Event;
import org.yaml.snakeyaml.events.NodeEvent;
import org.yaml.snakeyaml.constructor.SafeConstructor;
import org.yaml.snakeyaml.error.YAMLException;
import org.yaml.snakeyaml.nodes.MappingNode;
import org.yaml.snakeyaml.nodes.Node;
import org.yaml.snakeyaml.nodes.NodeTuple;
import org.yaml.snakeyaml.nodes.ScalarNode;
import org.yaml.snakeyaml.resolver.Resolver;
import org.yaml.snakeyaml.serializer.Serializer;

import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.external.storage.file.FileAccessException;
import me.ruasus.lrcore.common.external.storage.file.PureFileManager;

public final class YAMLManager extends PureFileManager<MappingNode> {
  /**
   * Creates a manager and loads the discovered files.
   *
   * @param plugin the plugin whose files are managed
   * @param files the files discovered in the plugin data directory
   * @throws FileAccessException if an I/O error occurs while loading files
   */
  public YAMLManager(final LRPlugin plugin, final List<Path> files) throws FileAccessException {
    super(plugin, files);
  }

  @Override
  public String getExtension() {
    return ".yml";
  }

  @Override
  protected MappingNode parse(final Reader reader) throws IOException {
    final StringWriter content = new StringWriter();
    reader.transferTo(content);
    final String source = content.toString();
    final LoaderOptions options = new LoaderOptions();
    options.setProcessComments(true);
    final Yaml yaml = new Yaml(options);
    try {
      for (final Event event : yaml.parse(new StringReader(source)))
        if (event instanceof AliasEvent || event instanceof NodeEvent node && node.getAnchor() != null)
          return null;
      final Iterator<Node> documents = yaml.composeAll(new StringReader(source)).iterator();
      if (!documents.hasNext())
        return null;
      final Node root = documents.next();
      return !documents.hasNext() && root instanceof MappingNode mapping ? mapping : null;
    } catch (YAMLException | IllegalArgumentException e) {
      return null;
    }
  }

  @Override
  protected SyncResult sync(final MappingNode template, final MappingNode user, final Set<String> dynamic) {
    final List<String> added = new ArrayList<>();
    final List<String> extra = new ArrayList<>();
    sync("", template, user, dynamic, added, extra);
    return new SyncResult(added, extra);
  }

  @Override
  protected void write(final Writer writer, final MappingNode root) throws IOException {
    final DumperOptions options = new DumperOptions();
    options.setProcessComments(true);
    final Serializer serializer = new Serializer(new Emitter(writer, options), new Resolver(), options, null);
    serializer.open();
    serializer.serialize(root);
    serializer.close();
  }

  @Override
  protected Object extract(final MappingNode root, final String path) {
    Node node = root;
    for (final String part : path.split("\\.")) {
      if (!(node instanceof MappingNode mapping))
        return null;
      Node next = null;
      for (final NodeTuple tuple : mapping.getValue())
        if (tuple.getKeyNode() instanceof ScalarNode scalar && scalar.getValue().equals(part)) {
          next = tuple.getValueNode();
          break;
        }
      if (next == null)
        return null;
      node = next;
    }
    return node instanceof ScalarNode scalar ? new ScalarConstructor(new LoaderOptions()).resolve(scalar) : null;
  }

  private void sync(final String prefix, final MappingNode template, final MappingNode user, final Set<String> dynamic, final List<String> added, final List<String> extra) {
    final Predicate<String> dynamicPath = path -> {
      if (dynamic == null)
        return false;
      if (dynamic.contains(""))
        return true;
      int index = path.indexOf('.');
      while (index >= 0) {
        if (dynamic.contains(path.substring(0, index)))
          return true;
        index = path.indexOf('.', index + 1);
      }
      return dynamic.contains(path);
    };
    final List<NodeTuple> merged = new ArrayList<>(user.getValue());
    final List<String> keys = new ArrayList<>();
    for (final NodeTuple tuple : merged)
      keys.add(tuple.getKeyNode() instanceof ScalarNode scalar ? scalar.getValue() : null);
    final Set<String> defined = new HashSet<>();
    int anchor = -1;
    for (final NodeTuple def : template.getValue()) {
      if (!(def.getKeyNode() instanceof ScalarNode scalar))
        continue;
      final String name = scalar.getValue();
      final String path = prefix.isEmpty() ? name : prefix + "." + name;
      defined.add(name);
      final int index = keys.indexOf(name);
      if (index >= 0) {
        anchor = index;
        if (def.getValueNode() instanceof MappingNode child && merged.get(index).getValueNode() instanceof MappingNode target)
          sync(path, child, target, dynamic, added, extra);
        continue;
      }
      if (dynamicPath.test(path))
        continue;
      anchor++;
      merged.add(anchor, def);
      keys.add(anchor, name);
      added.add(path);
    }
    for (final String key : keys) {
      if (key == null || defined.contains(key))
        continue;
      final String path = prefix.isEmpty() ? key : prefix + "." + key;
      if (!dynamicPath.test(path))
        extra.add(path);
    }
    if (merged.size() != user.getValue().size())
      user.setValue(merged);
  }

  private static final class ScalarConstructor extends SafeConstructor {
    private ScalarConstructor(final LoaderOptions options) {
      super(options);
    }

    private Object resolve(final Node node) {
      return constructObject(node);
    }
  }
}
