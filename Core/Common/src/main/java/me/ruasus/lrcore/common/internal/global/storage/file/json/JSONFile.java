package me.ruasus.lrcore.common.internal.global.storage.file.json;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import com.google.gson.JsonObject;

import me.ruasus.lrcore.common.external.format.JSONFormat;
import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.external.storage.StorageException;

final class JSONFile {
  private final Path path;
  private JsonObject root;

  JSONFile(final LRPlugin plugin) {
    this.path = plugin.getBootstrap().getDataDirectory().resolve("storage.json");
    this.root = load();
  }

  synchronized JsonObject read() {
    return root.deepCopy();
  }

  synchronized void write(final JsonObject root) {
    final JsonObject previous = this.root;
    this.root = root.deepCopy();
    try {
      save();
    } catch (RuntimeException e) {
      this.root = previous;
      throw e;
    }
  }

  private JsonObject load() {
    if (Files.notExists(path))
      return new JsonObject();
    try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
      final JsonObject data = JSONFormat.load(reader);
      if (data == null)
        throw new IOException("Storage file is not a valid JSON object.");
      return data;
    } catch (IOException e) {
      throw new StorageException("Failed to load JSON storage: " + path, e);
    }
  }

  private void save() {
    final Path temporary = path.resolveSibling(path.getFileName() + ".tmp");
    try {
      if (path.getParent() != null)
        Files.createDirectories(path.getParent());
      try (Writer writer = Files.newBufferedWriter(temporary, StandardCharsets.UTF_8)) {
        JSONFormat.dump(writer, root);
      }
      try {
        Files.move(temporary, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
      } catch (AtomicMoveNotSupportedException e) {
        Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING);
      }
    } catch (IOException e) {
      try {
        Files.deleteIfExists(temporary);
      } catch (IOException cleanup) {
        e.addSuppressed(cleanup);
      }
      throw new StorageException("Failed to save JSON storage: " + path, e);
    }
  }
}
