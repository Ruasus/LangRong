package me.ruasus.lrcore.common.internal.global.storage.file.yaml;

import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;

import org.yaml.snakeyaml.nodes.MappingNode;

import me.ruasus.lrcore.common.external.format.YAMLFormat;
import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.external.storage.StorageException;
import me.ruasus.lrcore.common.internal.global.file.FileAccess;

final class YAMLFile {
  private final Path path;
  private MappingNode root;

  YAMLFile(final LRPlugin plugin) {
    this.path = plugin.getBootstrap().getDataDirectory().resolve("storage.yaml");
    this.root = load();
  }

  synchronized MappingNode read() {
    return copy(root);
  }

  synchronized void write(final MappingNode root) {
    final MappingNode previous = this.root;
    this.root = copy(root);
    try {
      save();
    } catch (RuntimeException e) {
      this.root = previous;
      throw e;
    }
  }

  private MappingNode load() {
    if (Files.notExists(path))
      return empty();
    try {
      final MappingNode data = FileAccess.read(path, YAMLFormat::load);
      if (data == null)
        throw new IOException("Storage file is not a valid YAML mapping.");
      return data;
    } catch (IOException e) {
      throw new StorageException("Failed to load YAML storage: " + path, e);
    }
  }

  private void save() {
    try {
      FileAccess.write(path, writer -> YAMLFormat.dump(writer, root));
    } catch (IOException e) {
      throw new StorageException("Failed to save YAML storage: " + path, e);
    }
  }

  private MappingNode copy(final MappingNode source) {
    try {
      final StringWriter writer = new StringWriter();
      YAMLFormat.dump(writer, source);
      final MappingNode copy = YAMLFormat.load(new StringReader(writer.toString()));
      if (copy != null)
        return copy;
      throw new IOException("Storage data could not be copied.");
    } catch (IOException e) {
      throw new StorageException("Failed to copy YAML storage: " + path, e);
    }
  }

  private MappingNode empty() {
    try {
      return YAMLFormat.load(new StringReader("{}"));
    } catch (IOException e) {
      throw new StorageException("Failed to initialize YAML storage: " + path, e);
    }
  }
}
