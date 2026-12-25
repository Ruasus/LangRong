package me.ruasus.lrcore.common.internal.global.storage.file;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import me.ruasus.lrcore.common.external.format.JSONFormat;
import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.external.storage.Schema;
import me.ruasus.lrcore.common.external.storage.StorageException;

final class JSONFile {
  private final Path path;
  private final Map<String, JSONRepository<?, ?>> repositories = new HashMap<>();
  private JsonObject root;

  JSONFile(final LRPlugin plugin) {
    this.path = plugin.getBootstrap().getDataDirectory().resolve("storage.json");
    this.root = load();
  }

  @SuppressWarnings("unchecked")
  synchronized <K, V> JSONRepository<K, V> register(final Schema<K, V> schema) {
    final JSONRepository<?, ?> existing = repositories.get(schema.name());
    if (existing != null)
      return (JSONRepository<K, V>) existing;
    final JSONRepository<K, V> repository = new JSONRepository<>(this, schema);
    final JsonElement section = root.get(schema.name());
    if (section == null) {
      final JsonObject previous = root.deepCopy();
      root.add(schema.name(), new JsonArray());
      try {
        save();
      } catch (RuntimeException e) {
        root = previous;
        throw e;
      }
    } else if (!section.isJsonArray()) {
      throw new StorageException("Invalid JSON storage schema: " + schema.name(), new IllegalStateException("Expected an array."));
    }
    repositories.put(schema.name(), repository);
    return repository;
  }

  synchronized <T> T read(final String name, final Function<JsonArray, T> action) {
    return action.apply(rows(name));
  }

  synchronized <T> T write(final String name, final Function<JsonArray, T> action) {
    final JsonObject previous = root.deepCopy();
    try {
      final T result = action.apply(rows(name));
      save();
      return result;
    } catch (RuntimeException e) {
      root = previous;
      throw e;
    }
  }

  private JsonArray rows(final String name) {
    final JsonElement section = root.get(name);
    if (section == null || !section.isJsonArray())
      throw new StorageException("Invalid JSON storage schema: " + name, new IllegalStateException("Expected an array."));
    return section.getAsJsonArray();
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
