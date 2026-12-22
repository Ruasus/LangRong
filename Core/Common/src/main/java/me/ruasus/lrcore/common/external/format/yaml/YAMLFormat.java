package me.ruasus.lrcore.common.external.format.yaml;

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

/**
 * Parses and writes YAML data.
 */
public final class YAMLFormat {
  private YAMLFormat() {
    throw new UnsupportedOperationException("This class cannot be instantiated.");
  }

  /**
   * Parses a YAML mapping without aliases or anchors.
   *
   * @param reader the source reader
   * @return the parsed mapping, or {@code null} when the source is invalid or unsupported
   * @throws IOException if an I/O error occurs
   */
  public static MappingNode parse(final Reader reader) throws IOException {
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

  /**
   * Writes a YAML mapping while preserving comments.
   *
   * @param writer the destination writer
   * @param root the YAML mapping to write
   * @throws IOException if an I/O error occurs
   */
  public static void write(final Writer writer, final MappingNode root) throws IOException {
    final DumperOptions options = new DumperOptions();
    options.setProcessComments(true);
    final Serializer serializer = new Serializer(new Emitter(writer, options), new Resolver(), options, null);
    serializer.open();
    serializer.serialize(root);
    serializer.close();
  }
}
