package me.ruasus.lrcore.common.external.storage.file.yaml;

import java.io.IOException;
import java.io.Reader;
import java.io.StringWriter;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;
import org.yaml.snakeyaml.events.AliasEvent;
import org.yaml.snakeyaml.events.Event;
import org.yaml.snakeyaml.events.NodeEvent;
import org.yaml.snakeyaml.error.YAMLException;
import org.yaml.snakeyaml.representer.Representer;

import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.external.storage.file.PureFileManager;

public final class YAMLManager extends PureFileManager {
  public YAMLManager(final LRPlugin plugin) {
    super(plugin);
  }

  @Override
  public String getExtension() {
    return "yml";
  }

  @Override
  protected Map<String, Object> parse(final Reader reader) throws IOException {
    final StringWriter source = new StringWriter();
    reader.transferTo(source);

    try {
      final Yaml yaml = yaml();
      for (final Event event : yaml.parse(new java.io.StringReader(source.toString()))) {
        if (event instanceof AliasEvent || event instanceof NodeEvent node && node.getAnchor() != null)
          throw new IOException("YAML aliases and anchors are not supported.");
      }

      final Object parsed = yaml.load(source.toString());
      if (!(parsed instanceof Map<?, ?> mapping))
        throw new IOException("YAML root must be a mapping.");

      return toMap(mapping);
    } catch (YAMLException | IllegalArgumentException e) {
      throw new IOException("Invalid YAML content.", e);
    }
  }

  @Override
  protected void write(final Path file, final Map<String, Object> root) throws IOException {
    final Map<String, Object> content = toMap(root);
    final Path parent = file.getParent();
    if (parent != null)
      Files.createDirectories(parent);

    try (Writer writer = Files.newBufferedWriter(file, java.nio.charset.StandardCharsets.UTF_8)) {
      yaml().dump(content, writer);
    }
  }

  private static Map<String, Object> toMap(final Map<?, ?> source) throws IOException {
    final Map<String, Object> result = new LinkedHashMap<>();
    for (final Map.Entry<?, ?> entry : source.entrySet()) {
      if (!(entry.getKey() instanceof String key))
        throw new IOException("YAML mapping keys must be strings.");
      result.put(key, convert(entry.getValue()));
    }
    return result;
  }

  private static Object convert(final Object value) throws IOException {
    if (value == null || value instanceof String || value instanceof Boolean)
      return value;
    if (value instanceof Number number) {
      if ((number instanceof Double || number instanceof Float) && !Double.isFinite(number.doubleValue()))
        throw new IOException("YAML numbers must be finite.");
      return number;
    }

    if (value instanceof Map<?, ?> mapping)
      return toMap(mapping);

    if (value instanceof List<?> list) {
      final List<Object> result = new ArrayList<>(list.size());
      for (final Object element : list)
        result.add(convert(element));
      return result;
    }

    throw new IOException("Unsupported YAML value type: " + value.getClass().getName());
  }

  private static Yaml yaml() {
    final LoaderOptions loader = new LoaderOptions();
    loader.setAllowDuplicateKeys(false);
    loader.setMaxAliasesForCollections(0);

    final DumperOptions dumper = new DumperOptions();
    dumper.setDefaultFlowStyle(DumperOptions.FlowStyle.BLOCK);
    dumper.setIndent(2);

    return new Yaml(
        new SafeConstructor(loader),
        new Representer(dumper),
        dumper,
        loader
    );
  }
}
