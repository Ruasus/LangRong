package me.ruasus.lrcore.common.internal.global.storage.file.json;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import com.google.gson.JsonObject;

import me.ruasus.lrcore.common.external.format.JSONFormat;
import me.ruasus.lrcore.common.internal.global.file.FileAccess;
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
    try {
      final JsonObject data = FileAccess.read(path, JSONFormat::load);
      if (data != null)
        return data;
      throw new IOException("Storage file is not a valid JSON object.");
    } catch (IOException e) {
      throw new StorageException("Failed to load JSON storage: " + path, e);
    }
  }

  private void save() {
    try {
      FileAccess.write(path, writer -> JSONFormat.dump(writer, root));
    } catch (IOException e) {
      throw new StorageException("Failed to save JSON storage: " + path, e);
    }
  }
}
