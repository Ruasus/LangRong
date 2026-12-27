package me.ruasus.lrcore.common.internal.global.storage.file.yaml;

import java.io.IOException;
import java.io.StringReader;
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
    return root;
  }

  synchronized void write(final MappingNode root) {
    save(root);
    this.root = root;
  }

  private MappingNode load() {
    if (Files.notExists(path))
      return empty();
    try {
      final MappingNode data = FileAccess.read(path, YAMLFormat::load);
      if (data != null)
        return data;
      throw new IOException("Storage file is not a valid YAML mapping.");
    } catch (IOException | RuntimeException e) {
      throw new StorageException("Failed to load YAML storage: " + path, e);
    }
  }

  private void save(final MappingNode root) {
    try {
      FileAccess.write(path, writer -> YAMLFormat.dump(writer, root));
    } catch (IOException e) {
      throw new StorageException("Failed to save YAML storage: " + path, e);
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